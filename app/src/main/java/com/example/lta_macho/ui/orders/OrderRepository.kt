package com.example.lta_macho.ui.orders

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderRepository(context: Context) {

    private val sharedPref = context.getSharedPreferences("orders_pref", Context.MODE_PRIVATE)

    fun getOrders(): List<Order> {
        val jsonString = sharedPref.getString("orders_list", null)
        if (jsonString.isNullOrEmpty()) {
            val defaultList = createInitialDummyData()
            saveOrders(defaultList)
            return defaultList
        }

        val list = mutableListOf<Order>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val rawFoto = obj.optString("fotoPath", "")
                val rawTanggal = obj.optString("tanggal", "")

                list.add(
                    Order(
                        id = obj.optString("id", ""),
                        namaPelanggan = obj.optString("namaPelanggan", ""),
                        platNomor = obj.optString("platNomor", ""),
                        noWhatsapp = obj.optString("noWhatsapp", ""),
                        jenisLayanan = obj.optString("jenisLayanan", ""),
                        totalBiaya = obj.optString("totalBiaya", ""),
                        statusPengerjaan = obj.optString("statusPengerjaan", "Proses"),
                        statusPembayaran = obj.optString("statusPembayaran", "Lunas"),
                        fotoPath = if (rawFoto.isNotEmpty()) rawFoto else null,
                        tanggal = if (rawTanggal.isNotEmpty()) rawTanggal else getCurrentDateStr()
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun addOrder(order: Order) {
        val currentOrders = getOrders().toMutableList()
        currentOrders.add(0, order)
        saveOrders(currentOrders)
    }

    fun updateOrderStatus(orderId: String, newStatusPengerjaan: String) {
        val currentOrders = getOrders().toMutableList()
        val index = currentOrders.indexOfFirst { it.id.equals(orderId, ignoreCase = true) }
        if (index != -1) {
            val oldOrder = currentOrders[index]
            currentOrders[index] = oldOrder.copy(statusPengerjaan = newStatusPengerjaan)
            saveOrders(currentOrders)
        }
    }

    fun deleteOrder(orderId: String) {
        val currentOrders = getOrders().toMutableList()
        val index = currentOrders.indexOfFirst { it.id.equals(orderId, ignoreCase = true) }
        if (index != -1) {
            currentOrders.removeAt(index)
            saveOrders(currentOrders)
        }
    }

    fun saveOrders(orders: List<Order>) {
        val jsonArray = JSONArray()
        for (order in orders) {
            val obj = JSONObject().apply {
                put("id", order.id)
                put("namaPelanggan", order.namaPelanggan)
                put("platNomor", order.platNomor)
                put("noWhatsapp", order.noWhatsapp)
                put("jenisLayanan", order.jenisLayanan)
                put("totalBiaya", order.totalBiaya)
                put("statusPengerjaan", order.statusPengerjaan)
                put("statusPembayaran", order.statusPembayaran)
                put("fotoPath", order.fotoPath ?: "")
                put("tanggal", order.tanggal ?: getCurrentDateStr())
            }
            jsonArray.put(obj)
        }
        sharedPref.edit().putString("orders_list", jsonArray.toString()).apply()
    }

    private fun getCurrentDateStr(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.Builder().setLanguage("id").setRegion("ID").build())
        return sdf.format(Date())
    }

    private fun createInitialDummyData(): List<Order> {
        return listOf(
            Order(
                id = "ORD-001",
                namaPelanggan = "Budi Santoso",
                platNomor = "BM 1234 ABC",
                noWhatsapp = "081234567890",
                jenisLayanan = "Cuci Mobil (Cuci Salju + Vacuum)",
                totalBiaya = "Rp 50.000",
                statusPengerjaan = "Proses",
                statusPembayaran = "Lunas",
                tanggal = getCurrentDateStr()
            ),
            Order(
                id = "ORD-002",
                namaPelanggan = "Masjid Al-Ikhlas",
                platNomor = "Karpet (3 Pcs)",
                noWhatsapp = "085298765432",
                jenisLayanan = "Cuci Karpet Tebal + Odor Treatment",
                totalBiaya = "Rp 105.000",
                statusPengerjaan = "Menunggu",
                statusPembayaran = "Belum Bayar",
                tanggal = getCurrentDateStr()
            ),
            Order(
                id = "ORD-003",
                namaPelanggan = "Siti Aminah",
                platNomor = "BM 5678 XYZ",
                noWhatsapp = "081311223344",
                jenisLayanan = "Cuci Motor Reguler",
                totalBiaya = "Rp 20.000",
                statusPengerjaan = "Selesai",
                statusPembayaran = "Lunas",
                tanggal = getCurrentDateStr()
            ),
            Order(
                id = "ORD-004",
                namaPelanggan = "Randi Pratama",
                platNomor = "BM 9988 DEF",
                noWhatsapp = "082199887766",
                jenisLayanan = "Cuci Mobil Hidrolik Detailing",
                totalBiaya = "Rp 85.000",
                statusPengerjaan = "Selesai",
                statusPembayaran = "Lunas",
                tanggal = getCurrentDateStr()
            )
        )
    }
}