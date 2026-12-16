package com.example.lta_macho.ui.tasks

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lta_macho.R
import com.example.lta_macho.data.supabase.client.SupabaseApiClient
import com.example.lta_macho.data.supabase.model.TaskModel
import com.example.lta_macho.databinding.ActivityTasksBinding
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class TasksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTasksBinding
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTasksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarTasks)
        supportActionBar?.apply {
            title = "Tugas & Agenda (Supabase)"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        setupRecyclerView()

        binding.btnAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onEditClick = { task -> showEditTaskDialog(task) },
            onDeleteClick = { task -> showDeleteTaskDialog(task) }
        )

        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(this@TasksActivity)
            adapter = taskAdapter
        }
    }

    private fun loadTasks() {
        binding.pbTasks.visibility = View.VISIBLE
        lifecycleScope.launch {
            var cloudTasks: List<TaskModel>? = null
            try {
                val response = SupabaseApiClient.apiService.getTasks()
                if (response.isSuccessful && response.body() != null) {
                    cloudTasks = response.body()
                }
            } catch (e: Exception) {
                Log.e("SUPABASE_TASKS", "Cloud load error: ${e.message}")
            }

            binding.pbTasks.visibility = View.GONE

            if (!cloudTasks.isNullOrEmpty()) {
                saveLocalTasks(cloudTasks)
                taskAdapter.submitList(cloudTasks)
                binding.tvEmptyTasks.visibility = View.GONE
                binding.rvTasks.visibility = View.VISIBLE
            } else {
                val localTasks = getLocalTasks()
                taskAdapter.submitList(localTasks)
                if (localTasks.isEmpty()) {
                    binding.tvEmptyTasks.visibility = View.VISIBLE
                    binding.rvTasks.visibility = View.GONE
                } else {
                    binding.tvEmptyTasks.visibility = View.GONE
                    binding.rvTasks.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun showAddTaskDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_task, null)
        val etTaskName = dialogView.findViewById<EditText>(R.id.etDialogTaskName)
        val etDeadline = dialogView.findViewById<EditText>(R.id.etDialogTaskDeadline)
        val rgStatus = dialogView.findViewById<RadioGroup>(R.id.rgTaskStatus)

        AlertDialog.Builder(this)
            .setTitle("Tambah Tugas / Agenda Baru")
            .setView(dialogView)
            .setPositiveButton("Simpan") { dialog, _ ->
                val name = etTaskName.text.toString().trim()
                val deadline = etDeadline.text.toString().trim()

                val status = when (rgStatus.checkedRadioButtonId) {
                    R.id.rbSelesai -> "Selesai"
                    R.id.rbProses -> "Proses"
                    else -> "Belum Selesai"
                }

                if (name.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(this, "Nama tugas dan deadline tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // 1. Simpan ke lokal
                val currentLocal = getLocalTasks().toMutableList()
                val newId = (System.currentTimeMillis() % 100000).toInt()
                val newTask = TaskModel(id = newId, taskName = name, deadline = deadline, status = status)
                currentLocal.add(0, newTask)
                saveLocalTasks(currentLocal)

                // 2. Coba sync ke Supabase Cloud
                lifecycleScope.launch {
                    try {
                        val payload = mapOf(
                            "task_name" to name,
                            "deadline" to deadline,
                            "status" to status
                        )
                        val response = SupabaseApiClient.apiService.createTask(payload)
                        if (response.isSuccessful) {
                            Log.d("SUPABASE_TASKS", "Berhasil kirim ke Cloud")
                        } else {
                            Log.e("SUPABASE_TASKS", "Cloud error: ${response.code()} ${response.errorBody()?.string()}")
                        }
                    } catch (e: Exception) {
                        Log.e("SUPABASE_TASKS", "Exception: ${e.message}")
                    }
                    loadTasks()
                }

                Toast.makeText(this, "Tugas Berhasil Ditambahkan!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showEditTaskDialog(task: TaskModel) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_task, null)
        val etTaskName = dialogView.findViewById<EditText>(R.id.etDialogTaskName)
        val etDeadline = dialogView.findViewById<EditText>(R.id.etDialogTaskDeadline)
        val rgStatus = dialogView.findViewById<RadioGroup>(R.id.rgTaskStatus)

        etTaskName.setText(task.taskName)
        etDeadline.setText(task.deadline)

        when (task.status.lowercase()) {
            "selesai" -> dialogView.findViewById<RadioButton>(R.id.rbSelesai).isChecked = true
            "proses" -> dialogView.findViewById<RadioButton>(R.id.rbProses).isChecked = true
            else -> dialogView.findViewById<RadioButton>(R.id.rbBelumSelesai).isChecked = true
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Tugas / Agenda")
            .setView(dialogView)
            .setPositiveButton("Update") { dialog, _ ->
                val newName = etTaskName.text.toString().trim()
                val newDeadline = etDeadline.text.toString().trim()
                val newStatus = when (rgStatus.checkedRadioButtonId) {
                    R.id.rbSelesai -> "Selesai"
                    R.id.rbProses -> "Proses"
                    else -> "Belum Selesai"
                }

                if (newName.isEmpty() || newDeadline.isEmpty()) {
                    Toast.makeText(this, "Nama tugas dan deadline tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val currentLocal = getLocalTasks().toMutableList()
                val index = currentLocal.indexOfFirst { it.id == task.id }
                if (index != -1) {
                    currentLocal[index] = task.copy(taskName = newName, deadline = newDeadline, status = newStatus)
                    saveLocalTasks(currentLocal)
                }

                val taskId = task.id
                if (taskId != null) {
                    lifecycleScope.launch {
                        try {
                            val updateMap = mapOf(
                                "task_name" to newName,
                                "deadline" to newDeadline,
                                "status" to newStatus
                            )
                            SupabaseApiClient.apiService.updateTask("eq.$taskId", updateMap)
                        } catch (e: Exception) {
                            Log.e("SUPABASE_TASKS", "Error update: ${e.message}")
                        }
                        loadTasks()
                    }
                } else {
                    loadTasks()
                }

                Toast.makeText(this, "Tugas Berhasil Diperbarui!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showDeleteTaskDialog(task: TaskModel) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus")
            .setMessage("Apakah Anda yakin ingin menghapus tugas \"${task.taskName}\"?")
            .setPositiveButton("Hapus") { dialog, _ ->
                val currentLocal = getLocalTasks().toMutableList()
                currentLocal.removeAll { it.id == task.id }
                saveLocalTasks(currentLocal)

                val taskId = task.id
                if (taskId != null) {
                    lifecycleScope.launch {
                        try {
                            SupabaseApiClient.apiService.deleteTask("eq.$taskId")
                        } catch (e: Exception) {
                            Log.e("SUPABASE_TASKS", "Error delete: ${e.message}")
                        }
                        loadTasks()
                    }
                } else {
                    loadTasks()
                }

                Toast.makeText(this, "Tugas Berhasil Dihapus!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun getLocalTasks(): List<TaskModel> {
        val pref = getSharedPreferences("tasks_pref", Context.MODE_PRIVATE)
        val jsonStr = pref.getString("tasks_list", null) ?: return emptyList()
        val list = mutableListOf<TaskModel>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    TaskModel(
                        id = obj.optInt("id"),
                        taskName = obj.optString("taskName"),
                        deadline = obj.optString("deadline"),
                        status = obj.optString("status")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun saveLocalTasks(tasks: List<TaskModel>) {
        val pref = getSharedPreferences("tasks_pref", Context.MODE_PRIVATE)
        val arr = JSONArray()
        for (t in tasks) {
            val obj = JSONObject().apply {
                put("id", t.id ?: (System.currentTimeMillis() % 100000).toInt())
                put("taskName", t.taskName)
                put("deadline", t.deadline)
                put("status", t.status)
            }
            arr.put(obj)
        }
        pref.edit().putString("tasks_list", arr.toString()).apply()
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