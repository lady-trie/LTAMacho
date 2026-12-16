package com.example.lta_macho.ui.orders

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.lta_macho.R
import com.example.lta_macho.databinding.BottomSheetOrderActionBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class OrderActionBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetOrderActionBinding? = null
    private val binding get() = _binding!!

    private lateinit var order: Order
    private lateinit var orderRepository: OrderRepository
    var onOrderChangedListener: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)

        val argOrder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getSerializable(ARG_ORDER, Order::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getSerializable(ARG_ORDER) as? Order
        }

        if (argOrder != null) {
            order = argOrder
        } else {
            dismiss()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetOrderActionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        orderRepository = OrderRepository(requireContext())

        binding.tvBsCustomerName.text = order.namaPelanggan
        binding.tvBsPlateAndService.text = "${order.platNomor} • ${order.jenisLayanan}"
        binding.tvBsStatusBadge.text = order.statusPengerjaan

        when (order.statusPengerjaan.lowercase()) {
            "selesai", "siap diambil" -> {
                binding.tvBsStatusBadge.setBackgroundResource(R.drawable.bg_badge_done)
                binding.tvBsStatusBadge.setTextColor(requireContext().getColor(R.color.status_done_text))
            }
            "proses", "dicuci" -> {
                binding.tvBsStatusBadge.setBackgroundResource(R.drawable.bg_badge_process)
                binding.tvBsStatusBadge.setTextColor(requireContext().getColor(R.color.primary_blue))
            }
            else -> {
                binding.tvBsStatusBadge.setBackgroundResource(R.drawable.bg_badge_pending)
                binding.tvBsStatusBadge.setTextColor(requireContext().getColor(R.color.status_pending_text))
            }
        }

        binding.btnBsMarkDone.setOnClickListener {
            orderRepository.updateOrderStatus(order.id, "Selesai")
            Toast.makeText(requireContext(), "Status antrean diubah menjadi Selesai!", Toast.LENGTH_SHORT).show()
            onOrderChangedListener?.invoke()
            dismiss()
        }

        binding.btnBsMarkProcess.setOnClickListener {
            orderRepository.updateOrderStatus(order.id, "Proses")
            Toast.makeText(requireContext(), "Status antrean diubah menjadi Proses!", Toast.LENGTH_SHORT).show()
            onOrderChangedListener?.invoke()
            dismiss()
        }

        binding.btnBsViewReceipt.setOnClickListener {
            val intent = Intent(requireContext(), ThirdResultActivity::class.java).apply {
                putExtra("EXTRA_NAMA", order.namaPelanggan)
                putExtra("EXTRA_PLAT", order.platNomor)
                putExtra("EXTRA_NO_HP", order.noWhatsapp)
                putExtra("EXTRA_LAYANAN", order.jenisLayanan)
                putExtra("EXTRA_TOTAL", order.totalBiaya)
                putExtra("EXTRA_STATUS_PENGERJAAN", order.statusPengerjaan)
                putExtra("EXTRA_STATUS_PEMBAYARAN", order.statusPembayaran)
            }
            startActivity(intent)
            dismiss()
        }

        binding.btnBsViewDetail.setOnClickListener {
            val intent = Intent(requireContext(), OrderDetailActivity::class.java).apply {
                putExtra("EXTRA_ORDER", order)
            }
            startActivity(intent)
            dismiss()
        }

        binding.btnBsSendWa.setOnClickListener {
            val message = WhatsAppHelper.buildReceiptMessage(order)
            WhatsAppHelper.sendWhatsAppMessage(requireContext(), order.noWhatsapp, message)
            dismiss()
        }

        binding.btnBsDeleteOrder.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Hapus Antrean")
                .setMessage("Apakah Anda yakin ingin menghapus antrean ${order.platNomor} (${order.namaPelanggan})?")
                .setPositiveButton("Hapus") { dialog, _ ->
                    orderRepository.deleteOrder(order.id)
                    Toast.makeText(requireContext(), "Antrean berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    onOrderChangedListener?.invoke()
                    dialog.dismiss()
                    dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ORDER = "arg_order"

        fun newInstance(order: Order): OrderActionBottomSheet {
            val fragment = OrderActionBottomSheet()
            val bundle = Bundle().apply {
                putSerializable(ARG_ORDER, order)
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}