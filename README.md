# Kitaplığım — BPR 251 Ödev 1

Alanya Üniversitesi Bilgisayar Programcılığı BPR 251 Mobil Uygulama Geliştirme dersi için XML ve ViewBinding kullanılarak geliştirilmiş 3 ekranlı Android uygulaması.

- **Öğrenci:** Şevval Tutal
- **Öğrenci No:** 250053440
- **GitHub:** https://github.com/sevvallttl/bpr251-odev1-250053440

## Özellikler
- **Ana Ekran (`MainActivity`):** RecyclerView ile kitap listeleme, türe göre filtreleme (`Tümü`, `Roman`, `Bilim Kurgu`, `Kişisel Gelişim`), okunan kitap/sayfa özeti ve boş liste kontrolü.
- **Detay Ekranı (`KitapDetayActivity`):** Kitap bilgilerini görüntüleme, okunan sayfa güncelleme, durum mesajı, biten kitaplara puan verme, paylaşma (`ACTION_SEND`), internette arama (`ACTION_VIEW`) ve silme.
- **Ekleme Ekranı (`KitapEkleActivity`):** Giriş doğrulamalı yeni kitap ekleme.
- **Dil Desteği:** Türkçe (`values/strings.xml`) ve İngilizce (`values-en/strings.xml`).

## Teknolojiler
- Kotlin, XML Layouts, ViewBinding
- 3 Activity yapısı ve Intent ile veri aktarımı
- `Kitap` data class ve `KitapDeposu` singleton nesnesi