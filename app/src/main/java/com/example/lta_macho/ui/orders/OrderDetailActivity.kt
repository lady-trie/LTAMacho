package com.example.lta_macho.ui.orders

import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.R
import com.example.lta_macho.databinding.ActivityOrderDetailBinding

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private lateinit var orderRepository: OrderRepository
    private lateinit var order: Order

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderRepository = OrderRepository(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Order & Foto Bukti"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        val argOrder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("EXTRA_ORDER", Order::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("EXTRA_ORDER") as? Order
        }

        if (argOrder != null) {
            order = argOrder
            displayOrderDetails()
        } else {
            Toast.makeText(this, "Data order tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun displayOrderDetails() {
        binding.tvDetailOrderId.text = "ID: ${order.id}"
        binding.tvDetailNama.text = order.namaPelanggan
        binding.tvDetailPlat.text = order.platNomor
        binding.tvDetailNoHp.text = order.noWhatsapp
        binding.tvDetailLayanan.text = order.jenisLayanan
        binding.tvDetailTotal.text = order.totalBiaya
        binding.tvDetailStatusPengerjaan.text = order.statusPengerjaan
        binding.tvDetailStatusPembayaran.text = order.statusPembayaran

        when (order.statusPengerjaan.lowercase()) {
            "selesai", "siap diambil" -> {
                binding.tvDetailStatusPengerjaan.setBackgroundResource(R.drawable.bg_badge_done)
                binding.tvDetailStatusPengerjaan.setTextColor(getColor(R.color.status_done_text))
            }
            "proses", "dicuci" -> {
                binding.tvDetailStatusPengerjaan.setBackgroundResource(R.drawable.bg_badge_process)
                binding.tvDetailStatusPengerjaan.setTextColor(getColor(R.color.primary_blue))
            }
            else -> {
                binding.tvDetailStatusPengerjaan.setBackgroundResource(R.drawable.bg_badge_pending)
                binding.tvDetailStatusPengerjaan.setTextColor(getColor(R.color.status_pending_text))
            }
        }

        if (!order.fotoPath.isNullOrEmpty()) {
            try {
                val bitmap = BitmapFactory.decodeFile(order.fotoPath)
                if (bitmap != null) {
                    binding.imgFotoKendaraanDetail.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        binding.btnUpdateSelesaiDetail.setOnClickListener {
            orderRepository.updateOrderStatus(order.id, "Selesai")
            binding.tvDetailStatusPengerjaan.text = "Selesai"
            binding.tvDetailStatusPengerjaan.setBackgroundResource(R.drawable.bg_badge_done)
            binding.tvDetailStatusPengerjaan.setTextColor(getColor(R.color.status_done_text))
            Toast.makeText(this, "Status antrean diperbarui menjadi Selesai!", Toast.LENGTH_SHORT).show()
        }

        binding.btnKirimWaDetail.setOnClickListener {
            val message = WhatsAppHelper.buildReceiptMessage(order)
            WhatsAppHelper.sendWhatsAppMessage(this, order.noWhatsapp, message)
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