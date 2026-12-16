package com.example.lta_macho.ui.orders

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.MenuItem
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.lta_macho.R
import com.example.lta_macho.databinding.ActivityThirdBinding
import com.example.lta_macho.ui.services.SelectServiceActivity
import java.io.File
import java.io.FileOutputStream

class ThirdActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThirdBinding
    private lateinit var orderRepository: OrderRepository
    private var capturedPhotoPath: String? = null
    private var selectedCatalogServiceName: String? = null
    private var selectedCatalogServicePrice: String? = null

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            binding.imgFotoKendaraan.apply {
                setImageBitmap(bitmap)
                scaleType = ImageView.ScaleType.CENTER_CROP
                imageTintList = null
            }
            capturedPhotoPath = saveBitmapToFile(bitmap)
            Toast.makeText(this, "Foto Kendaraan Berhasil Diambil!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Batal mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    private val selectServiceLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            selectedCatalogServiceName = result.data?.getStringExtra("EXTRA_SERVICE_NAME")
            selectedCatalogServicePrice = result.data?.getStringExtra("EXTRA_SERVICE_PRICE")
            if (selectedCatalogServiceName != null && selectedCatalogServicePrice != null) {
                Toast.makeText(this, "Dipilih: $selectedCatalogServiceName ($selectedCatalogServicePrice)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityThirdBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderRepository = OrderRepository(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Tambah Transaksi Cucian"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.btnAmbilFoto.setOnClickListener {
            takePictureLauncher.launch(null)
        }

        binding.btnSelectServiceCatalog.setOnClickListener {
            val intent = Intent(this, SelectServiceActivity::class.java)
            selectServiceLauncher.launch(intent)
        }

        binding.btnKirim.setOnClickListener {
            val order = createOrderFromInput() ?: return@setOnClickListener

            orderRepository.addOrder(order)
            Toast.makeText(this, "Transaksi Berhasil Disimpan!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, ThirdResultActivity::class.java).apply {
                putExtra("EXTRA_NAMA", order.namaPelanggan)
                putExtra("EXTRA_PLAT", order.platNomor)
                putExtra("EXTRA_NO_HP", order.noWhatsapp)
                putExtra("EXTRA_LAYANAN", order.jenisLayanan)
                putExtra("EXTRA_TOTAL", order.totalBiaya)
                putExtra("EXTRA_STATUS_PENGERJAAN", order.statusPengerjaan)
                putExtra("EXTRA_STATUS_PEMBAYARAN", order.statusPembayaran)
                putExtra("EXTRA_ORDER", order)
            }
            startActivity(intent)
            finish()
        }

        binding.btnKirimWaDirect.setOnClickListener {
            val order = createOrderFromInput() ?: return@setOnClickListener

            orderRepository.addOrder(order)

            val message = WhatsAppHelper.buildReceiptMessage(order)
            WhatsAppHelper.sendWhatsAppMessage(this, order.noWhatsapp, message)
            finish()
        }
    }

    private fun createOrderFromInput(): Order? {
        val nama = binding.inputNama.text.toString().trim()
        val plat = binding.inputPlat.text.toString().trim()
        val noHp = binding.inputNoHp.text.toString().trim()

        val (jenisLayanan, totalBiaya) = if (selectedCatalogServiceName != null && selectedCatalogServicePrice != null) {
            selectedCatalogServiceName!! to selectedCatalogServicePrice!!
        } else {
            when (binding.rgJenisLayanan.checkedRadioButtonId) {
                R.id.rbCuciMobil -> "Cuci Mobil (Cuci Salju + Vacuum)" to "Rp 50.000"
                R.id.rbCuciMotor -> "Cuci Motor Reguler" to "Rp 20.000"
                R.id.rbCuciKarpet -> "Cuci Karpet / Laundry" to "Rp 35.000"
                else -> "Cuci Mobil (Cuci Salju + Vacuum)" to "Rp 50.000"
            }
        }

        val statusPembayaran = when (binding.rgStatusBayar.checkedRadioButtonId) {
            R.id.rbBayarLunas -> "Lunas"
            R.id.rbBelumBayar -> "Belum Bayar"
            else -> "Lunas"
        }

        if (nama.isEmpty() || plat.isEmpty() || noHp.isEmpty()) {
            Toast.makeText(this, "Harap lengkapi Nama, Plat Nomor, dan No. WhatsApp!", Toast.LENGTH_SHORT).show()
            return null
        }

        val orderId = "ORD-${System.currentTimeMillis().toString().takeLast(4)}"
        return Order(
            id = orderId,
            namaPelanggan = nama,
            platNomor = plat,
            noWhatsapp = noHp,
            jenisLayanan = jenisLayanan,
            totalBiaya = totalBiaya,
            statusPengerjaan = "Proses",
            statusPembayaran = statusPembayaran,
            fotoPath = capturedPhotoPath
        )
    }

    private fun saveBitmapToFile(bitmap: Bitmap): String? {
        return try {
            val file = File(cacheDir, "vehicle_${System.currentTimeMillis()}.jpg")
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.flush()
            fos.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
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