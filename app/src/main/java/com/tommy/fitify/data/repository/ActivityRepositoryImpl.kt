package com.tommy.fitify.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.tommy.fitify.data.local.dao.ActivityDao
import com.tommy.fitify.data.local.entities.ActivityEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class ActivityRepositoryImpl @Inject constructor(
    private val activityDao: ActivityDao,
    private val challengeRepositoryProvider: Provider<ChallengeRepository>
) : ActivityRepository {

    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override fun getActivitiesFlow(): Flow<List<ActivityEntity>> {
        return activityDao.getAllActivitiesFlow()
    }

    override suspend fun saveActivity(activity: ActivityEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            activityDao.insertActivity(activity)

            val uid = firebaseAuth.currentUser?.uid ?: activity.userId
            if (uid.isNotEmpty()) {
                try {
                    val activityMap = hashMapOf(
                        "activityId" to activity.activityId,
                        "userId" to uid,
                        "activityType" to activity.activityType,
                        "distance" to activity.distance,
                        "duration" to activity.duration,
                        "avgSpeed" to activity.avgSpeed,
                        "maxSpeed" to activity.maxSpeed,
                        "calories" to activity.calories,
                        "startTime" to activity.startTime,
                        "endTime" to activity.endTime,
                        "routePoints" to activity.routePoints.map {
                            mapOf("latitude" to it.latitude, "longitude" to it.longitude, "timestamp" to it.timestamp)
                        }
                    )
                    firestore.collection("users").document(uid)
                        .collection("activities").document(activity.activityId)
                        .set(activityMap).await()
                } catch (e: Exception) {
                    // Fail gracefully if offline
                }
            }

            challengeRepositoryProvider.get().updateChallengesAndBadgesAfterActivity(
                activityType = activity.activityType,
                distance = activity.distance,
                calories = activity.calories,
                timestamp = activity.startTime
            )

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteActivity(activityId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val activity = activityDao.getActivityById(activityId)
            activityDao.deleteActivity(activityId)

            val uid = firebaseAuth.currentUser?.uid ?: activity?.userId
            if (!uid.isNullOrEmpty()) {
                try {
                    firestore.collection("users").document(uid)
                        .collection("activities").document(activityId)
                        .delete().await()
                } catch (e: Exception) {
                    // Fail gracefully if offline
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
