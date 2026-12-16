package com.example.lta_macho.ui.services

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lta_macho.databinding.ActivitySelectServiceBinding

class SelectServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelectServiceBinding
    private lateinit var serviceRepository: ServiceRepository
    private lateinit var serviceAdapter: ServiceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        serviceRepository = ServiceRepository(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pilih Paket Layanan Cuci"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        setupRecyclerView()
        loadServiceData()
    }

    private fun setupRecyclerView() {
        serviceAdapter = ServiceAdapter { service ->
            val resultIntent = Intent().apply {
                putExtra("EXTRA_SERVICE_NAME", service.name)
                putExtra("EXTRA_SERVICE_PRICE", service.price)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        binding.rvSelectServices.apply {
            layoutManager = LinearLayoutManager(this@SelectServiceActivity)
            adapter = serviceAdapter
        }
    }

    private fun loadServiceData() {
        val services = serviceRepository.getServices()
        serviceAdapter.submitList(services)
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