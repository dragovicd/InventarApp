package com.example.inventar.data

import android.content.Context
import android.os.Build
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.Inet4Address
import java.net.NetworkInterface

object SyncService {

    private const val SYNC_URL = "http://192.168.70.105/sync_inventar.php"
    private val client = OkHttpClient()

    // 🔒 sprječava dupli sync
    private var syncRunning = false

    // ------------------------------------------------------------
    private fun getDeviceName(): String = Build.MODEL ?: "UNKNOWN_DEVICE"

    private fun getDeviceIp(): String {
        return try {
            NetworkInterface.getNetworkInterfaces().toList()
                .flatMap { it.inetAddresses.toList() }
                .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
                ?.hostAddress ?: "0.0.0.0"
        } catch (e: Exception) {
            "0.0.0.0"
        }
    }

    // =========================================================================
    // 1️⃣ SYNC INVENTAR
    // =========================================================================
    suspend fun syncToServer(context: Context, db: AppDatabase) {

        if (syncRunning) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "⏳ Sinhronizacija već traje...", Toast.LENGTH_SHORT).show()
            }
            return
        }
        syncRunning = true

        withContext(Dispatchers.IO) {

            try {
                // ✔ UZIMAMO SAMO ONE STAVKE KOJE NISU SINHRONIZOVANE
                val items = db.itemDao().getUnsynced()

                if (items.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Nema podataka za slanje.", Toast.LENGTH_SHORT).show()
                    }
                    syncRunning = false
                    return@withContext
                }

                val deviceIp = getDeviceIp()
                val deviceName = getDeviceName()

                val jsonArray = JSONArray()

                for (item in items) {
                    val obj = JSONObject()

                    obj.put("device_index_id", item.device_index_id ?: "")
                    obj.put("barcode", item.barcode)
                    obj.put("quantity", item.quantity)
                    obj.put("location", item.location)
                    obj.put("status", item.status)
                    obj.put("timestamp", item.timestamp)

                    // ✔ OVO JE KLJUČNO: ŠALJEMO SOFT DELETE STATUS
                    obj.put("deleted", item.deleted)

                    obj.put("radnikR", item.radnikR)
                    obj.put("device_ip", deviceIp)
                    obj.put("device_name", deviceName)

                    jsonArray.put(obj)
                }

                val body = jsonArray.toString()
                    .toRequestBody("application/json; charset=utf-8".toMediaType())

                val request = Request.Builder()
                    .url(SYNC_URL)
                    .post(body)
                    .build()

                val response = client.newCall(request).execute()

                if (response.isSuccessful) {

                    // ✔ OVAJ DIO JE BITAN → SVE POSLANE OZNAČAVAMO KAO SINHRONIZOVANE
                    for (item in items) {
                        db.itemDao().markSynced(item.id, item.device_index_id ?: "")
                    }

                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "✔ Sinhronizacija završena.", Toast.LENGTH_LONG).show()
                    }

                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "❌ Greška na serveru!", Toast.LENGTH_LONG).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "⚠️ ${e.message}", Toast.LENGTH_LONG).show()
                }
            } finally {
                syncRunning = false
            }
        }
    }


    // =========================================================================
    // 2️⃣ SYNC RADNIK
    // =========================================================================
    suspend fun syncRadnik(
        context: Context,
        db: AppDatabase,
        onProgress: (current: Int, total: Int) -> Unit
    ): String = withContext(Dispatchers.IO) {

        try {
            val url = "$SYNC_URL?mode=radnik"
            val response = client.newCall(Request.Builder().url(url).get().build()).execute()

            val json = JSONObject(response.body?.string() ?: return@withContext "❌ Prazan odgovor")
            if (!json.getBoolean("success")) return@withContext "❌ Greška servera"

            val array = json.getJSONArray("radnik")
            val total = array.length()

            db.radnikDao().clear()

            for (i in 0 until total) {
                val obj = array.getJSONObject(i)

                db.radnikDao().insertAll(
                    listOf(
                        Radnik(
                            radnikR = obj.getString("radnikR"),
                            radnikIme = obj.getString("radnikIme")
                        )
                    )
                )
                onProgress(i + 1, total)
            }

            return@withContext "✔ Sinhronizacija radnika završena ($total)"

        } catch (e: Exception) {
            return@withContext "❌ Greška: ${e.message}"
        }
    }

    // =========================================================================
    // 3️⃣ SYNC LOKACIJE
    // =========================================================================
    suspend fun syncLokacija(
        context: Context,
        db: AppDatabase,
        onProgress: (current: Int, total: Int) -> Unit
    ): String = withContext(Dispatchers.IO) {

        try {
            val url = "$SYNC_URL?mode=lokacija"
            val response = client.newCall(Request.Builder().url(url).get().build()).execute()

            val json = JSONObject(response.body?.string() ?: return@withContext "❌ Prazan odgovor")
            if (!json.getBoolean("success")) return@withContext "❌ Server error"

            val array = json.getJSONArray("lokacije")
            val total = array.length()

            db.osnovnoSredstvoLokacijaDao().clear()

            for (i in 0 until total) {
                val obj = array.getJSONObject(i)

                db.osnovnoSredstvoLokacijaDao().insertAll(
                    listOf(
                        OsnovnoSredstvoLokacija(
                            sifraOS = obj.getString("sifraOS"),
                            naziv = obj.getString("naziv"),
                            opis = obj.getString("opis")
                        )
                    )
                )
                onProgress(i + 1, total)
            }

            return@withContext "✔ Sinhronizacija lokacija završena ($total)"

        } catch (e: Exception) {
            return@withContext "❌ ${e.message}"
        }
    }

    // =========================================================================
    // 4️⃣ SYNC OS LISTA
    // =========================================================================
    suspend fun syncOsnovnaSredstva(
        context: Context,
        db: AppDatabase,
        onProgress: (current: Int, total: Int) -> Unit
    ): String = withContext(Dispatchers.IO) {

        try {
            val url = "$SYNC_URL?mode=os"
            val response = client.newCall(Request.Builder().url(url).get().build()).execute()

            val json = JSONObject(response.body?.string() ?: return@withContext "❌ Prazan odgovor")
            if (!json.getBoolean("success")) return@withContext "❌ Server error"

            val array = json.getJSONArray("osnova")
            val total = array.length()

            db.osnovnoSredstvoListaDao().clear()

            for (i in 0 until total) {
                val obj = array.getJSONObject(i)

                db.osnovnoSredstvoListaDao().insertAll(
                    listOf(
                        OsnovnoSredstvoLista(
                            inventarniBroj = obj.getString("inventarniBroj"),
                            opisObjekta = obj.getString("opisObjekta")
                        )
                    )
                )
                onProgress(i + 1, total)
            }

            return@withContext "✔ Sinhronizacija OS završena ($total)"

        } catch (e: Exception) {
            return@withContext "❌ ${e.message}"
        }
    }
}
