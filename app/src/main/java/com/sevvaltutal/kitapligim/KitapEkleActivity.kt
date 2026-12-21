package com.sevvaltutal.kitapligim

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.sevvaltutal.kitapligim.databinding.ActivityKitapEkleBinding

class KitapEkleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_YENI_KITAP_ID = "extra_yeni_kitap_id"
    }

    private lateinit var binding: ActivityKitapEkleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKitapEkleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnKaydet.setOnClickListener {
            kaydet()
        }
    }

    private fun kaydet() {
        val ad = binding.etKitapAdi.text.toString().trim()
        val yazar = binding.etYazarAdi.text.toString().trim()
        val sayfaSayisi = binding.etSayfaSayisi.text.toString().trim().toIntOrNull()

        var hataliMi = false

        if (ad.isEmpty()) {
            binding.etKitapAdi.error = getString(R.string.hata_bos_alan)
            hataliMi = true
        } else {
            binding.etKitapAdi.error = null
        }

        if (yazar.isEmpty()) {
            binding.etYazarAdi.error = getString(R.string.hata_bos_alan)
            hataliMi = true
        } else {
            binding.etYazarAdi.error = null
        }

        if (sayfaSayisi == null || sayfaSayisi !in 1..5000) {
            binding.etSayfaSayisi.error = getString(R.string.hata_sayfa_ekle)
            hataliMi = true
        } else {
            binding.etSayfaSayisi.error = null
        }

        if (hataliMi || sayfaSayisi == null) return

        val seciliTur = when (binding.rgTurSecimi.checkedRadioButtonId) {
            R.id.rbEkleBilimKurgu -> KitapDeposu.TUR_BILIM_KURGU
            R.id.rbEkleKisiselGelisim -> KitapDeposu.TUR_KISISEL_GELISIM
            else -> KitapDeposu.TUR_ROMAN
        }

        val yeniKitap = KitapDeposu.kitapEkle(
            ad = ad,
            yazar = yazar,
            tur = seciliTur,
            sayfaSayisi = sayfaSayisi
        )

        val cevap = Intent().apply {
            putExtra(EXTRA_YENI_KITAP_ID, yeniKitap.id)
        }
        setResult(RESULT_OK, cevap)
        finish()
    }
}