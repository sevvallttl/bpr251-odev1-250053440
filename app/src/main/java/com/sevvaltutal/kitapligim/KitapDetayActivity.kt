package com.sevvaltutal.kitapligim

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.sevvaltutal.kitapligim.databinding.ActivityKitapDetayBinding

class KitapDetayActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_KITAP_ID = "extra_kitap_id"
        const val EXTRA_SILINDI_MI = "extra_silindi_mi"
        private const val TAG = "YasamDongusu"
    }

    private lateinit var binding: ActivityKitapDetayBinding
    private var kitapId: Int = -1
    private lateinit var puanButonlari: List<RadioButton>
    private var programatikGuncelleme = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "KitapDetayActivity: onCreate")
        enableEdgeToEdge()
        binding = ActivityKitapDetayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        kitapId = intent.getIntExtra(EXTRA_KITAP_ID, -1)
        val kitap = KitapDeposu.idIleBul(kitapId)
        if (kitap == null) {
            Toast.makeText(this, getString(R.string.kitap_bulunamadi), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        puanButonlari = listOf(
            binding.rbPuan1,
            binding.rbPuan2,
            binding.rbPuan3,
            binding.rbPuan4,
            binding.rbPuan5
        )

        ekraniDoldur(kitap)

        binding.btnSayfaGuncelle.setOnClickListener {
            sayfaGuncelle()
        }

        binding.rgPuan.setOnCheckedChangeListener { _, checkedId ->
            if (programatikGuncelleme) return@setOnCheckedChangeListener
            val secilenPuan = when (checkedId) {
                R.id.rbPuan1 -> 1
                R.id.rbPuan2 -> 2
                R.id.rbPuan3 -> 3
                R.id.rbPuan4 -> 4
                R.id.rbPuan5 -> 5
                else -> null
            }
            if (secilenPuan != null && KitapDeposu.puanVer(kitapId, secilenPuan)) {
                degisiklikSonucuHazirla(silindiMi = false)
            }
        }

        binding.btnPaylas.setOnClickListener {
            val guncelKitap = KitapDeposu.idIleBul(kitapId) ?: return@setOnClickListener
            val paylasMetni = getString(R.string.paylas_metni, guncelKitap.ad, guncelKitap.yazar)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, paylasMetni)
            }
            try {
                startActivity(Intent.createChooser(intent, getString(R.string.paylas_baslik)))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, getString(R.string.uygulama_bulunamadi), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnInternetteAra.setOnClickListener {
            val guncelKitap = KitapDeposu.idIleBul(kitapId) ?: return@setOnClickListener
            val sorgu = Uri.encode(guncelKitap.ad)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$sorgu"))
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, getString(R.string.uygulama_bulunamadi), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnKitabiSil.setOnClickListener {
            if (KitapDeposu.kitapSil(kitapId)) {
                degisiklikSonucuHazirla(silindiMi = true)
                finish()
            }
        }
    }

    private fun ekraniDoldur(kitap: Kitap) {
        binding.txtDetayAd.text = kitap.ad
        binding.txtDetayYazar.text = getString(R.string.etiket_yazar, kitap.yazar)
        binding.txtDetayTur.text = getString(R.string.etiket_tur, kitap.tur)
        binding.txtDetaySayfa.text = getString(R.string.etiket_sayfa, kitap.sayfaSayisi)
        binding.etOkunanSayfa.setText(kitap.okunanSayfa.toString())

        val yuzde = (kitap.okunanSayfa * 100) / kitap.sayfaSayisi
        val mesaj = when (yuzde) {
            0 -> getString(R.string.mesaj_sifir)
            in 1..49 -> getString(R.string.mesaj_baslangic)
            in 50..99 -> getString(R.string.mesaj_yariyi_gecti)
            else -> getString(R.string.mesaj_bitti)
        }
        binding.txtDetayDurumMesaji.text = mesaj

        val bittiMi = kitap.okunduMu()
        for (buton in puanButonlari) {
            buton.isEnabled = bittiMi
        }

        programatikGuncelleme = true
        val mevcutPuan = kitap.puan
        if (bittiMi && mevcutPuan != null && mevcutPuan in 1..5) {
            puanButonlari[mevcutPuan - 1].isChecked = true
        } else {
            binding.rgPuan.clearCheck()
        }
        programatikGuncelleme = false
    }

    private fun sayfaGuncelle() {
        val kitap = KitapDeposu.idIleBul(kitapId) ?: return
        val giris = binding.etOkunanSayfa.text.toString().trim().toIntOrNull()
        if (giris == null || giris !in 0..kitap.sayfaSayisi) {
            binding.etOkunanSayfa.error = getString(R.string.hata_sayfa_aralik, kitap.sayfaSayisi)
            return
        }
        binding.etOkunanSayfa.error = null
        KitapDeposu.okunanSayfayiGuncelle(kitapId, giris)
        val guncelKitap = KitapDeposu.idIleBul(kitapId) ?: return
        ekraniDoldur(guncelKitap)
        degisiklikSonucuHazirla(silindiMi = false)
    }

    private fun degisiklikSonucuHazirla(silindiMi: Boolean) {
        val cevap = Intent().apply {
            putExtra(EXTRA_KITAP_ID, kitapId)
            putExtra(EXTRA_SILINDI_MI, silindiMi)
        }
        setResult(RESULT_OK, cevap)
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "KitapDetayActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "KitapDetayActivity: onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "KitapDetayActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "KitapDetayActivity: onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "KitapDetayActivity: onDestroy")
    }
}