package com.sanggar.griyatamansari.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "inventaris_sanggar.db"
        const val DATABASE_VERSION = 1

        // Tabel penyewaan
        const val TABLE_PENYEWAAN = "penyewaan"
        const val COL_ID = "id"
        const val COL_NAMA_PENYEWA = "nama_penyewa"
        const val COL_NO_HP = "no_hp"
        const val COL_ITEM_DISEWA = "item_disewa"
        const val COL_NAMA_ITEM = "nama_item"
        const val COL_JUMLAH = "jumlah"
        const val COL_TGL_AMBIL = "tanggal_ambil"
        const val COL_TGL_KEMBALI = "tanggal_kembali"
        const val COL_TGL_KEMBALI_AKTUAL = "tanggal_kembali_aktual"
        const val COL_JUMLAH_KEMBALI = "jumlah_kembali"
        const val COL_TARIF_HARIAN = "tarif_harian"
        const val COL_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_PENYEWAAN (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAMA_PENYEWA TEXT NOT NULL,
                $COL_NO_HP TEXT NOT NULL,
                $COL_ITEM_DISEWA TEXT NOT NULL,
                $COL_NAMA_ITEM TEXT NOT NULL,
                $COL_JUMLAH INTEGER NOT NULL,
                $COL_TGL_AMBIL TEXT NOT NULL,
                $COL_TGL_KEMBALI TEXT NOT NULL,
                $COL_TGL_KEMBALI_AKTUAL TEXT DEFAULT '',
                $COL_JUMLAH_KEMBALI INTEGER DEFAULT 0,
                $COL_TARIF_HARIAN INTEGER DEFAULT 5000,
                $COL_STATUS TEXT DEFAULT 'Dipinjam'
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PENYEWAAN")
        onCreate(db)
    }

    // CREATE - Tambah data penyewaan baru
    fun insertPenyewaan(p: Penyewaan): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAMA_PENYEWA, p.namaPenyewa)
            put(COL_NO_HP, p.noHp)
            put(COL_ITEM_DISEWA, p.itemDisewa)
            put(COL_NAMA_ITEM, p.namaItem)
            put(COL_JUMLAH, p.jumlah)
            put(COL_TGL_AMBIL, p.tanggalAmbil)
            put(COL_TGL_KEMBALI, p.tanggalKembali)
            put(COL_TGL_KEMBALI_AKTUAL, p.tanggalKembaliAktual)
            put(COL_JUMLAH_KEMBALI, p.jumlahKembali)
            put(COL_TARIF_HARIAN, p.tarifHarian)
            put(COL_STATUS, p.status)
        }
        val result = db.insert(TABLE_PENYEWAAN, null, values)
        db.close()
        return result
    }

    // READ - Ambil semua data penyewaan
    fun getAllPenyewaan(): List<Penyewaan> {
        val list = mutableListOf<Penyewaan>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_PENYEWAAN ORDER BY $COL_ID DESC", null
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Penyewaan(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        namaPenyewa = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_PENYEWA)),
                        noHp = cursor.getString(cursor.getColumnIndexOrThrow(COL_NO_HP)),
                        itemDisewa = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_DISEWA)),
                        namaItem = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_ITEM)),
                        jumlah = cursor.getInt(cursor.getColumnIndexOrThrow(COL_JUMLAH)),
                        tanggalAmbil = cursor.getString(cursor.getColumnIndexOrThrow(COL_TGL_AMBIL)),
                        tanggalKembali = cursor.getString(cursor.getColumnIndexOrThrow(COL_TGL_KEMBALI)),
                        tanggalKembaliAktual = cursor.getString(cursor.getColumnIndexOrThrow(COL_TGL_KEMBALI_AKTUAL)),
                        jumlahKembali = cursor.getInt(cursor.getColumnIndexOrThrow(COL_JUMLAH_KEMBALI)),
                        tarifHarian = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TARIF_HARIAN)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    // READ - Cari berdasarkan nama penyewa
    fun searchPenyewaan(keyword: String): List<Penyewaan> {
        val list = mutableListOf<Penyewaan>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_PENYEWAAN WHERE $COL_NAMA_PENYEWA LIKE ? OR $COL_NAMA_ITEM LIKE ? ORDER BY $COL_ID DESC",
            arrayOf("%$keyword%", "%$keyword%")
        )
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    Penyewaan(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        namaPenyewa = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_PENYEWA)),
                        noHp = cursor.getString(cursor.getColumnIndexOrThrow(COL_NO_HP)),
                        itemDisewa = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_DISEWA)),
                        namaItem = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_ITEM)),
                        jumlah = cursor.getInt(cursor.getColumnIndexOrThrow(COL_JUMLAH)),
                        tanggalAmbil = cursor.getString(cursor.getColumnIndexOrThrow(COL_TGL_AMBIL)),
                        tanggalKembali = cursor.getString(cursor.getColumnIndexOrThrow(COL_TGL_KEMBALI)),
                        tanggalKembaliAktual = cursor.getString(cursor.getColumnIndexOrThrow(COL_TGL_KEMBALI_AKTUAL)),
                        jumlahKembali = cursor.getInt(cursor.getColumnIndexOrThrow(COL_JUMLAH_KEMBALI)),
                        tarifHarian = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TARIF_HARIAN)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    // UPDATE - Update status pengembalian
    fun updatePengembalian(
        id: Int,
        tanggalAktual: String,
        jumlahKembali: Int,
        status: String
    ): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TGL_KEMBALI_AKTUAL, tanggalAktual)
            put(COL_JUMLAH_KEMBALI, jumlahKembali)
            put(COL_STATUS, status)
        }
        val result = db.update(TABLE_PENYEWAAN, values, "$COL_ID=?", arrayOf(id.toString()))
        db.close()
        return result
    }

    // DELETE - Hapus data penyewaan
    fun deletePenyewaan(id: Int): Int {
        val db = writableDatabase
        val result = db.delete(TABLE_PENYEWAAN, "$COL_ID=?", arrayOf(id.toString()))
        db.close()
        return result
    }
}
