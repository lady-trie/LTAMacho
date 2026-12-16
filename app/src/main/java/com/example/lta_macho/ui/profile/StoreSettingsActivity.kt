package com.example.lta_macho.ui.profile

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.databinding.ActivityStoreSettingsBinding

class StoreSettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStoreSettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoreSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pengaturan Toko & Akun"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        loadStoreSettings()

        binding.switchStoreStatus.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tvStoreStatusSub.text = "Toko Sedang Buka & Menerima Antrean"
            } else {
                binding.tvStoreStatusSub.text = "Toko Sedang Tutup"
            }
        }

        binding.btnSaveStoreSettings.setOnClickListener {
            saveStoreSettings()
        }
    }

    private fun loadStoreSettings() {
        val sharedPref = getSharedPreferences("store_pref", Context.MODE_PRIVATE)

        val name = sharedPref.getString("store_name", "WashTrack Express Wash")
        val address = sharedPref.getString("store_address", "Jl. Sudirman No. 123, Pekanbaru")
        val phone = sharedPref.getString("store_phone", "081234567890")
        val hours = sharedPref.getString("store_hours", "08:00 - 18:00 WIB")
        val cashier = sharedPref.getString("cashier_name", "Admin Kasir WashTrack")
        val isOpen = sharedPref.getBoolean("store_is_open", true)

        binding.etStoreName.setText(name)
        binding.etStoreAddress.setText(address)
        binding.etStorePhone.setText(phone)
        binding.etStoreHours.setText(hours)
        binding.etCashierName.setText(cashier)

        binding.switchStoreStatus.isChecked = isOpen
        if (isOpen) {
            binding.tvStoreStatusSub.text = "Toko Sedang Buka & Menerima Antrean"
        } else {
            binding.tvStoreStatusSub.text = "Toko Sedang Tutup"
        }
    }

    private fun saveStoreSettings() {
        val sharedPref = getSharedPreferences("store_pref", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()

        editor.putString("store_name", binding.etStoreName.text.toString().trim())
        editor.putString("store_address", binding.etStoreAddress.text.toString().trim())
        editor.putString("store_phone", binding.etStorePhone.text.toString().trim())
        editor.putString("store_hours", binding.etStoreHours.text.toString().trim())
        editor.putString("cashier_name", binding.etCashierName.text.toString().trim())
        editor.putBoolean("store_is_open", binding.switchStoreStatus.isChecked)

        editor.apply()

        Toast.makeText(this, "Pengaturan toko berhasil disimpan!", Toast.LENGTH_SHORT).show()
        finish()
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