package com.example.tasks.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HolidayImageDao {
    @Query("SELECT * FROM holiday_images WHERE category = :category ORDER BY cachedDate DESC LIMIT 1")
    fun getLatestHolidayImage(category: String = "new_year"): Flow<HolidayImage?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(image: HolidayImage)

    @Query("DELETE FROM holiday_images WHERE cachedDate < :expiryDate")
    suspend fun deleteOldImages(expiryDate: Long)

    @Query("SELECT COUNT(*) FROM holiday_images WHERE category = :category")
    suspend fun getImageCount(category: String = "new_year"): Int

    @Query("SELECT * FROM holiday_images WHERE cachedDate = :date LIMIT 1")
    fun getHolidayImageByDate(date: Long): Flow<HolidayImage?>
}