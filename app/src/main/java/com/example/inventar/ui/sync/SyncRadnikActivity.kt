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

class SyncRadnikActivity : AppCompatActivity() {

    private lateinit var txtStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSync: Button
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sync_radnik)

        // Toolbar
        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbarRadnik)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Sync Radnik"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        txtStatus = findViewById(R.id.txtStatusRadnik)
        progressBar = findViewById(R.id.progressRadnik)
        btnSync = findViewById(R.id.btnSyncRadnik)

        db = DatabaseProvider.getDatabase(this)

        btnSync.setOnClickListener {
            startRadnikSync()
        }
    }

    private fun startRadnikSync() {
        progressBar.progress = 0
        txtStatus.text = "Pokrećem sinhronizaciju..."

        lifecycleScope.launch {

            val result = SyncService.syncRadnik(
                context = this@SyncRadnikActivity,
                db = db
            ) { current, total ->
                updateProgress(current, total)
            }

            Toast.makeText(this@SyncRadnikActivity, result, Toast.LENGTH_LONG).show()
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
