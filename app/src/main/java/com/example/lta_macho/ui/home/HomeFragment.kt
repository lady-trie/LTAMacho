package com.example.lta_macho.ui.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.lta_macho.BaseActivity
import com.example.lta_macho.auth.AuthActivity
import com.example.lta_macho.databinding.FragmentHomeBinding
import com.example.lta_macho.ui.help.HelpAboutActivity
import com.example.lta_macho.ui.help.WebViewActivity
import com.example.lta_macho.ui.notes.NotesActivity
import com.example.lta_macho.ui.orders.CustomerListActivity
import com.example.lta_macho.ui.orders.HistoryActivity
import com.example.lta_macho.ui.orders.Order
import com.example.lta_macho.ui.orders.OrderActionBottomSheet
import com.example.lta_macho.ui.orders.OrderRepository
import com.example.lta_macho.ui.orders.ReportActivity
import com.example.lta_macho.ui.orders.ThirdActivity
import com.example.lta_macho.ui.profile.DeveloperProfileActivity
import com.example.lta_macho.ui.profile.StoreSettingsActivity
import com.example.lta_macho.ui.services.ManageServicesActivity
import com.example.lta_macho.ui.tasks.TasksActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var orderRepository: OrderRepository

    private val qrScanLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            val scannedText = result.contents
            handleScannedQrResult(scannedText)
        } else {
            Toast.makeText(requireContext(), "Batal memindai QR Code", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as? BaseActivity)?.setToolbarTitle("WASHTRACK BERANDA")
        orderRepository = OrderRepository(requireContext())

        setupGreeting()
        loadDashboardStatistics()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        loadDashboardStatistics()
    }

    private fun setupGreeting() {
        val sharedPref = requireActivity().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val userPref = requireActivity().getSharedPreferences("UserPref", Context.MODE_PRIVATE)

        val username = sharedPref.getString("username", null)
            ?: userPref.getString("username", null)

        if (!username.isNullOrEmpty()) {
            binding.tvGreeting.text = "Halo, $username!"
        } else {
            binding.tvGreeting.text = "Halo, Owner WashTrack!"
        }
    }

    private fun loadDashboardStatistics() {
        val orders = orderRepository.getOrders()

        var totalPendapatanVal = 0
        var activeCount = 0
        var completedCount = 0

        for (order in orders) {
            val cleanBiayaStr = order.totalBiaya.replace("[^0-9]".toRegex(), "")
            val biayaVal = cleanBiayaStr.toIntOrNull() ?: 0

            if (order.statusPembayaran.equals("Lunas", ignoreCase = true)) {
                totalPendapatanVal += biayaVal
            }

            when (order.statusPengerjaan.lowercase()) {
                "selesai", "siap diambil" -> completedCount++
                else -> activeCount++
            }
        }

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
        formatRupiah.maximumFractionDigits = 0
        val formattedPendapatan = formatRupiah.format(totalPendapatanVal)

        binding.tvTotalPendapatan.text = formattedPendapatan
        binding.tvAntreanAktif.text = "$activeCount Kendaraan"
        binding.tvCucianSelesai.text = "$completedCount Cucian"
    }

    private fun setupClickListeners() {
        binding.cardInputTransaksi.setOnClickListener {
            val intent = Intent(requireContext(), ThirdActivity::class.java)
            startActivity(intent)
        }

        binding.cardDaftarAntrean.setOnClickListener {
            (requireActivity() as? BaseActivity)?.selectOrdersTab()
        }

        binding.cardScanQrHome.setOnClickListener {
            startQrScanner()
        }

        binding.cardNotes.setOnClickListener {
            val intent = Intent(requireContext(), NotesActivity::class.java)
            startActivity(intent)
        }

        binding.cardTasks.setOnClickListener {
            val intent = Intent(requireContext(), TasksActivity::class.java)
            startActivity(intent)
        }

        binding.cardLayananTarif.setOnClickListener {
            val intent = Intent(requireContext(), ManageServicesActivity::class.java)
            startActivity(intent)
        }

        binding.cardProfilDeveloper.setOnClickListener {
            val intent = Intent(requireContext(), DeveloperProfileActivity::class.java)
            startActivity(intent)
        }

        binding.cardWebView.setOnClickListener {
            val intent = Intent(requireContext(), WebViewActivity::class.java)
            startActivity(intent)
        }

        binding.cardLogout.setOnClickListener {
            showLogoutDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun startQrScanner() {
        val options = ScanOptions().apply {
            setPrompt("Arahkan kamera ke QR Code Nota WashTrack")
            setBeepEnabled(true)
            setOrientationLocked(false)
            setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity::class.java)
        }
        qrScanLauncher.launch(options)
    }

    private fun handleScannedQrResult(scannedText: String) {
        val parts = scannedText.split("|")
        val orderIdQuery = if (parts.size >= 2) parts[1] else scannedText
        val platQuery = if (parts.size >= 3) parts[2] else ""

        val orders = orderRepository.getOrders()
        val matchedOrder = orders.find {
            it.id.equals(orderIdQuery, ignoreCase = true) ||
                    it.platNomor.equals(orderIdQuery, ignoreCase = true) ||
                    (platQuery.isNotEmpty() && it.platNomor.contains(platQuery, ignoreCase = true))
        }

        if (matchedOrder != null) {
            val bottomSheet = OrderActionBottomSheet.newInstance(matchedOrder)
            bottomSheet.onOrderChangedListener = {
                loadDashboardStatistics()
            }
            bottomSheet.show(childFragmentManager, "OrderActionBottomSheet")
        } else {
            AlertDialog.Builder(requireContext())
                .setTitle("Hasil Scan QR Code")
                .setMessage("Teks QR: $scannedText\n\nData antrean tidak ditemukan di database lokal.")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun?")
            .setPositiveButton("Ya") { dialog, _ ->
                val sharedPref = requireActivity().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.remove("isLogin")
                editor.remove("username")
                editor.apply()

                dialog.dismiss()

                val intent = Intent(requireContext(), AuthActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}