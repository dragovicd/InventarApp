package com.example.inventar.ui

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.inventar.R
import com.example.inventar.data.AppDatabase
import com.example.inventar.data.Korisnik
import kotlinx.coroutines.launch

class KorisniciActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var db: AppDatabase
    private lateinit var korisnici: List<Korisnik>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_korisnici)

        listView = findViewById(R.id.listKorisnici)
        db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {
            korisnici = db.korisnikDao().getAll()

            val adapter = ArrayAdapter(
                this@KorisniciActivity,
                android.R.layout.simple_list_item_1,
                korisnici.map { "${it.radnikR} (priv: ${it.privilegija})" }
            )

            listView.adapter = adapter

            listView.setOnItemClickListener { _, _, pos, _ ->
                val k = korisnici[pos]

                val intent = Intent(this@KorisniciActivity, KorisnikEditActivity::class.java)
                intent.putExtra("id", k.id)
                intent.putExtra("radnikR", k.radnikR)
                intent.putExtra("lozinka", k.lozinka)
                intent.putExtra("privilegija", k.privilegija)
                startActivity(intent)
            }
        }
    }
}
