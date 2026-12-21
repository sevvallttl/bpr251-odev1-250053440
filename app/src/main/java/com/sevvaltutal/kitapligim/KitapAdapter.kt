package com.sevvaltutal.kitapligim

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.sevvaltutal.kitapligim.databinding.ItemKitapBinding

class KitapAdapter(
    private val kitapListesi: MutableList<Kitap>,
    private val tiklandiginda: (Kitap) -> Unit
) : RecyclerView.Adapter<KitapAdapter.KitapViewHolder>() {

    class KitapViewHolder(val binding: ItemKitapBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KitapViewHolder {
        val binding = ItemKitapBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return KitapViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KitapViewHolder, position: Int) {
        val kitap = kitapListesi[position]
        val context = holder.itemView.context

        holder.binding.txtKitapAdi.text = kitap.ad
        holder.binding.txtYazarVeTur.text = "${kitap.yazar} · ${kitap.tur}"

        if (kitap.okunduMu()) {
            val okunduMetni = context.getString(R.string.durum_okundu)
            val puan = kitap.puan
            val durumYazi = if (puan != null) {
                val yildizlar = context.getString(R.string.yildiz).repeat(puan)
                "$okunduMetni $yildizlar"
            } else {
                okunduMetni
            }
            holder.binding.txtOkumaDurumu.text = durumYazi
            holder.binding.txtOkumaDurumu.setTextColor(
                ContextCompat.getColor(context, R.color.durum_bitti)
            )
            holder.binding.kokSatir.setBackgroundColor(
                ContextCompat.getColor(context, R.color.satir_bitti_arkaplan)
            )
        } else if (kitap.okunanSayfa == 0) {
            holder.binding.txtOkumaDurumu.text = context.getString(R.string.durum_baslanmadi)
            holder.binding.txtOkumaDurumu.setTextColor(
                ContextCompat.getColor(context, R.color.durum_baslanmadi)
            )
            holder.binding.kokSatir.setBackgroundColor(
                ContextCompat.getColor(context, R.color.satir_normal)
            )
        } else {
            val yuzde = (kitap.okunanSayfa * 100) / kitap.sayfaSayisi
            holder.binding.txtOkumaDurumu.text = context.getString(
                R.string.sayfa_durumu,
                kitap.okunanSayfa,
                kitap.sayfaSayisi,
                yuzde
            )
            holder.binding.txtOkumaDurumu.setTextColor(
                ContextCompat.getColor(context, R.color.durum_yarim)
            )
            holder.binding.kokSatir.setBackgroundColor(
                ContextCompat.getColor(context, R.color.satir_normal)
            )
        }

        holder.binding.root.setOnClickListener {
            tiklandiginda(kitap)
        }
    }

    override fun getItemCount(): Int = kitapListesi.size
}