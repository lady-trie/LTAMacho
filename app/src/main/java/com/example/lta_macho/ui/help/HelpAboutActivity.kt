package com.example.lta_macho.ui.help

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.databinding.ActivityHelpAboutBinding
import com.example.lta_macho.ui.orders.WhatsAppHelper

class HelpAboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHelpAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Bantuan, FAQ & Tentang WashTrack"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.btnContactSupport.setOnClickListener {
            val message = "Halo Tim Support WashTrack, saya butuh bantuan mengenai penggunaan aplikasi."
            WhatsAppHelper.sendWhatsAppMessage(this, "081234567890", message)
        }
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