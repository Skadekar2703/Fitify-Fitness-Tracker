package com.tommy.fitify.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tommy.fitify.data.local.entities.BadgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {
    @Query("SELECT * FROM badges")
    fun getAllBadgesFlow(): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM badges")
    suspend fun getAllBadges(): List<BadgeEntity>

    @Query("SELECT * FROM badges WHERE badgeId = :id LIMIT 1")
    suspend fun getBadgeById(id: String): BadgeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadges(badges: List<BadgeEntity>)

    @Query("UPDATE badges SET unlockedAt = :unlockedAt WHERE badgeId = :id")
    suspend fun unlockBadge(id: String, unlockedAt: Long)

    @Query("DELETE FROM badges")
    suspend fun clearBadges()
}
