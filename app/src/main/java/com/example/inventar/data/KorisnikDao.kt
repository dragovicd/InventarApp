package com.example.inventar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete

@Dao
interface KorisnikDao {

    @Query("SELECT * FROM korisnici ORDER BY radnikR")
    suspend fun getAll(): List<Korisnik>

    @Query("SELECT * FROM korisnici WHERE radnikR = :r LIMIT 1")
    suspend fun getByRadnikR(r: String): Korisnik?

    @Insert
    suspend fun insert(k: Korisnik)

    @Update
    suspend fun update(k: Korisnik)

    @Delete
    suspend fun delete(k: Korisnik)
}


