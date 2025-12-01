package com.example.inventar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ItemDao {

    // ============================================
    // INSERT
    // ============================================
    @Insert
    suspend fun insertAndReturnId(item: Item): Long


    // ============================================
    // FULL UPDATE — 1:1 SQL tabela
    // ============================================
    @Query("""
        UPDATE inventar_mob SET 
            barcode = :barcode,
            quantity = :quantity,
            location = :location,
            status = :status,
            radnikR = :radnikR,
            timestamp = :timestamp,
            deleted = :deleted,
            image_location = :imageLocation,
            device_index_id = :deviceIndexId,
            is_synced = :isSynced
            
        WHERE id = :id
    """)
    suspend fun updateFull(
        id: Int,
        barcode: String,
        quantity: Int,
        location: String?,
        status: String?,
        radnikR: String?,
        timestamp: Long,
        deleted: Int,
        imageLocation: String?,
        deviceIndexId: String?,
        isSynced: Int
    )


    // ============================================
    // DELETE
    // ============================================
    @Query("UPDATE inventar_mob SET deleted = 1 WHERE id = :id")
    suspend fun softDelete(id: Int)

    @Query("DELETE FROM inventar_mob WHERE id = :id")
    suspend fun hardDelete(id: Int)


    // ============================================
    // SYNC FLAG UPDATE
    // ============================================
    @Query("UPDATE inventar_mob SET device_index_id = :deviceIndex WHERE id = :id")
    suspend fun markSynced(id: Int, deviceIndex: String)


    // ============================================
    // SELECT UPITI
    // ============================================
    @Query("SELECT * FROM inventar_mob WHERE deleted = 0 ORDER BY timestamp DESC")
    suspend fun getAll(): List<Item>

    @Query("SELECT * FROM inventar_mob WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): Item?

    @Query("SELECT * FROM inventar_mob ORDER BY id DESC LIMIT 1")
    suspend fun getLastInserted(): Item?

    @Query("SELECT * FROM inventar_mob WHERE is_synced = 0")
    fun getUnsynced(): List<Item>


}
