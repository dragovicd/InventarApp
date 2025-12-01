package com.example.inventar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "korisnici")
data class Korisnik(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val radnikR: String,
    val lozinka: String,
    val privilegija: Int
)

