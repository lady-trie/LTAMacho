package com.example.lta_macho.ui.services

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ServiceRepository(context: Context) {

    private val sharedPref = context.getSharedPreferences("services_pref", Context.MODE_PRIVATE)

    fun getServices(): List<ServiceItem> {
        val jsonString = sharedPref.getString("services_list", null)
        if (jsonString.isNullOrEmpty()) {
            val defaultList = createInitialDefaultServices()
            saveServices(defaultList)
            return defaultList
        }

        val list = mutableListOf<ServiceItem>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    ServiceItem(
                        id = obj.optString("id", ""),
                        name = obj.optString("name", ""),
                        vehicleType = obj.optString("vehicleType", "MOBIL"),
                        price = obj.optString("price", "Rp 0"),
                        description = obj.optString("description", ""),
                        estimatedTime = obj.optString("estimatedTime", "30 Menit")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun addService(service: ServiceItem) {
        val current = getServices().toMutableList()
        current.add(0, service)
        saveServices(current)
    }

    fun updateService(service: ServiceItem) {
        val current = getServices().toMutableList()
        val index = current.indexOfFirst { it.id.equals(service.id, ignoreCase = true) }
        if (index != -1) {
            current[index] = service
            saveServices(current)
        }
    }

    fun deleteService(serviceId: String) {
        val current = getServices().toMutableList()
        val index = current.indexOfFirst { it.id.equals(serviceId, ignoreCase = true) }
        if (index != -1) {
            current.removeAt(index)
            saveServices(current)
        }
    }

    fun saveServices(services: List<ServiceItem>) {
        val jsonArray = JSONArray()
        for (item in services) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("vehicleType", item.vehicleType)
                put("price", item.price)
                put("description", item.description)
                put("estimatedTime", item.estimatedTime)
            }
            jsonArray.put(obj)
        }
        sharedPref.edit().putString("services_list", jsonArray.toString()).apply()
    }

    private fun createInitialDefaultServices(): List<ServiceItem> {
        return listOf(
            ServiceItem(
                id = "SRV-01",
                name = "Cuci Mobil Salju + Vacuum",
                vehicleType = "MOBIL",
                price = "Rp 50.000",
                description = "Pembersihan bodi luar busa salju premium, kompresor & vacuum interior.",
                estimatedTime = "45 Menit"
            ),
            ServiceItem(
                id = "SRV-02",
                name = "Cuci Mobil Hidrolik Detailing",
                vehicleType = "MOBIL",
                price = "Rp 85.000",
                description = "Cuci kolong hidrolik, mesin, bodi luar salju & poles kilap permukaan.",
                estimatedTime = "60 Menit"
            ),
            ServiceItem(
                id = "SRV-03",
                name = "Cuci Motor Reguler",
                vehicleType = "MOTOR",
                price = "Rp 20.000",
                description = "Pembersihan bodi motor salju, pengeringan lap microfiber & semir ban.",
                estimatedTime = "25 Menit"
            ),
            ServiceItem(
                id = "SRV-04",
                name = "Cuci Motor Moge / Big Bike",
                vehicleType = "MOTOR",
                price = "Rp 35.000",
                description = "Cuci salju bodi & rantai, pengeringan kompresor angin & pelumas rantai.",
                estimatedTime = "35 Menit"
            ),
            ServiceItem(
                id = "SRV-05",
                name = "Cuci Karpet Tebal (per Pcs)",
                vehicleType = "KARPET",
                price = "Rp 35.000",
                description = "Pencucian sikat halus, pembilasan tekanan tinggi & treatment anti-bakteri.",
                estimatedTime = "24 Jam"
            )
        )
    }
}