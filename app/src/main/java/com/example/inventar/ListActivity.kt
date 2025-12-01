package com.example.inventar.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.inventar.R
import com.example.inventar.PortraitCaptureActivity
import com.example.inventar.data.*
import com.google.zxing.integration.android.IntentIntegrator
import androidx.appcompat.app.AlertDialog
import kotlinx.coroutines.launch

class ListActivity : AppCompatActivity(), ItemAdapter.OnItemActionListener {

    private lateinit var recycler: androidx.recyclerview.widget.RecyclerView
    private lateinit var adapter: ItemAdapter
    private lateinit var db: AppDatabase
    private lateinit var txtSearch: EditText
    private lateinit var btnClear: ImageButton
    private lateinit var btnScan: ImageButton
    private lateinit var spnStatus: Spinner

    private var allItems: List<Item> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)

        recycler = findViewById(R.id.recyclerViewItems)
        txtSearch = findViewById(R.id.txtSearch)
        btnClear = findViewById(R.id.btnClearSearch)
        btnScan = findViewById(R.id.btnScanSearch)
        spnStatus = findViewById(R.id.spnFilterStatus)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbarList)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        db = DatabaseProvider.getDatabase(this)

        recycler.layoutManager = LinearLayoutManager(this)
        adapter = ItemAdapter(emptyList(), this)
        recycler.adapter = adapter

        val statusList = listOf("Svi", "U upotrebi", "Neispravno", "Otpis")
        spnStatus.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, statusList
        )

        spnStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>, v: android.view.View?, s: Int, id: Long) {
                applyFilters()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilters()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnClear.setOnClickListener {
            txtSearch.setText("")
            applyFilters()
        }

        btnScan.setOnClickListener {
            val integrator = IntentIntegrator(this)
            integrator.captureActivity = PortraitCaptureActivity::class.java
            integrator.setPrompt("Skeniraj barkod")
            integrator.setOrientationLocked(false)
            integrator.initiateScan()
        }

        loadItems()
    }

    private fun loadItems() {
        lifecycleScope.launch {
            allItems = db.itemDao().getAll()
            adapter.updateList(allItems)
        }
    }

    private fun applyFilters() {
        val t = txtSearch.text.toString().trim().lowercase()
        val s = spnStatus.selectedItem.toString()

        val filtered = allItems.filter { item ->

            val matchesText =
                item.barcode.lowercase().contains(t) ||
                        (item.location?.lowercase()?.contains(t) ?: false)

            val matchesStatus =
                s == "Svi" || item.status == s

            matchesText && matchesStatus
        }

        adapter.updateList(filtered)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null && result.contents != null) {
            txtSearch.setText(result.contents)
            applyFilters()
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onEdit(item: Item) {
        val i = Intent(this, MainActivity::class.java)

        i.putExtra("id", item.id)
        i.putExtra("barcode", item.barcode)
        i.putExtra("quantity", item.quantity)
        i.putExtra("location", item.location)
        i.putExtra("status", item.status)
        i.putExtra("image_location", item.image_location)
        i.putExtra("radnikR", item.radnikR)

        startActivity(i)
    }

    override fun onDelete(item: Item) {
        AlertDialog.Builder(this)
            .setTitle("Brisanje")
            .setMessage("Obrisati '${item.barcode}'?")
            .setPositiveButton("Da") { _, _ ->
                lifecycleScope.launch {
                    db.itemDao().softDelete(item.id)
                    loadItems()
                }
            }
            .setNegativeButton("Ne", null)
            .show()
    }

    // 🔥 DODATO — onLongPress (otvara meni sa 3 opcije)
    override fun onLongPress(item: Item) {
        val i = Intent(this, ItemOptionsActivity::class.java)
        i.putExtra("item_id", item.id)
        startActivity(i)
    }
}
