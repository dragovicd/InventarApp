package com.example.inventar.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.inventar.R

class ItemOptionsActivity : AppCompatActivity() {

    private var itemId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item_options)

        itemId = intent.getIntExtra("item_id", 0)

        // ✔ UREDI → otvaramo MainActivity u edit modu
        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            val i = Intent(this, MainActivity::class.java)
            i.putExtra("id", itemId)
            startActivity(i)
            finish()
        }

        // ✔ OBRIŠI → ide na ConfirmDeleteActivity
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val i = Intent(this, ConfirmDeleteActivity::class.java)
            i.putExtra("item_id", itemId)
            startActivity(i)
            finish()
        }

        // ✔ PONIŠTI → samo zatvori prozor
        findViewById<Button>(R.id.btnCancel).setOnClickListener {
            finish()
        }
    }
}
