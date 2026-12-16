package com.example.lta_macho.ui.services

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lta_macho.R
import com.example.lta_macho.databinding.ActivityManageServicesBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ManageServicesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageServicesBinding
    private lateinit var serviceRepository: ServiceRepository
    private lateinit var serviceAdapter: ServiceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageServicesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        serviceRepository = ServiceRepository(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kelola Layanan & Tarif"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        setupRecyclerView()
        loadServiceData()

        binding.btnAddService.setOnClickListener {
            showAddEditServiceDialog(null)
        }
    }

    private fun setupRecyclerView() {
        serviceAdapter = ServiceAdapter { service ->
            showServiceActionDialog(service)
        }

        binding.rvManageServices.apply {
            layoutManager = LinearLayoutManager(this@ManageServicesActivity)
            adapter = serviceAdapter
        }
    }

    private fun loadServiceData() {
        val services = serviceRepository.getServices()
        serviceAdapter.submitList(services)
        binding.tvServiceCountHeader.text = "${services.size} Layanan Aktif"
    }

    private fun showServiceActionDialog(service: ServiceItem) {
        val options = arrayOf("Edit Layanan", "Hapus Layanan")
        AlertDialog.Builder(this)
            .setTitle(service.name)
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showAddEditServiceDialog(service)
                    1 -> confirmDeleteService(service)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddEditServiceDialog(existingService: ServiceItem?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_service, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val etName = dialogView.findViewById<TextInputEditText>(R.id.etServiceName)
        val etType = dialogView.findViewById<TextInputEditText>(R.id.etServiceType)
        val etPrice = dialogView.findViewById<TextInputEditText>(R.id.etServicePrice)
        val etDesc = dialogView.findViewById<TextInputEditText>(R.id.etServiceDesc)

        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancelServiceDialog)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btnSaveServiceDialog)

        if (existingService != null) {
            etName.setText(existingService.name)
            etType.setText(existingService.vehicleType)
            etPrice.setText(existingService.price)
            etDesc.setText(existingService.description)
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val type = etType.text.toString().trim()
            val price = etPrice.text.toString().trim()
            val desc = etDesc.text.toString().trim()

            if (name.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Harap lengkapi Nama dan Harga Layanan!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (existingService != null) {
                val updated = existingService.copy(
                    name = name,
                    vehicleType = if (type.isEmpty()) "MOBIL" else type,
                    price = price,
                    description = desc
                )
                serviceRepository.updateService(updated)
                Toast.makeText(this, "Layanan berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            } else {
                val newId = "SRV-${System.currentTimeMillis().toString().takeLast(3)}"
                val newService = ServiceItem(
                    id = newId,
                    name = name,
                    vehicleType = if (type.isEmpty()) "MOBIL" else type,
                    price = price,
                    description = desc,
                    estimatedTime = "30 Menit"
                )
                serviceRepository.addService(newService)
                Toast.makeText(this, "Layanan baru berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
            }

            loadServiceData()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun confirmDeleteService(service: ServiceItem) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Layanan")
            .setMessage("Apakah Anda yakin ingin menghapus ${service.name}?")
            .setPositiveButton("Hapus") { dialog, _ ->
                serviceRepository.deleteService(service.id)
                Toast.makeText(this, "Layanan dihapus!", Toast.LENGTH_SHORT).show()
                loadServiceData()
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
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