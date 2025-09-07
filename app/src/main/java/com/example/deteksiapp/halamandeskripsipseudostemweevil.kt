package com.example.deteksiapp

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class HalamanDeskripsiPseudostemWeevil : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menghubungkan file Kotlin ini dengan layout XML-nya
        // Pastikan Anda memiliki file layout bernama "activity_halaman_deskripsi_pseudostem_weevil.xml"
        setContentView(R.layout.activity_halaman_deskripsi_pseudostemweevil)

        // Menemukan tombol kembali (backButton) dari layout
        val backButton: ImageButton = findViewById(R.id.backButton)

        // Memberikan aksi saat tombol kembali diklik
        backButton.setOnClickListener {
            // Fungsi ini akan menutup halaman saat ini dan kembali ke halaman sebelumnya
            onBackPressedDispatcher.onBackPressed()
        }
    }
}