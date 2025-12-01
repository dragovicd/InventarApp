package com.example.inventar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface OsnovnoSredstvoListaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lista: List<OsnovnoSredstvoLista>)

    @Query("DELETE FROM osnovna_sredstva_lista")
    suspend fun clear()

    @Query("SELECT * FROM osnovna_sredstva_lista ORDER BY opisObjekta")
    suspend fun getAll(): List<OsnovnoSredstvoLista>

    @Query("SELECT * FROM osnovna_sredstva_lista WHERE inventarniBroj = :broj LIMIT 1")
    suspend fun getByInventarniBroj(broj: String): OsnovnoSredstvoLista?




}
