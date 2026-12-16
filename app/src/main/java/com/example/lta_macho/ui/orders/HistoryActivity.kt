package com.example.lta_macho.ui.orders

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lta_macho.databinding.ActivityHistoryBinding
import java.text.NumberFormat
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var orderRepository: OrderRepository
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderRepository = OrderRepository(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Riwayat Transaksi Selesai"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        setupRecyclerView()
        loadHistoryData()
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(
            onSendWaClick = { order ->
                val message = WhatsAppHelper.buildReceiptMessage(order)
                WhatsAppHelper.sendWhatsAppMessage(this, order.noWhatsapp, message)
            },
            onItemClick = { order ->
                val intent = Intent(this, OrderDetailActivity::class.java).apply {
                    putExtra("EXTRA_ORDER", order)
                }
                startActivity(intent)
            }
        )

        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(this@HistoryActivity)
            adapter = orderAdapter
        }
    }

    private fun loadHistoryData() {
        val allOrders = orderRepository.getOrders()
        val completedOrders = allOrders.filter {
            it.statusPengerjaan.equals("Selesai", ignoreCase = true) ||
                    it.statusPengerjaan.equals("Siap Diambil", ignoreCase = true)
        }

        var totalPendapatanVal = 0
        for (order in completedOrders) {
            val cleanStr = order.totalBiaya.replace("[^0-9]".toRegex(), "")
            totalPendapatanVal += cleanStr.toIntOrNull() ?: 0
        }

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
        formatRupiah.maximumFractionDigits = 0

        binding.tvHistoryTotalPendapatan.text = formatRupiah.format(totalPendapatanVal)
        binding.tvHistoryTotalCount.text = "${completedOrders.size} Cucian Selesai"

        orderAdapter.submitList(completedOrders)

        if (completedOrders.isEmpty()) {
            binding.tvEmptyHistory.visibility = View.VISIBLE
            binding.rvHistory.visibility = View.GONE
        } else {
            binding.tvEmptyHistory.visibility = View.GONE
            binding.rvHistory.visibility = View.VISIBLE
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