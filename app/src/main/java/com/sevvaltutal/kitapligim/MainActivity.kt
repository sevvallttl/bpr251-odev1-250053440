package com.sevvaltutal.kitapligim

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.sevvaltutal.kitapligim.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: KitapAdapter
    private val gosterilenKitaplar: MutableList<Kitap> = mutableListOf()
    private var seciliTur: String? = null

    private val detayBaslatici = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { sonuc ->
        if (sonuc.resultCode == RESULT_OK && sonuc.data != null) {
            val degisenId = sonuc.data?.getIntExtra(KitapDetayActivity.EXTRA_KITAP_ID, -1) ?: -1
            val silindiMi = sonuc.data?.getBooleanExtra(KitapDetayActivity.EXTRA_SILINDI_MI, false) ?: false

            val indeks = gosterilenKitaplar.indexOfFirst { it.id == degisenId }
            if (indeks != -1) {
                if (silindiMi) {
                    gosterilenKitaplar.removeAt(indeks)
                    adapter.notifyItemRemoved(indeks)
                } else {
                    val guncelKitap = KitapDeposu.idIleBul(degisenId)
                    if (guncelKitap != null) {
                        gosterilenKitaplar[indeks] = guncelKitap
                        adapter.notifyItemChanged(indeks)
                    }
                }
                ozetiVeBosDurumuGuncelle()
            }
        }
    }

    private val ekleBaslatici = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { sonuc ->
        if (sonuc.resultCode == RESULT_OK && sonuc.data != null) {
            val yeniId = sonuc.data?.getIntExtra(KitapEkleActivity.EXTRA_YENI_KITAP_ID, -1) ?: -1
            val yeniKitap = KitapDeposu.idIleBul(yeniId)
            if (yeniKitap != null) {
                val filtreyeUyuyorMu = seciliTur == null || yeniKitap.tur == seciliTur
                if (filtreyeUyuyorMu) {
                    gosterilenKitaplar.add(yeniKitap)
                    adapter.notifyItemInserted(gosterilenKitaplar.size - 1)
                }
                ozetiVeBosDurumuGuncelle()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        Log.d("ODEV", getString(R.string.kimlik_satiri))

        adapter = KitapAdapter(gosterilenKitaplar) { kitap ->
            val intent = Intent(this, KitapDetayActivity::class.java)
            intent.putExtra(KitapDetayActivity.EXTRA_KITAP_ID, kitap.id)
            detayBaslatici.launch(intent)
        }

        binding.rvKitaplar.layoutManager = LinearLayoutManager(this)
        binding.rvKitaplar.adapter = adapter

        binding.rgTurFiltre.setOnCheckedChangeListener { _, checkedId ->
            seciliTur = when (checkedId) {
                R.id.rbRoman -> KitapDeposu.TUR_ROMAN
                R.id.rbBilimKurgu -> KitapDeposu.TUR_BILIM_KURGU
                R.id.rbKisiselGelisim -> KitapDeposu.TUR_KISISEL_GELISIM
                else -> null
            }
            listeyiFiltrele()
        }

        binding.btnKitapEkle.setOnClickListener {
            val intent = Intent(this, KitapEkleActivity::class.java)
            ekleBaslatici.launch(intent)
        }

        listeyiFiltrele()
    }

    private fun listeyiFiltrele() {
        val tumListe = KitapDeposu.tumKitaplar()
        val filtrelenen = if (seciliTur == null) {
            tumListe
        } else {
            tumListe.filter { it.tur == seciliTur }
        }
        gosterilenKitaplar.clear()
        gosterilenKitaplar.addAll(filtrelenen)
        adapter.notifyDataSetChanged()
        ozetiVeBosDurumuGuncelle()
    }

    private fun ozetiVeBosDurumuGuncelle() {
        var toplamOkunanSayfa = 0
        var okunanKitapSayisi = 0
        for (kitap in gosterilenKitaplar) {
            toplamOkunanSayfa += kitap.okunanSayfa
            if (kitap.okunduMu()) {
                okunanKitapSayisi++
            }
        }

        binding.txtOzet.text = getString(
            R.string.ozet_bilgisi,
            gosterilenKitaplar.size,
            okunanKitapSayisi,
            toplamOkunanSayfa
        )

        if (gosterilenKitaplar.isEmpty()) {
            binding.txtBosListe.visibility = View.VISIBLE
            binding.rvKitaplar.visibility = View.GONE
        } else {
            binding.txtBosListe.visibility = View.GONE
            binding.rvKitaplar.visibility = View.VISIBLE
        }
    }
}