// File: DetailActivity.kt
package com.example.deteksiapp // Sesuaikan package Anda

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Ambil ID layout yang dikirim dari activity sebelumnya
        val layoutId = intent.getIntExtra("LAYOUT_ID", 0)

        // 2. Pastikan ID-nya valid, lalu tampilkan layout tersebut
        if (layoutId != 0) {
            setContentView(layoutId)
        } else {
            // Jika terjadi error (ID tidak terkirim), tampilkan pesan dan tutup halaman
            Toast.makeText(this, "Error: Halaman tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return // Hentikan eksekusi lebih lanjut
        }

        // 3. Temukan backButton dan atur listener-nya
        val backButton: View? = findViewById(R.id.backButton)
        backButton?.setOnClickListener {
            onBackPressedDispatcher.onBackPressed() // Aksi untuk kembali
        }

    }
}