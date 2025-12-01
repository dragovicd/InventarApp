package com.example.inventar.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.inventar.R
import com.example.inventar.data.AppDatabase
import com.example.inventar.data.Korisnik
import kotlinx.coroutines.launch

class KorisnikEditActivity : AppCompatActivity() {

    private lateinit var txtRadnikR: EditText
    private lateinit var txtLozinka: EditText
    private lateinit var spnPriv: Spinner
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button

    private var editId: Int? = null
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_korisnik_edit)

        txtRadnikR = findViewById(R.id.txtRadnikR)
        txtLozinka = findViewById(R.id.txtLozinka)
        spnPriv = findViewById(R.id.spnPrivilegija)
        btnSave = findViewById(R.id.btnSaveUser)
        btnDelete = findViewById(R.id.btnDeleteUser)

        db = AppDatabase.getDatabase(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf("Admin (1)", "Korisnik (2)")
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnPriv.adapter = adapter

        // EDIT MODE
        editId = intent.getIntExtra("id", 0).takeIf { it != 0 }

        if (editId != null) {
            txtRadnikR.setText(intent.getStringExtra("radnikR"))
            txtLozinka.setText(intent.getStringExtra("lozinka"))
            val privilegija = intent.getIntExtra("privilegija", 2)
            spnPriv.setSelection(if (privilegija == 1) 0 else 1)
        } else {
            btnDelete.isEnabled = false
        }

        btnSave.setOnClickListener { saveUser() }
        btnDelete.setOnClickListener { deleteUser() }
    }

    private fun saveUser() {

        val r = txtRadnikR.text.toString().trim()
        val p = txtLozinka.text.toString().trim()
        val priv = if (spnPriv.selectedItemPosition == 0) 1 else 2

        if (r.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Unesi podatke", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {

            val k = Korisnik(
                id = editId ?: 0,
                radnikR = r,
                lozinka = p,
                privilegija = priv
            )

            if (editId == null) db.korisnikDao().insert(k)
            else db.korisnikDao().update(k)

            finish()
        }
    }

    private fun deleteUser() {
        lifecycleScope.launch {
            val k = Korisnik(
                id = editId!!,
                radnikR = txtRadnikR.text.toString(),
                lozinka = txtLozinka.text.toString(),
                privilegija = if (spnPriv.selectedItemPosition == 0) 1 else 2
            )

            db.korisnikDao().delete(k)
            finish()
        }
    }
}
