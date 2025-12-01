package com.example.inventar.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.example.inventar.R
import com.example.inventar.PortraitCaptureActivity
import com.example.inventar.data.*
import com.example.inventar.ui.sync.SyncLokacijaActivity
import com.example.inventar.ui.sync.SyncOsnovnaSredstvaActivity
import com.example.inventar.ui.sync.SyncRadnikActivity
import com.google.zxing.integration.android.IntentIntegrator
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    // UI
    private lateinit var txtBarcode: EditText
    private lateinit var lblOsNaziv: TextView

    private lateinit var txtLocation: EditText
    private lateinit var lblLokNaziv: TextView

    private lateinit var txtRadnikR: EditText
    private lateinit var lblRadnikIme: TextView

    private lateinit var txtQuantity: EditText
    private lateinit var spnStatus: Spinner
    private lateinit var imgPhoto: ImageView
    private lateinit var btnSave: Button
    private lateinit var btnScanBarcode: ImageButton
    private lateinit var btnScanLocation: ImageButton

    private lateinit var db: AppDatabase

    private var image_location: String = ""
    private var editId: Int? = null
    private var editDeviceIndex: String? = null

    private var lastScanType: String? = null
    private lateinit var loggedUserR: String

    private val REQUEST_TAKE_PHOTO = 1
    private val REQUEST_CAMERA_PERMISSION = 100


    // ============================================================================
    // ON CREATE
    // ============================================================================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        checkCameraPermission()

        loggedUserR = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("radnikR", "") ?: ""

        // UI
        txtBarcode = findViewById(R.id.txtBarcode)
        lblOsNaziv = findViewById(R.id.lblOsNaziv)

        txtLocation = findViewById(R.id.txtLocation)
        lblLokNaziv = findViewById(R.id.lblLokNaziv)

        txtRadnikR = findViewById(R.id.txtRadnikR)
        lblRadnikIme = findViewById(R.id.lblRadnikIme)

        txtQuantity = findViewById(R.id.txtQuantity)
        spnStatus = findViewById(R.id.spnStatus)
        imgPhoto = findViewById(R.id.imgPhoto)
        btnSave = findViewById(R.id.btnSave)
        btnScanBarcode = findViewById(R.id.btnScanBarcode)
        btnScanLocation = findViewById(R.id.btnScanLocation)

        ArrayAdapter.createFromResource(
            this,
            R.array.status_options,
            android.R.layout.simple_spinner_item
        ).also { a ->
            a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spnStatus.adapter = a
        }

        db = DatabaseProvider.getDatabase(this)

        setupLookups()
        applyEditModeIfExists()

        // SCAN
        btnScanBarcode.setOnClickListener {
            lastScanType = "barcode"
            startBarcodeScanner("Skeniraj barkod OS")
        }
        btnScanLocation.setOnClickListener {
            lastScanType = "location"
            startBarcodeScanner("Skeniraj barkod lokacije")
        }

        // PHOTO
        imgPhoto.setOnLongClickListener {
            startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), REQUEST_TAKE_PHOTO)
            true
        }

        btnSave.setOnClickListener { saveItem() }
    }


    // ============================================================================
    // EDIT MODE
    // ============================================================================
    private fun applyEditModeIfExists() {
        editId = intent.getIntExtra("id", 0).takeIf { it != 0 }
        if (editId == null) return

        lifecycleScope.launch {
            val item = db.itemDao().getById(editId!!)
            if (item != null) {

                editDeviceIndex = item.device_index_id

                txtBarcode.setText(item.barcode)
                txtQuantity.setText(item.quantity.toString())
                txtLocation.setText(item.location ?: "")
                txtRadnikR.setText(item.radnikR ?: "")

                spnStatus.setSelection(
                    (spnStatus.adapter as ArrayAdapter<String>)
                        .getPosition(item.status)
                )

                if (!item.image_location.isNullOrEmpty()) {
                    val f = File(item.image_location)
                    if (f.exists()) {
                        imgPhoto.setImageBitmap(BitmapFactory.decodeFile(f.absolutePath))
                        image_location = item.image_location
                    }
                }

                lblOsNaziv.text =
                    db.osnovnoSredstvoListaDao().getByInventarniBroj(item.barcode)?.opisObjekta ?: ""

                lblLokNaziv.text =
                    db.osnovnoSredstvoLokacijaDao().getById(item.location ?: "")?.naziv ?: ""

                lblRadnikIme.text =
                    db.radnikDao().getById(item.radnikR ?: "")?.radnikIme ?: ""

                btnSave.text = "Ažuriraj"
            }
        }
    }


    // ============================================================================
    // SAVE
    // ============================================================================
    private fun saveItem() {

        val barcode = txtBarcode.text.toString().trim()
        val quantity = txtQuantity.text.toString().toIntOrNull() ?: 0
        val location = txtLocation.text.toString().trim()
        val radnikR = txtRadnikR.text.toString().trim()
        val status = spnStatus.selectedItem.toString()

        if (barcode.isEmpty()) {
            Toast.makeText(this, "Unesi barkod!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {

            // UPDATE
            if (editId != null) {

                val item = db.itemDao().getById(editId!!)!!

                db.itemDao().updateFull(
                    id = item.id,
                    barcode = barcode,
                    quantity = quantity,
                    location = location,
                    status = status,
                    radnikR = radnikR,
                    timestamp = item.timestamp,
                    deleted = 0,
                    imageLocation = image_location,
                    deviceIndexId = editDeviceIndex,
                    isSynced = 0
                )

            } else {
                // INSERT
                val newItem = Item(
                    barcode = barcode,
                    quantity = quantity,
                    location = location,
                    status = status,
                    radnikR = radnikR,
                    image_location = image_location
                )

                val newId = db.itemDao().insertAndReturnId(newItem)
                val deviceIndex = "${loggedUserR}-ID-${newId}"

                db.itemDao().markSynced(newId.toInt(), deviceIndex)
            }

            runOnUiThread {
                Toast.makeText(
                    this@MainActivity,
                    if (editId != null) "Ažurirano!" else "Spremljeno!",
                    Toast.LENGTH_SHORT
                ).show()

                resetForm()
            }
        }
    }


    // ============================================================================
    // LOOKUPS
    // ============================================================================
    private fun setupLookups() {

        txtBarcode.addTextChangedListener {
            val v = it.toString().trim()
            if (v.isEmpty()) {
                lblOsNaziv.text = ""
                return@addTextChangedListener
            }
            lifecycleScope.launch {
                lblOsNaziv.text =
                    db.osnovnoSredstvoListaDao().getByInventarniBroj(v)?.opisObjekta
                        ?: "❌ Nepostojeći inventarni broj"
            }
        }

        txtLocation.addTextChangedListener {
            val v = it.toString().trim()
            if (v.isEmpty()) {
                lblLokNaziv.text = ""
                return@addTextChangedListener
            }
            lifecycleScope.launch {
                lblLokNaziv.text =
                    db.osnovnoSredstvoLokacijaDao().getById(v)?.naziv
                        ?: "❌ Nepostojeća lokacija"
            }
        }

        txtRadnikR.addTextChangedListener {
            val v = it.toString().trim()
            if (v.isEmpty()) {
                lblRadnikIme.text = ""
                return@addTextChangedListener
            }
            lifecycleScope.launch {
                lblRadnikIme.text =
                    db.radnikDao().getById(v)?.radnikIme
                        ?: "❌ Nepostojeći radnik"
            }
        }
    }


    // ============================================================================
    // SCANNER & PHOTO
    // ============================================================================
    private fun startBarcodeScanner(prompt: String) {
        val integrator = IntentIntegrator(this)
        integrator.setPrompt(prompt)
        integrator.setOrientationLocked(false)
        integrator.captureActivity = PortraitCaptureActivity::class.java
        integrator.initiateScan()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_TAKE_PHOTO && resultCode == Activity.RESULT_OK) {

            val bmp = data?.extras?.get("data") as Bitmap
            imgPhoto.setImageBitmap(bmp)

            val f = File(externalCacheDir, "os_${System.currentTimeMillis()}.jpg")
            FileOutputStream(f).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            image_location = f.absolutePath
            return
        }

        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null && result.contents != null) {

            when (lastScanType) {
                "barcode" -> txtBarcode.setText(result.contents)
                "location" -> txtLocation.setText(result.contents)
            }

            lastScanType = null
        }
    }


    // ============================================================================
    // MENU
    // ============================================================================
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)

        val privilegija =
            getSharedPreferences("auth", MODE_PRIVATE).getInt("privilegija", 2)

        if (privilegija != 1) {
            menu?.findItem(R.id.menu_korisnici)?.isVisible = false
            menu?.findItem(R.id.menu_sync_radnik)?.isVisible = false
            menu?.findItem(R.id.menu_sync_lokacija)?.isVisible = false
            menu?.findItem(R.id.menu_sync_os)?.isVisible = false
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {

            R.id.menu_logout -> {
                getSharedPreferences("auth", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply()

                val i = Intent(this, LoginActivity::class.java)
                i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(i)
                true
            }

            R.id.menu_view_list -> {
                startActivity(Intent(this, ListActivity::class.java))
                true
            }

            R.id.menu_sync -> {
                lifecycleScope.launch { SyncService.syncToServer(this@MainActivity, db) }
                true
            }

            // 🔥 DODANO — OTVARANJE SYNC EKRANA
            R.id.menu_sync_radnik -> {
                startActivity(Intent(this, SyncRadnikActivity::class.java))
                true
            }

            R.id.menu_sync_lokacija -> {
                startActivity(Intent(this, SyncLokacijaActivity::class.java))
                true
            }

            R.id.menu_sync_os -> {
                startActivity(Intent(this, SyncOsnovnaSredstvaActivity::class.java))
                true
            }

            // 🔥 DODANO — OTVARANJE KORISNIKA
            R.id.menu_korisnici -> {
                startActivity(Intent(this, KorisnikAddActivity::class.java))
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }



    // ============================================================================
    // CAMERA/RESET
    // ============================================================================
    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                REQUEST_CAMERA_PERMISSION
            )
        }
    }

    private fun resetForm() {
        txtBarcode.setText("")
        txtQuantity.setText("")
        txtLocation.setText("")
        txtRadnikR.setText("")

        lblOsNaziv.text = ""
        lblLokNaziv.text = ""
        lblRadnikIme.text = ""

        spnStatus.setSelection(0)
        imgPhoto.setImageResource(0)
        imgPhoto.setBackgroundResource(R.drawable.bg_camera_placeholder)

        image_location = ""
        editId = null
        editDeviceIndex = null

        btnSave.text = "Spremi"
    }

}
