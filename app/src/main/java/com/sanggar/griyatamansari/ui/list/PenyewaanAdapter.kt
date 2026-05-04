package com.sanggar.griyatamansari.ui.list

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sanggar.griyatamansari.R
import com.sanggar.griyatamansari.data.Penyewaan
import com.sanggar.griyatamansari.databinding.ItemPenyewaanBinding
import com.sanggar.griyatamansari.utils.DendaHelper

class PenyewaanAdapter(
    private val onKembalikanClick: (Penyewaan) -> Unit,
    private val onHapusClick: (Penyewaan) -> Unit
) : ListAdapter<Penyewaan, PenyewaanAdapter.PenyewaanViewHolder>(DiffCallback()) {

    inner class PenyewaanViewHolder(private val binding: ItemPenyewaanBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(p: Penyewaan) {
            binding.apply {
                tvNamaPenyewa.text = p.namaPenyewa
                tvNoHp.text = "📱 ${p.noHp}"
                tvNamaItem.text = "${p.namaItem} · ${p.itemDisewa}"
                tvJumlah.text = "Jml: ${p.jumlah} pcs"
                tvTglAmbil.text = "Ambil: ${DendaHelper.formatTanggalTampil(p.tanggalAmbil)}"
                tvTglKembali.text = "Kembali: ${DendaHelper.formatTanggalTampil(p.tanggalKembali)}"

                // Hitung & tampilkan denda
                val hariIni = DendaHelper.hariIni()
                val tglAktual = if (p.tanggalKembaliAktual.isNotEmpty()) p.tanggalKembaliAktual else hariIni
                val dendaTelat = DendaHelper.hitungDendaTelat(p.tanggalKembali, tglAktual, p.tarifHarian)
                val dendaKurang = DendaHelper.hitungDendaKurang(p.jumlah, p.jumlahKembali, p.tarifHarian)
                val totalDenda = dendaTelat + dendaKurang

                if (totalDenda > 0) {
                    tvDenda.text = "⚠️ Denda: ${DendaHelper.formatRupiah(totalDenda)}"
                    tvDenda.setTextColor(Color.parseColor("#C0392B"))
                } else {
                    tvDenda.text = "✅ Tidak ada denda"
                    tvDenda.setTextColor(Color.parseColor("#27AE60"))
                }

                // Badge status
                tvStatus.text = p.status
                val (bgColor, textColor) = when (p.status) {
                    "Dipinjam" -> Pair("#1565C0", "#FFFFFF")
                    "Dikembalikan" -> Pair("#2E7D32", "#FFFFFF")
                    "Telat" -> Pair("#E65100", "#FFFFFF")
                    "Kurang" -> Pair("#6A1B9A", "#FFFFFF")
                    else -> Pair("#757575", "#FFFFFF")
                }
                tvStatus.setBackgroundColor(Color.parseColor(bgColor))
                tvStatus.setTextColor(Color.parseColor(textColor))

                // Tombol kembalikan hanya jika masih dipinjam
                if (p.status == "Dipinjam" || p.status == "Telat") {
                    btnKembalikan.isEnabled = true
                    btnKembalikan.alpha = 1f
                } else {
                    btnKembalikan.isEnabled = false
                    btnKembalikan.alpha = 0.4f
                }

                btnKembalikan.setOnClickListener { onKembalikanClick(p) }
                btnHapus.setOnClickListener { onHapusClick(p) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PenyewaanViewHolder {
        val binding = ItemPenyewaanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PenyewaanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PenyewaanViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Penyewaan>() {
        override fun areItemsTheSame(oldItem: Penyewaan, newItem: Penyewaan) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Penyewaan, newItem: Penyewaan) =
            oldItem == newItem
    }
}
