package com.example.deteksiapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.deteksiapp.databinding.ActivityHalamanLayoutJenisPisangBinding

class JenisPisangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHalamanLayoutJenisPisangBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHalamanLayoutJenisPisangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBackButton()
        setupCardListeners()
        setupBottomCameraButton()
    }
    private fun setupBackButton() {
        binding.backButton.setOnClickListener {
            // Perintah ini akan kembali ke activity sebelumnya (MainActivity)
            onBackPressedDispatcher.onBackPressed()
        }
    }

    // DITAMBAHKAN: Fungsi baru untuk tombol kamera di bagian bawah
    private fun setupBottomCameraButton() {
        binding.camera.setOnClickListener {
            // Membuat Intent untuk kembali ke MainActivity
            val intent = Intent(this, DetectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }
    }

    private fun setupCardListeners() {
        // Asumsi ID dari layout jenis pisang
        binding.cardPisangAmbon.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangambon)
        }
        binding.cardPisangBarangan.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangbarangan)
        }
        binding.cardPisangCavendish.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangcavendsih)
        }
        binding.cardPisangKepok.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangkepok)
        }
        binding.cardPisangNangka.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangnangka)
        }
        binding.cardPisangRaja.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangraja)
        }
        binding.cardPisangSusu.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangsusu)
        }
        binding.cardPisangTanduk.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pisangtanduk)
        }
    }

    // Fungsi bantuan agar kode lebih bersih
    private fun openDetail(layoutId: Int) {
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra("LAYOUT_ID", layoutId)
        }
        startActivity(intent)
    }
}