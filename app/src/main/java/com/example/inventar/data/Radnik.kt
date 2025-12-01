package com.example.inventar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "radnik")
data class Radnik(

    @PrimaryKey
    val radnikR: String,        // ID radnika iz SQL Servera

    val radnikIme: String? = null  // Ime i prezime radnika
)
