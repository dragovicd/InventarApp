package com.example.inventar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "osnovna_sredstva_lokacija")
data class OsnovnoSredstvoLokacija(
    @PrimaryKey val sifraOS: String,
    val naziv: String? = null,
    val opis: String? = null
)
