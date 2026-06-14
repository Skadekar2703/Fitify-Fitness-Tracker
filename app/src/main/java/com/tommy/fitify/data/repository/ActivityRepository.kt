package com.tommy.fitify.data.repository

import com.tommy.fitify.data.local.entities.ActivityEntity
import kotlinx.coroutines.flow.Flow

interface ActivityRepository {
    fun getActivitiesFlow(): Flow<List<ActivityEntity>>
    suspend fun saveActivity(activity: ActivityEntity): Result<Unit>
    suspend fun deleteActivity(activityId: String): Result<Unit>
}
