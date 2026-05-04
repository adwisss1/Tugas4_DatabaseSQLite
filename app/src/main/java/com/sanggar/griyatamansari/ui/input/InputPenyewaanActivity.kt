package com.sanggar.griyatamansari.ui.input

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.sanggar.griyatamansari.R
import com.sanggar.griyatamansari.data.DatabaseHelper
import com.sanggar.griyatamansari.data.Penyewaan
import com.sanggar.griyatamansari.databinding.ActivityInputPenyewaanBinding
import com.sanggar.griyatamansari.utils.DendaHelper
import java.util.*

class InputPenyewaanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputPenyewaanBinding
    private lateinit var dbHelper: DatabaseHelper

    private var selectedTanggalAmbil = ""
    private var selectedTanggalKembali = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInputPenyewaanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Tambah Penyewaan"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        dbHelper = DatabaseHelper(this)

        setupSpinner()
        setupDatePickers()

        binding.btnSimpan.setOnClickListener { simpanData() }
        binding.btnBatal.setOnClickListener { finish() }
    }

    private fun setupSpinner() {
        val jenisItem = arrayOf(
            "Kostum / Pakaian Tari",
            "Properti Tari (selendang, kipas, dll)",
            "Dekorasi / Hiasan"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, jenisItem)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerJenisItem.adapter = adapter
    }

    private fun setupDatePickers() {
        val calendar = Calendar.getInstance()

        binding.etTanggalAmbil.setOnClickListener {
            DatePickerDialog(this, { _, year, month, day ->
                selectedTanggalAmbil = String.format("%04d-%02d-%02d", year, month + 1, day)
                binding.etTanggalAmbil.setText(DendaHelper.formatTanggalTampil(selectedTanggalAmbil))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                .show()
        }

        binding.etTanggalKembali.setOnClickListener {
            DatePickerDialog(this, { _, year, month, day ->
                selectedTanggalKembali = String.format("%04d-%02d-%02d", year, month + 1, day)
                binding.etTanggalKembali.setText(DendaHelper.formatTanggalTampil(selectedTanggalKembali))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                .show()
        }
    }

    private fun simpanData() {
        val nama = binding.etNamaPenyewa.text.toString().trim()
        val noHp = binding.etNoHp.text.toString().trim()
        val namaItem = binding.etNamaItem.text.toString().trim()
        val jumlahStr = binding.etJumlah.text.toString().trim()
        val tarifStr = binding.etTarifHarian.text.toString().trim()
        val jenisItem = binding.spinnerJenisItem.selectedItem.toString()

        // Validasi input tidak boleh kosong
        when {
            nama.isEmpty() -> { binding.etNamaPenyewa.error = "Nama tidak boleh kosong"; return }
            noHp.isEmpty() -> { binding.etNoHp.error = "No HP tidak boleh kosong"; return }
            namaItem.isEmpty() -> { binding.etNamaItem.error = "Nama item tidak boleh kosong"; return }
            jumlahStr.isEmpty() -> { binding.etJumlah.error = "Jumlah tidak boleh kosong"; return }
            selectedTanggalAmbil.isEmpty() -> {
                Toast.makeText(this, "Pilih tanggal pengambilan", Toast.LENGTH_SHORT).show(); return
            }
            selectedTanggalKembali.isEmpty() -> {
                Toast.makeText(this, "Pilih tanggal pengembalian", Toast.LENGTH_SHORT).show(); return
            }
        }

        val jumlah = jumlahStr.toIntOrNull() ?: 1
        val tarif = tarifStr.toIntOrNull() ?: 5000

        val penyewaan = Penyewaan(
            namaPenyewa = nama,
            noHp = noHp,
            itemDisewa = jenisItem,
            namaItem = namaItem,
            jumlah = jumlah,
            tanggalAmbil = selectedTanggalAmbil,
            tanggalKembali = selectedTanggalKembali,
            tarifHarian = tarif,
            status = "Dipinjam"
        )

        val result = dbHelper.insertPenyewaan(penyewaan)
        if (result != -1L) {
            Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
