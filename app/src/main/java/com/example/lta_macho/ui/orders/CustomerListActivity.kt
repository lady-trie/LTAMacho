package com.example.lta_macho.ui.orders

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.R
import com.example.lta_macho.databinding.ActivityCustomerListBinding
import java.text.NumberFormat
import java.util.Locale

data class CustomerItem(
    val nama: String,
    val noHp: String,
    val jumlahCuci: Int,
    val totalSpent: Int
)

class CustomerListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerListBinding
    private lateinit var orderRepository: OrderRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderRepository = OrderRepository(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Data Pelanggan WashTrack"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        loadCustomerList()
    }

    private fun loadCustomerList() {
        val orders = orderRepository.getOrders()
        val customerMap = mutableMapOf<String, CustomerItem>()

        for (order in orders) {
            val key = order.namaPelanggan.lowercase().trim()
            val cleanStr = order.totalBiaya.replace("[^0-9]".toRegex(), "")
            val biayaVal = cleanStr.toIntOrNull() ?: 0

            val existing = customerMap[key]
            if (existing != null) {
                customerMap[key] = existing.copy(
                    jumlahCuci = existing.jumlahCuci + 1,
                    totalSpent = existing.totalSpent + biayaVal
                )
            } else {
                customerMap[key] = CustomerItem(
                    nama = order.namaPelanggan,
                    noHp = order.noWhatsapp,
                    jumlahCuci = 1,
                    totalSpent = biayaVal
                )
            }
        }

        val customerList = customerMap.values.toList()
        binding.tvCustomerTotalHeader.text = "Total ${customerList.size} Pelanggan Terdaftar"

        val adapter = CustomerAdapter(this, customerList)
        binding.listViewCustomers.adapter = adapter

        binding.listViewCustomers.setOnItemClickListener { _, _, position, _ ->
            val customer = customerList[position]
            val message = "Halo Kak ${customer.nama}, terima kasih telah menjadi pelanggan setia WashTrack!"
            WhatsAppHelper.sendWhatsAppMessage(this, customer.noHp, message)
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

    // Custom ArrayAdapter for ListView
    private class CustomerAdapter(
        context: Context,
        private val customers: List<CustomerItem>
    ) : ArrayAdapter<CustomerItem>(context, R.layout.item_customer, customers) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_customer, parent, false)
            val item = customers[position]

            val tvName = view.findViewById<TextView>(R.id.tvCustomerName)
            val tvPhone = view.findViewById<TextView>(R.id.tvCustomerPhone)
            val tvVisit = view.findViewById<TextView>(R.id.tvCustomerVisitCount)
            val tvSpent = view.findViewById<TextView>(R.id.tvCustomerTotalSpent)

            tvName.text = item.nama
            tvPhone.text = item.noHp
            tvVisit.text = "${item.jumlahCuci}x Cuci"

            val formatRupiah = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
            formatRupiah.maximumFractionDigits = 0
            tvSpent.text = formatRupiah.format(item.totalSpent)

            return view
        }
    }
}