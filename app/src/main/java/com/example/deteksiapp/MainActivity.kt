package com.example.deteksiapp // Sesuaikan package Anda

import android.content.Intent
import android.os.Bundle
import android.os.Handler // <-- TAMBAHAN: Import yang diperlukan
import android.os.Looper  // <-- TAMBAHAN: Import yang diperlukan
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.deteksiapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // --- TAMBAHAN: Variabel untuk mengontrol kondisi splash screen ---
    private var keepShowingSplash = true

    override fun onCreate(savedInstanceState: Bundle?) {
        // --- MODIFIKASI: Panggil installSplashScreen dan atur kondisinya ---
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepShowingSplash }

        // --- TAMBAHAN: Handler untuk mengubah kondisi setelah durasi tertentu ---
        Handler(Looper.getMainLooper()).postDelayed({
            keepShowingSplash = false
        }, 2000) // Atur waktu di sini (misal: 2000 milidetik = 2 detik)

        super.onCreate(savedInstanceState)
        // Kode Anda yang sudah ada (tidak diubah)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Panggil fungsi untuk mengatur semua listener klik
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Listener untuk Tombol Kamera Utama (Deteksi)
        binding.camera.setOnClickListener {
            startActivity(Intent(this, DetectionActivity::class.java))
        }

        // --- Listener untuk setiap Kartu Menu ---
        binding.menuPenyakitDaun.setOnClickListener {
            startActivity(Intent(this, PenyakitDaunActivity::class.java))
        }

        binding.menuPenyakitBuah.setOnClickListener {
            startActivity(Intent(this, PenyakitBuahActivity::class.java))
        }

        binding.menuPenyakitBatang.setOnClickListener {
            startActivity(Intent(this, PenyakitBatangActivity::class.java))
        }

        binding.menuJenisPisang.setOnClickListener {
            startActivity(Intent(this, JenisPisangActivity::class.java))
        }
    }
}