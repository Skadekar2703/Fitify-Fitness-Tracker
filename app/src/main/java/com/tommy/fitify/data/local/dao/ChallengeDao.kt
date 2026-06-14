package com.tommy.fitify.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tommy.fitify.data.local.entities.ChallengeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges")
    fun getAllChallengesFlow(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges")
    suspend fun getAllChallenges(): List<ChallengeEntity>

    @Query("SELECT * FROM challenges WHERE challengeId = :id LIMIT 1")
    suspend fun getChallengeById(id: String): ChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<ChallengeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ChallengeEntity)

    @Query("UPDATE challenges SET progress = :progress, isCompleted = :isCompleted WHERE challengeId = :id")
    suspend fun updateProgress(id: String, progress: Float, isCompleted: Boolean)

    @Query("DELETE FROM challenges")
    suspend fun clearChallenges()
}
