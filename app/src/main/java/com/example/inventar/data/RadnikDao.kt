package com.example.inventar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RadnikDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(radnici: List<Radnik>)

    @Query("DELETE FROM radnik")
    suspend fun clear()

    @Query("SELECT * FROM radnik ORDER BY radnikIme")
    suspend fun getAll(): List<Radnik>

    // 🔥 OVO je nedostajalo
    @Query("SELECT * FROM radnik WHERE radnikR = :sifra LIMIT 1")
    suspend fun getById(sifra: String): Radnik?
}




