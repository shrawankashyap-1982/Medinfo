package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM searched_medicines ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM searched_medicines WHERE isBookmarked = 1 ORDER BY timestamp DESC")
    fun getBookmarkedMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM searched_medicines WHERE medicineName = :name LIMIT 1")
    suspend fun getMedicineByName(name: String): MedicineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity)

    @Query("UPDATE searched_medicines SET isBookmarked = :isBookmarked WHERE medicineName = :name")
    suspend fun updateBookmarkStatus(name: String, isBookmarked: Boolean)

    @Query("DELETE FROM searched_medicines WHERE medicineName = :name")
    suspend fun deleteMedicine(name: String)

    @Query("DELETE FROM searched_medicines WHERE isBookmarked = 0")
    suspend fun clearHistoryOnly()
}
