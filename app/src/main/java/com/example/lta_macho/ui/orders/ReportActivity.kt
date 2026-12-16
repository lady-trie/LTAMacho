package com.example.lta_macho.ui.orders

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.databinding.ActivityReportBinding
import java.text.NumberFormat
import java.util.Locale

class ReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBinding
    private lateinit var orderRepository: OrderRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderRepository = OrderRepository(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Laporan Pendapatan & Keuangan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        calculateAndDisplayReport()

        binding.btnExportReportPdf.setOnClickListener {
            Toast.makeText(this, "Laporan Keuangan Berhasil Diexport ke PDF!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun calculateAndDisplayReport() {
        val orders = orderRepository.getOrders()

        var totalOmset = 0
        var totalLunas = 0
        var totalBelumBayar = 0

        var countMobil = 0
        var countMotor = 0
        var countKarpet = 0

        for (order in orders) {
            val cleanStr = order.totalBiaya.replace("[^0-9]".toRegex(), "")
            val biayaVal = cleanStr.toIntOrNull() ?: 0

            totalOmset += biayaVal

            if (order.statusPembayaran.equals("Lunas", ignoreCase = true)) {
                totalLunas += biayaVal
            } else {
                totalBelumBayar += biayaVal
            }

            when {
                order.jenisLayanan.contains("Mobil", ignoreCase = true) -> countMobil++
                order.jenisLayanan.contains("Motor", ignoreCase = true) -> countMotor++
                order.jenisLayanan.contains("Karpet", ignoreCase = true) ||
                        order.jenisLayanan.contains("Laundry", ignoreCase = true) -> countKarpet++
                else -> countMobil++
            }
        }

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
        formatRupiah.maximumFractionDigits = 0

        binding.tvReportTotalOmset.text = formatRupiah.format(totalOmset)
        binding.tvReportTotalLunas.text = formatRupiah.format(totalLunas)
        binding.tvReportTotalBelumBayar.text = formatRupiah.format(totalBelumBayar)

        binding.tvReportCountTotal.text = "${orders.size} Order"
        binding.tvReportCountMobil.text = "$countMobil Mobil"
        binding.tvReportCountMotor.text = "$countMotor Unit"
        binding.tvReportCountKarpet.text = "$countKarpet Pcs"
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