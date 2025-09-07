package com.example.deteksiapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.deteksiapp.databinding.ActivityHalamanLayoutPenyakitBatangBinding

class PenyakitBatangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHalamanLayoutPenyakitBatangBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHalamanLayoutPenyakitBatangBinding.inflate(layoutInflater)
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
    private fun setupBottomCameraButton() {
        binding.camera.setOnClickListener {
            // Membuat Intent untuk kembali ke MainActivity
            val intent = Intent(this, DetectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }
    }

    private fun setupCardListeners() {
        // Asumsi ID dari layout penyakit batang
        binding.cardHealthyTrunk.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_healthtreetrunk)
        }
        binding.cardPseudostemWeevil.setOnClickListener {
            openDetail(R.layout.activity_halaman_deskripsi_pseudostemweevil)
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