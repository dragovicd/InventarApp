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

class SyncOsnovnaSredstvaActivity : AppCompatActivity() {

    private lateinit var txtStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnSync: Button
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sync_osnovna_sredstva)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbarOS)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Sync Osnovnih Sredstava"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        txtStatus = findViewById(R.id.txtStatusOS)
        progressBar = findViewById(R.id.progressOS)
        btnSync = findViewById(R.id.btnSyncOS)

        db = DatabaseProvider.getDatabase(this)

        btnSync.setOnClickListener {
            startOsnovnaSync()
        }
    }

    private fun startOsnovnaSync() {
        progressBar.progress = 0
        txtStatus.text = "Pokrećem sinhronizaciju..."

        lifecycleScope.launch {

            val result = SyncService.syncOsnovnaSredstva(
                context = this@SyncOsnovnaSredstvaActivity,
                db = db
            ) { current, total ->
                updateProgress(current, total)
            }

            Toast.makeText(this@SyncOsnovnaSredstvaActivity, result, Toast.LENGTH_LONG).show()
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
