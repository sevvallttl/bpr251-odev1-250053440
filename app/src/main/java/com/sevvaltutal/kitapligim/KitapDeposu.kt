package com.sevvaltutal.kitapligim

object KitapDeposu {

    const val TUR_ROMAN = "Roman"
    const val TUR_BILIM_KURGU = "Bilim Kurgu"
    const val TUR_KISISEL_GELISIM = "Kişisel Gelişim"

    val turler: List<String> = listOf(
        TUR_ROMAN,
        TUR_BILIM_KURGU,
        TUR_KISISEL_GELISIM
    )

    private var sonrakiId = 9

    private val kitaplar: MutableList<Kitap> = mutableListOf(
        Kitap(1, "Kürk Mantolu Madonna", "Sabahattin Ali", TUR_ROMAN, 160, 160, 5),
        Kitap(2, "Dune", "Frank Herbert", TUR_BILIM_KURGU, 712, 712, 4),
        Kitap(3, "Suç ve Ceza", "Fyodor Dostoyevski", TUR_ROMAN, 687, 340, null),
        Kitap(4, "Atomik Alışkanlıklar", "James Clear", TUR_KISISEL_GELISIM, 352, 120, null),
        Kitap(5, "1984", "George Orwell", TUR_BILIM_KURGU, 352, 210, null),
        Kitap(6, "Tutunamayanlar", "Oğuz Atay", TUR_ROMAN, 724, 0, null),
        Kitap(7, "Marslı", "Andy Weir", TUR_BILIM_KURGU, 416, 0, null),
        Kitap(8, "Pürdikkat", "Cal Newport", TUR_KISISEL_GELISIM, 304, 0, null)
    )

    fun tumKitaplar(): List<Kitap> = kitaplar.toList()

    fun idIleBul(id: Int): Kitap? {
        return kitaplar.find { it.id == id }
    }

    fun kitapEkle(ad: String, yazar: String, tur: String, sayfaSayisi: Int): Kitap {
        val yeniKitap = Kitap(
            id = sonrakiId++,
            ad = ad,
            yazar = yazar,
            tur = tur,
            sayfaSayisi = sayfaSayisi,
            okunanSayfa = 0,
            puan = null
        )
        kitaplar.add(yeniKitap)
        return yeniKitap
    }

    fun okunanSayfayiGuncelle(id: Int, yeniSayfa: Int): Boolean {
        val kitap = idIleBul(id) ?: return false
        if (yeniSayfa !in 0..kitap.sayfaSayisi) return false
        kitap.okunanSayfa = yeniSayfa
        if (!kitap.okunduMu()) {
            kitap.puan = null
        }
        return true
    }

    fun puanVer(id: Int, puan: Int?): Boolean {
        val kitap = idIleBul(id) ?: return false
        if (!kitap.okunduMu()) return false
        if (puan != null && puan !in 1..5) return false
        kitap.puan = puan
        return true
    }

    fun kitapSil(id: Int): Boolean {
        val kitap = idIleBul(id) ?: return false
        return kitaplar.remove(kitap)
    }
}