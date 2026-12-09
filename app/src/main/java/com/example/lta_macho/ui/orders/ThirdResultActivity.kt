package com.example.lta_macho.ui.orders

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.databinding.ActivityThirdResultBinding
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class ThirdResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThirdResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityThirdResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Status & Struk Transaksi"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        val nama = intent.getStringExtra("EXTRA_NAMA") ?: "Tidak Diisi"
        val plat = intent.getStringExtra("EXTRA_PLAT") ?: "Tidak Diisi"
        val noHp = intent.getStringExtra("EXTRA_NO_HP") ?: "Tidak Diisi"
        val layanan = intent.getStringExtra("EXTRA_LAYANAN") ?: "Tidak Diisi"
        val total = intent.getStringExtra("EXTRA_TOTAL") ?: "-"
        val statusPengerjaan = intent.getStringExtra("EXTRA_STATUS_PENGERJAAN") ?: "Proses"
        val statusPembayaran = intent.getStringExtra("EXTRA_STATUS_PEMBAYARAN") ?: "Lunas"

        binding.txtNamaResult.text = nama
        binding.txtPlatResult.text = plat
        binding.txtNoHpResult.text = noHp
        binding.txtLayananResult.text = layanan
        binding.txtTotalResult.text = total
        binding.txtStatusPengerjaanResult.text = statusPengerjaan
        binding.txtStatusPembayaranResult.text = statusPembayaran

        val orderId = "STRUK-${System.currentTimeMillis().toString().takeLast(4)}"
        val order = Order(
            id = orderId,
            namaPelanggan = nama,
            platNomor = plat,
            noWhatsapp = noHp,
            jenisLayanan = layanan,
            totalBiaya = total,
            statusPengerjaan = statusPengerjaan,
            statusPembayaran = statusPembayaran
        )

        // Generate QR Code Nota (Meeting 14)
        generateQrCode("WASHTRACK|${order.id}|${order.platNomor}")

        binding.btnKirimWaResult.setOnClickListener {
            val message = WhatsAppHelper.buildReceiptMessage(order)
            WhatsAppHelper.sendWhatsAppMessage(this, noHp, message)
        }

        binding.btnExportPdf.setOnClickListener {
            PdfExporter.exportOrderToPdf(this, order)
        }

        binding.btnSelesai.setOnClickListener {
            finish()
        }
    }

    private fun generateQrCode(content: String) {
        try {
            val barcodeEncoder = BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(content, BarcodeFormat.QR_CODE, 400, 400)
            binding.imgQrCodeResult.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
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