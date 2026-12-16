package com.example.lta_macho.ui.notes

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lta_macho.R
import com.example.lta_macho.data.supabase.client.SupabaseApiClient
import com.example.lta_macho.data.supabase.model.NoteModel
import com.example.lta_macho.databinding.ActivityNotesBinding
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class NotesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotesBinding
    private lateinit var noteAdapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarNotes)
        supportActionBar?.apply {
            title = "Catatan Operasional (Supabase)"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        setupRecyclerView()

        binding.btnAddNote.setOnClickListener {
            showAddNoteDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(
            onEditClick = { note -> showEditNoteDialog(note) },
            onDeleteClick = { note -> showDeleteNoteDialog(note) }
        )

        binding.rvNotes.apply {
            layoutManager = LinearLayoutManager(this@NotesActivity)
            adapter = noteAdapter
        }
    }

    private fun loadNotes() {
        binding.pbNotes.visibility = View.VISIBLE
        lifecycleScope.launch {
            var cloudNotes: List<NoteModel>? = null
            try {
                val response = SupabaseApiClient.apiService.getNotes()
                if (response.isSuccessful && response.body() != null) {
                    cloudNotes = response.body()
                }
            } catch (e: Exception) {
                Log.e("SUPABASE_NOTES", "Cloud load error: ${e.message}")
            }

            binding.pbNotes.visibility = View.GONE

            if (!cloudNotes.isNullOrEmpty()) {
                saveLocalNotes(cloudNotes)
                noteAdapter.submitList(cloudNotes)
                binding.tvEmptyNotes.visibility = View.GONE
                binding.rvNotes.visibility = View.VISIBLE
            } else {
                val localNotes = getLocalNotes()
                noteAdapter.submitList(localNotes)
                if (localNotes.isEmpty()) {
                    binding.tvEmptyNotes.visibility = View.VISIBLE
                    binding.rvNotes.visibility = View.GONE
                } else {
                    binding.tvEmptyNotes.visibility = View.GONE
                    binding.rvNotes.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun showAddNoteDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_note, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etDialogNoteTitle)
        val etContent = dialogView.findViewById<EditText>(R.id.etDialogNoteContent)

        AlertDialog.Builder(this)
            .setTitle("Tambah Catatan Baru")
            .setView(dialogView)
            .setPositiveButton("Simpan") { dialog, _ ->
                val title = etTitle.text.toString().trim()
                val content = etContent.text.toString().trim()

                if (title.isEmpty() || content.isEmpty()) {
                    Toast.makeText(this, "Judul dan isi catatan tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // 1. Simpan ke penyimpanan lokal
                val currentLocal = getLocalNotes().toMutableList()
                val newId = (System.currentTimeMillis() % 100000).toInt()
                val newNote = NoteModel(id = newId, title = title, content = content)
                currentLocal.add(0, newNote)
                saveLocalNotes(currentLocal)

                // 2. Coba sync ke Supabase Cloud
                lifecycleScope.launch {
                    try {
                        val payload = mapOf("title" to title, "content" to content)
                        val response = SupabaseApiClient.apiService.createNote(payload)
                        if (response.isSuccessful) {
                            Log.d("SUPABASE_NOTES", "Berhasil kirim ke Supabase Cloud")
                        } else {
                            Log.e("SUPABASE_NOTES", "Cloud error: ${response.code()} ${response.errorBody()?.string()}")
                        }
                    } catch (e: Exception) {
                        Log.e("SUPABASE_NOTES", "Exception: ${e.message}")
                    }
                    loadNotes()
                }

                Toast.makeText(this, "Catatan Berhasil Ditambahkan!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showEditNoteDialog(note: NoteModel) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_note, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etDialogNoteTitle)
        val etContent = dialogView.findViewById<EditText>(R.id.etDialogNoteContent)

        etTitle.setText(note.title)
        etContent.setText(note.content)

        AlertDialog.Builder(this)
            .setTitle("Edit Catatan")
            .setView(dialogView)
            .setPositiveButton("Update") { dialog, _ ->
                val newTitle = etTitle.text.toString().trim()
                val newContent = etContent.text.toString().trim()

                if (newTitle.isEmpty() || newContent.isEmpty()) {
                    Toast.makeText(this, "Judul dan isi catatan tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val currentLocal = getLocalNotes().toMutableList()
                val index = currentLocal.indexOfFirst { it.id == note.id }
                if (index != -1) {
                    currentLocal[index] = note.copy(title = newTitle, content = newContent)
                    saveLocalNotes(currentLocal)
                }

                val noteId = note.id
                if (noteId != null) {
                    lifecycleScope.launch {
                        try {
                            val updateMap = mapOf("title" to newTitle, "content" to newContent)
                            SupabaseApiClient.apiService.updateNote("eq.$noteId", updateMap)
                        } catch (e: Exception) {
                            Log.e("SUPABASE_NOTES", "Error update: ${e.message}")
                        }
                        loadNotes()
                    }
                } else {
                    loadNotes()
                }

                Toast.makeText(this, "Catatan Berhasil Diperbarui!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showDeleteNoteDialog(note: NoteModel) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus")
            .setMessage("Apakah Anda yakin ingin menghapus catatan \"${note.title}\"?")
            .setPositiveButton("Hapus") { dialog, _ ->
                val currentLocal = getLocalNotes().toMutableList()
                currentLocal.removeAll { it.id == note.id }
                saveLocalNotes(currentLocal)

                val noteId = note.id
                if (noteId != null) {
                    lifecycleScope.launch {
                        try {
                            SupabaseApiClient.apiService.deleteNote("eq.$noteId")
                        } catch (e: Exception) {
                            Log.e("SUPABASE_NOTES", "Error delete: ${e.message}")
                        }
                        loadNotes()
                    }
                } else {
                    loadNotes()
                }

                Toast.makeText(this, "Catatan Berhasil Dihapus!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun getLocalNotes(): List<NoteModel> {
        val pref = getSharedPreferences("notes_pref", Context.MODE_PRIVATE)
        val jsonStr = pref.getString("notes_list", null) ?: return emptyList()
        val list = mutableListOf<NoteModel>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    NoteModel(
                        id = obj.optInt("id"),
                        title = obj.optString("title"),
                        content = obj.optString("content")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun saveLocalNotes(notes: List<NoteModel>) {
        val pref = getSharedPreferences("notes_pref", Context.MODE_PRIVATE)
        val arr = JSONArray()
        for (n in notes) {
            val obj = JSONObject().apply {
                put("id", n.id ?: (System.currentTimeMillis() % 100000).toInt())
                put("title", n.title)
                put("content", n.content)
            }
            arr.put(obj)
        }
        pref.edit().putString("notes_list", arr.toString()).apply()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}