package com.example.inventar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "osnovna_sredstva_lista")
data class OsnovnoSredstvoLista(
    @PrimaryKey val inventarniBroj: String,
    val opisObjekta: String? = null
)