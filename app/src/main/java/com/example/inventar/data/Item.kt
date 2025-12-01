package com.example.inventar.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventar_mob")
data class Item(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "barcode")
    val barcode: String,

    @ColumnInfo(name = "quantity")
    val quantity: Int = 0,

    @ColumnInfo(name = "location")
    val location: String? = null,

    @ColumnInfo(name = "status")
    val status: String? = null,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "deleted")
    val deleted: Int = 0,

    @ColumnInfo(name = "is_synced")
    val isSynced: Int = 0,

    @ColumnInfo(name = "radnikR")
    val radnikR: String? = null,

    @ColumnInfo(name = "device_index_id")
    val device_index_id: String? = null,

    @ColumnInfo(name = "image_location")
    val image_location: String? = null


)
