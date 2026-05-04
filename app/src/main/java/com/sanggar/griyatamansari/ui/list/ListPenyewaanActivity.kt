package com.sanggar.griyatamansari.ui.list

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.sanggar.griyatamansari.R
import com.sanggar.griyatamansari.data.DatabaseHelper
import com.sanggar.griyatamansari.data.Penyewaan
import com.sanggar.griyatamansari.databinding.ActivityListPenyewaanBinding
import com.sanggar.griyatamansari.ui.input.InputPenyewaanActivity
import com.sanggar.griyatamansari.utils.DendaHelper

class ListPenyewaanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListPenyewaanBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: PenyewaanAdapter
    private var allData: List<Penyewaan> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListPenyewaanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Inventaris Sanggar"

        dbHelper = DatabaseHelper(this)

        setupRecyclerView()
        loadData()

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(this, InputPenyewaanActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = PenyewaanAdapter(
            onKembalikanClick = { penyewaan -> showDialogKembalikan(penyewaan) },
            onHapusClick = { penyewaan -> showDialogHapus(penyewaan) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun loadData() {
        allData = dbHelper.getAllPenyewaan()
        adapter.submitList(allData)
        updateSummary()
    }

    private fun updateSummary() {
        val totalDipinjam = allData.count { it.status == "Dipinjam" }
        val totalTelat = allData.count { it.status == "Telat" }
        val totalKurang = allData.count { it.status == "Kurang" }
        binding.tvSummary.text =
            "Dipinjam: $totalDipinjam  |  Telat: $totalTelat  |  Kurang: $totalKurang"
    }

    private fun showDialogKembalikan(p: Penyewaan) {
        val tanggalAktual = DendaHelper.hariIni()
        val dendaTelat = DendaHelper.hitungDendaTelat(p.tanggalKembali, tanggalAktual, p.tarifHarian)
        val statusBaru = DendaHelper.tentukanStatus(p.tanggalKembali, tanggalAktual, p.jumlah, p.jumlah)

        val pesan = buildString {
            append("Nama: ${p.namaPenyewa}\n")
            append("Item: ${p.namaItem} (${p.jumlah} pcs)\n")
            append("Tanggal kembali hari ini: ${DendaHelper.formatTanggalTampil(tanggalAktual)}\n")
            if (dendaTelat > 0) {
                val hariTelat = DendaHelper.hitungSelisihHari(p.tanggalKembali, tanggalAktual)
                append("⚠️ Telat $hariTelat hari\n")
                append("Denda: ${DendaHelper.formatRupiah(dendaTelat)}")
            } else {
                append("✅ Tepat waktu")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pengembalian")
            .setMessage(pesan)
            .setPositiveButton("Konfirmasi Kembali") { _, _ ->
                dbHelper.updatePengembalian(p.id, tanggalAktual, p.jumlah, statusBaru)
                loadData()
                Toast.makeText(this, "Pengembalian dicatat!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDialogHapus(p: Penyewaan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Hapus data penyewaan ${p.namaPenyewa}?")
            .setPositiveButton("Hapus") { _, _ ->
                dbHelper.deletePenyewaan(p.id)
                loadData()
                Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_list, menu)
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                val keyword = newText ?: ""
                val filtered = if (keyword.isEmpty()) allData
                else dbHelper.searchPenyewaan(keyword)
                adapter.submitList(filtered)
                return true
            }
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter_all -> { adapter.submitList(allData); true }
            R.id.action_filter_dipinjam -> {
                adapter.submitList(allData.filter { it.status == "Dipinjam" }); true
            }
            R.id.action_filter_telat -> {
                adapter.submitList(allData.filter { it.status == "Telat" || it.status == "Kurang" }); true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
