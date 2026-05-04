package com.sanggar.griyatamansari.utils

import java.text.SimpleDateFormat
import java.util.*

object DendaHelper {

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    /**
     * Hitung selisih hari antara dua tanggal (bisa negatif jika kembali lebih awal)
     */
    fun hitungSelisihHari(tanggalJadwal: String, tanggalAktual: String): Long {
        return try {
            val jadwal = sdf.parse(tanggalJadwal) ?: return 0
            val aktual = sdf.parse(tanggalAktual) ?: return 0
            val diffMs = aktual.time - jadwal.time
            diffMs / (1000 * 60 * 60 * 24)
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Hitung denda keterlambatan: hari telat × tarif harian
     */
    fun hitungDendaTelat(
        tanggalJadwal: String,
        tanggalAktual: String,
        tarifHarian: Int
    ): Int {
        val selisih = hitungSelisihHari(tanggalJadwal, tanggalAktual)
        return if (selisih > 0) (selisih * tarifHarian).toInt() else 0
    }

    /**
     * Hitung denda barang kurang: (jumlah - jumlahKembali) × tarifHarian × 30 hari sebagai denda tetap
     * atau bisa disesuaikan
     */
    fun hitungDendaKurang(
        jumlahDisewa: Int,
        jumlahKembali: Int,
        tarifHarian: Int
    ): Int {
        val kurang = jumlahDisewa - jumlahKembali
        return if (kurang > 0) kurang * tarifHarian * 30 else 0
    }

    /**
     * Tentukan status berdasarkan pengembalian
     */
    fun tentukanStatus(
        tanggalJadwal: String,
        tanggalAktual: String,
        jumlahDisewa: Int,
        jumlahKembali: Int
    ): String {
        return when {
            tanggalAktual.isEmpty() -> "Dipinjam"
            jumlahKembali < jumlahDisewa -> "Kurang"
            hitungSelisihHari(tanggalJadwal, tanggalAktual) > 0 -> "Telat"
            else -> "Dikembalikan"
        }
    }

    /**
     * Format tanggal untuk tampilan
     */
    fun formatTanggalTampil(tanggal: String): String {
        return try {
            val parsed = sdf.parse(tanggal) ?: return tanggal
            val sdfOut = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
            sdfOut.format(parsed)
        } catch (e: Exception) {
            tanggal
        }
    }

    /**
     * Format rupiah
     */
    fun formatRupiah(amount: Int): String {
        return "Rp ${String.format("%,d", amount).replace(',', '.')}"
    }

    /**
     * Dapatkan tanggal hari ini dalam format yyyy-MM-dd
     */
    fun hariIni(): String {
        return sdf.format(Date())
    }
}
