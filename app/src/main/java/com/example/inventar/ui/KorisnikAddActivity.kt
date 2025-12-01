package com.example.inventar.ui

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.inventar.R
import com.example.inventar.data.AppDatabase
import com.example.inventar.data.Korisnik
import kotlinx.coroutines.launch

class KorisnikAddActivity : AppCompatActivity() {

    private lateinit var txtRadnikR: EditText
    private lateinit var txtLozinka: EditText
    private lateinit var spnPrivilegija: Spinner
    private lateinit var btnSave: Button
    private lateinit var listView: ListView

    private lateinit var db: AppDatabase
    private var editId: Int? = null
    private var korisnici: List<Korisnik> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_korisnik_add)

        db = AppDatabase.getDatabase(this)

        txtRadnikR = findViewById(R.id.txtRadnikR)
        txtLozinka = findViewById(R.id.txtLozinka)
        spnPrivilegija = findViewById(R.id.spnPrivilegija)
        btnSave = findViewById(R.id.btnSaveUser)
        listView = findViewById(R.id.listKorisnici)

        // Spinner privilegija
        val privilegije = listOf("Admin (1)", "Korisnik (2)")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, privilegije)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnPrivilegija.adapter = adapter

        btnSave.setOnClickListener { saveUser() }

        listView.setOnItemClickListener { _, _, pos, _ ->
            loadForEdit(pos)
        }

        listView.setOnItemLongClickListener { _, _, pos, _ ->
            confirmDelete(pos)
            true
        }

        loadUsers()
    }

    // ---------------------------------------------------------
    // ✔ Učitavanje korisnika u listu
    // ---------------------------------------------------------
    private fun loadUsers() {
        lifecycleScope.launch {
            korisnici = db.korisnikDao().getAll()
            val displayList = korisnici.map {
                "${it.radnikR} — (privilegija ${it.privilegija})"
            }
            listView.adapter = ArrayAdapter(
                this@KorisnikAddActivity,
                android.R.layout.simple_list_item_1,
                displayList
            )
        }
    }

    // ---------------------------------------------------------
    // ✔ Učitavanje korisnika za uređivanje
    // ---------------------------------------------------------
    private fun loadForEdit(pos: Int) {
        val k = korisnici[pos]
        editId = k.id

        txtRadnikR.setText(k.radnikR)
        txtLozinka.setText(k.lozinka)

        spnPrivilegija.setSelection(if (k.privilegija == 1) 0 else 1)

        btnSave.text = "Ažuriraj korisnika"
    }

    // ---------------------------------------------------------
    // ✔ Potvrda brisanja
    // ---------------------------------------------------------
    private fun confirmDelete(pos: Int) {

        val k = korisnici[pos]

        AlertDialog.Builder(this)
            .setTitle("Brisanje korisnika")
            .setMessage("Da li želite obrisati korisnika ${k.radnikR}?")
            .setPositiveButton("Da") { _, _ ->
                deleteUser(pos)
            }
            .setNegativeButton("Ne", null)
            .show()
    }

    // ---------------------------------------------------------
    // ✔ Brisanje iz Room baze
    // ---------------------------------------------------------
    private fun deleteUser(pos: Int) {
        val k = korisnici[pos]

        lifecycleScope.launch {
            db.korisnikDao().delete(k)
            loadUsers()
            Toast.makeText(this@KorisnikAddActivity, "Korisnik obrisan", Toast.LENGTH_SHORT).show()
        }
    }

    // ---------------------------------------------------------
    // ✔ Spremanje korisnika (INSERT ili UPDATE)
    // ---------------------------------------------------------
    private fun saveUser() {
        val r = txtRadnikR.text.toString().trim()
        val p = txtLozinka.text.toString().trim()
        val priv = if (spnPrivilegija.selectedItemPosition == 0) 1 else 2

        if (r.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Popuni sva polja!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val k = Korisnik(
                id = editId ?: 0,
                radnikR = r,
                lozinka = p,
                privilegija = priv
            )

            if (editId == null) {
                db.korisnikDao().insert(k)
            } else {
                db.korisnikDao().update(k)
            }

            resetForm()
            loadUsers()
        }
    }

    // ---------------------------------------------------------
    // ✔ Reset forme
    // ---------------------------------------------------------
    private fun resetForm() {
        editId = null
        txtRadnikR.setText("")
        txtLozinka.setText("")
        spnPrivilegija.setSelection(1)
        btnSave.text = "Dodaj korisnika"
    }
}
