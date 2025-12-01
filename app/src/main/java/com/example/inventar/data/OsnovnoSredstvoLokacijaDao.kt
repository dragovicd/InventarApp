package com.example.inventar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface OsnovnoSredstvoLokacijaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lista: List<OsnovnoSredstvoLokacija>)

    @Query("DELETE FROM osnovna_sredstva_lokacija")
    suspend fun clear()

    @Query("SELECT * FROM osnovna_sredstva_lokacija ORDER BY naziv")
    suspend fun getAll(): List<OsnovnoSredstvoLokacija>

    @Query("SELECT * FROM osnovna_sredstva_lokacija WHERE sifraOS = :sifra LIMIT 1")
    suspend fun getById(sifra: String): OsnovnoSredstvoLokacija?



}

