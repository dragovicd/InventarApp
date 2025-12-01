package com.example.inventar.ui.sync

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.inventar.R
import com.example.inventar.data.AppDatabase
import com.example.inventar.data.DatabaseProvider
import com.example.inventar.data.SyncService
import kotlinx.coroutines.launch

class SyncLokacijaActivity : AppCompatActivity() {

    private lateinit var txtStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSync: Button
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sync_lokacija)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbarLokacija)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Sync Lokacija"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        txtStatus = findViewById(R.id.txtStatusLokacija)
        progressBar = findViewById(R.id.progressLokacija)
        btnSync = findViewById(R.id.btnSyncLokacija)

        db = DatabaseProvider.getDatabase(this)

        btnSync.setOnClickListener {
            startLokacijaSync()
        }
    }

    private fun startLokacijaSync() {
        progressBar.progress = 0
        txtStatus.text = "Pokrećem sinhronizaciju..."

        lifecycleScope.launch {

            val result = SyncService.syncLokacija(
                context = this@SyncLokacijaActivity,
                db = db
            ) { current, total ->
                updateProgress(current, total)
            }

            Toast.makeText(this@SyncLokacijaActivity, result, Toast.LENGTH_LONG).show()
        }
    }

    private fun updateProgress(current: Int, total: Int) {
        progressBar.max = total
        progressBar.progress = current
        txtStatus.text = "Sinhronizovano $current / $total"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
