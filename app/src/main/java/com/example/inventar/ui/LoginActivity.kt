package com.example.inventar.ui

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.inventar.R
import com.example.inventar.data.AppDatabase
import com.example.inventar.data.Korisnik
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var txtUser: EditText
    private lateinit var txtPass: EditText
    private lateinit var btnLogin: Button
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        txtUser = findViewById(R.id.txtUser)
        txtPass = findViewById(R.id.txtPass)
        btnLogin = findViewById(R.id.btnLogin)

        db = AppDatabase.getDatabase(this)

        // ▶ 1. PROVJERA I AUTOMATSKO DODAVANJE ADMINA
        lifecycleScope.launch {
            val dao = db.korisnikDao()

            if (dao.getAll().isEmpty()) {
                dao.insert(
                    Korisnik(
                        radnikR = "R730",
                        lozinka = "Elas2025",
                        privilegija = 1
                    )
                )
            }
        }

        // ▶ 2. LOGIN DUGME
        btnLogin.setOnClickListener {

            val r = txtUser.text.toString().trim()
            val p = txtPass.text.toString().trim()

            if (r.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Unesi podatke!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val korisnik = db.korisnikDao().getByRadnikR(r)

                if (korisnik == null || korisnik.lozinka != p) {
                    runOnUiThread {
                        Toast.makeText(
                            this@LoginActivity,
                            "Pogrešan login!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                // ▶ 3. SNIMI AUTORIZACIJU
                val prefs = getSharedPreferences("auth", MODE_PRIVATE)
                prefs.edit()
                    .putInt("privilegija", korisnik.privilegija)
                    .putString("radnikR", korisnik.radnikR)
                    .apply()

                // ▶ 4. STARTUJ MAIN
                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            }
        }
    }
}
