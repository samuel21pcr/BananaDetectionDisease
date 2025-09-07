package com.example.deteksiapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.deteksiapp.databinding.ActivityDetectionBinding // Sesuaikan dengan nama file XML Anda
import java.io.IOException

// DIUBAH: Implementasi dari listener yang baru
class DetectionActivity : AppCompatActivity(), ImageClassifierHelper.ClassifierListener {

    private lateinit var binding: ActivityDetectionBinding // Sesuaikan dengan nama file XML Anda
    private lateinit var classifierHelper: ImageClassifierHelper
    private var currentBitmap: Bitmap? = null

    // DITAMBAHKAN: Variabel untuk menyimpan ID layout dari hasil deteksi
    private var lastDetectionLayoutId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        classifierHelper = ImageClassifierHelper(context = this, listener = this)

        setupButtonListeners()
    }

    private fun setupButtonListeners() {
        binding.backButton.setOnClickListener {
            // Perintah ini akan kembali ke activity sebelumnya (MainActivity)
            onBackPressedDispatcher.onBackPressed()
        }

        binding.uploadBtn.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.cameraBtn.setOnClickListener {
            // Kode ini sudah benar untuk mengecek izin dan membuka kamera
            when (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)) {
                PackageManager.PERMISSION_GRANTED -> cameraLauncher.launch(null)
                else -> requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        binding.detectBtn.setOnClickListener {
            currentBitmap?.let {
                classifierHelper.classify(it)
            } ?: run {
                Toast.makeText(this, "Silakan pilih gambar terlebih dahulu.", Toast.LENGTH_SHORT).show()
            }
        }

        // DITAMBAHKAN: Listener untuk tombol lihat detail
        binding.btnLihatDetail.setOnClickListener {
            if (lastDetectionLayoutId != 0) {
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra("LAYOUT_ID", lastDetectionLayoutId)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Tidak ada detail untuk ditampilkan.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onError(error: String) {
        runOnUiThread {
            Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            binding.detectBtn.isEnabled = false
        }
    }

    // DIUBAH: Menerima label dan skor, lalu memprosesnya
    override fun onResults(label: String, confidence: Float) {
        runOnUiThread {
            if (label.isNotEmpty() && confidence > 0.5f) {
                val resultText = "Hasil: $label\nKeyakinan: ${"%.2f".format(confidence * 100)}%"
                binding.resultTextView.text = resultText

                // Tentukan ID layout berdasarkan label yang terdeteksi
                lastDetectionLayoutId = getLayoutIdForLabel(label)

                // Tampilkan tombol "Lihat Detail" jika layout ditemukan
                if (lastDetectionLayoutId != 0) {
                    binding.btnLihatDetail.visibility = View.VISIBLE
                }

            } else {
                binding.resultTextView.text = "Tidak dapat mengklasifikasikan gambar."
                binding.btnLihatDetail.visibility = View.GONE
            }
        }
    }

    // DITAMBAHKAN: Fungsi untuk memetakan label ke ID layout deskripsi
    private fun getLayoutIdForLabel(label: String): Int {
        return when (label) {
            // --- JENIS PISANG ---
            "Pisang Ambon" -> R.layout.activity_halaman_deskripsi_pisangambon
            "Pisang Barangan" -> R.layout.activity_halaman_deskripsi_pisangbarangan
            "Pisang Cavendish" -> R.layout.activity_halaman_deskripsi_pisangcavendsih
            "Pisang Kepok" -> R.layout.activity_halaman_deskripsi_pisangkepok
            "Pisang Nangka" -> R.layout.activity_halaman_deskripsi_pisangnangka
            "Pisang Raja" -> R.layout.activity_halaman_deskripsi_pisangraja
            "Pisang Susu" -> R.layout.activity_halaman_deskripsi_pisangsusu
            "Pisang Tanduk" -> R.layout.activity_halaman_deskripsi_pisangtanduk

            // --- PENYAKIT DAUN ---
            "Healthy Leaf" -> R.layout.activity_halaman_deskripsi_healthyleaf
            "Cordana Disease" -> R.layout.activity_halaman_deskripsi_cordana
            "Moko Disease" -> R.layout.activity_halaman_deskripsi_moko
            "Panama Disease" -> R.layout.activity_halaman_deskripsi_panama
            "Pestalotiopsis Disease" -> R.layout.activity_halaman_deskripsi_pestalotiopsis
            "Sigatoka" -> R.layout.activity_halaman_deskripsi_sigatoka

            // --- PENYAKIT BATANG ---
            "Healthy Tree Trunk" -> R.layout.activity_halaman_deskripsi_healthtreetrunk
            "Pseudostem Weevil" -> R.layout.activity_halaman_deskripsi_pseudostemweevil

            // --- PENYAKIT BUAH ---
            "Healthy Fruit" -> R.layout.activity_halaman_deskripsi_healthfruit
            "Rotten Fruit" -> R.layout.activity_halaman_deskripsi_rottenfruit
            "Banana Blood Disease" -> R.layout.activity_halaman_deskripsi_bdd

            // Jika label tidak cocok, kembalikan 0 (tidak ada layout)
            else -> 0
        }
    }

    // --- Bagian launcher tidak berubah ---
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, it)
                updatePreview(bitmap)
            } catch (e: IOException) {
                Log.e("DetectionActivity", "Gagal memuat gambar dari galeri", e)
            }
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let { updatePreview(it) }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(this, "Izin kamera diperlukan.", Toast.LENGTH_SHORT).show()
        }
    }

    // DIUBAH: Sembunyikan tombol detail setiap kali gambar baru di-preview
    private fun updatePreview(bitmap: Bitmap) {
        currentBitmap = bitmap
        binding.imageViewPreview.setImageBitmap(bitmap)
        binding.resultTextView.text = "Gambar siap untuk dideteksi."
        binding.btnLihatDetail.visibility = View.GONE // Sembunyikan tombol
        lastDetectionLayoutId = 0 // Reset ID
        binding.detectBtn.isEnabled = true
    }
}