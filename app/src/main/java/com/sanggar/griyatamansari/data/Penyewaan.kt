package com.sanggar.griyatamansari.data

data class Penyewaan(
    val id: Int = 0,
    val namaPenyewa: String,
    val noHp: String,
    val itemDisewa: String,         // Jenis: Kostum, Properti, Dekorasi
    val namaItem: String,
    val jumlah: Int,
    val tanggalAmbil: String,       // format: yyyy-MM-dd
    val tanggalKembali: String,     // jadwal kembali
    val tanggalKembaliAktual: String = "", // aktual dikembalikan
    val jumlahKembali: Int = 0,     // berapa yang dikembalikan
    val tarifHarian: Int = 5000,    // tarif denda per hari (Rp)
    val status: String = "Dipinjam" // Dipinjam / Dikembalikan / Telat / Kurang
)
