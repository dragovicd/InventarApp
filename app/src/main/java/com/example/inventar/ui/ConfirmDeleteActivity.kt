package com.example.inventar.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.inventar.R
import com.example.inventar.data.AppDatabase
import com.example.inventar.data.DatabaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ConfirmDeleteActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var itemId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm_delete)

        db = DatabaseProvider.getDatabase(this)
        itemId = intent.getIntExtra("item_id", 0)

        findViewById<Button>(R.id.btnYes).setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                db.itemDao().softDelete(itemId)

                runOnUiThread {
                    goBackToList()
                }
            }
        }

        findViewById<Button>(R.id.btnNo).setOnClickListener {
            goBackToList()
        }
    }

    private fun goBackToList() {
        val i = Intent(this, ListActivity::class.java)
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(i)
        finish()
    }
}
