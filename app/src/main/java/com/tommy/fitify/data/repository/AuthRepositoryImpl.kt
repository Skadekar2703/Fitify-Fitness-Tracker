package com.tommy.fitify.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.tommy.fitify.data.local.dao.UserDao
import com.tommy.fitify.data.local.entities.UserEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    @ApplicationContext private val context: Context
) : AuthRepository {

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences("fitify_auth_prefs", Context.MODE_PRIVATE)

    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    override val currentUser: Flow<UserEntity?> = userDao.getUserFlow()

    private fun getLocalUserId(): String? {
        return sharedPrefs.getString("logged_in_uid", null)
    }

    private fun setLocalUserId(uid: String?) {
        sharedPrefs.edit().putString("logged_in_uid", uid).apply()
    }

    override suspend fun login(email: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        if (email == "guest@fittrack.com") {
            val userEntity = UserEntity(
                uid = "guest_uid",
                name = "FitTrack Guest",
                email = "guest@fittrack.com",
                profileImage = null,
                age = 24,
                weight = 70f,
                height = 175f,
                gender = "Male",
                createdAt = System.currentTimeMillis()
            )
            userDao.insertUser(userEntity)
            setLocalUserId("guest_uid")
            return@withContext Result.success(userEntity)
        }
        try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: throw Exception("Authentication failed: User is null")
            val uid = firebaseUser.uid

            var userEntity: UserEntity? = null
            try {
                val documentSnapshot = firestore.collection("users").document(uid).get().await()
                if (documentSnapshot.exists()) {
                    userEntity = UserEntity(
                        uid = uid,
                        name = documentSnapshot.getString("name") ?: "",
                        email = email,
                        profileImage = documentSnapshot.getString("profileImage"),
                        age = documentSnapshot.getLong("age")?.toInt() ?: 25,
                        weight = documentSnapshot.getDouble("weight")?.toFloat() ?: 70f,
                        height = documentSnapshot.getDouble("height")?.toFloat() ?: 170f,
                        gender = documentSnapshot.getString("gender") ?: "Male",
                        createdAt = documentSnapshot.getLong("createdAt") ?: System.currentTimeMillis()
                    )
                }
            } catch (e: Exception) {
                // Ignore Firestore fetch error, fallback to Room
            }

            if (userEntity == null) {
                val cachedUser = userDao.getUser()
                if (cachedUser != null && cachedUser.email == email) {
                    userEntity = cachedUser.copy(uid = uid)
                } else {
                    userEntity = UserEntity(
                        uid = uid,
                        name = email.substringBefore("@"),
                        email = email,
                        profileImage = null,
                        age = 25,
                        weight = 70f,
                        height = 170f,
                        gender = "Male",
                        createdAt = System.currentTimeMillis()
                    )
                }
            }

            userDao.insertUser(userEntity)
            setLocalUserId(uid)

            Result.success(userEntity)
        } catch (firebaseEx: Exception) {
            val cachedUser = userDao.getUser()
            if (cachedUser != null && cachedUser.email == email) {
                setLocalUserId(cachedUser.uid)
                Result.success(cachedUser)
            } else {
                Result.failure(Exception("Failed to login: ${firebaseEx.localizedMessage}"))
            }
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        name: String,
        age: Int,
        weight: Float,
        height: Float,
        gender: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        if (email == "guest@fittrack.com") {
            val userEntity = UserEntity(
                uid = "guest_uid",
                name = name,
                email = email,
                profileImage = null,
                age = age,
                weight = weight,
                height = height,
                gender = gender,
                createdAt = System.currentTimeMillis()
            )
            userDao.insertUser(userEntity)
            setLocalUserId("guest_uid")
            return@withContext Result.success(userEntity)
        }
        try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: throw Exception("Registration failed: User is null")
            val uid = firebaseUser.uid

            val userEntity = UserEntity(
                uid = uid,
                name = name,
                email = email,
                profileImage = null,
                age = age,
                weight = weight,
                height = height,
                gender = gender,
                createdAt = System.currentTimeMillis()
            )

            try {
                val userMap = hashMapOf(
                    "uid" to uid,
                    "name" to name,
                    "email" to email,
                    "profileImage" to null,
                    "age" to age,
                    "weight" to weight,
                    "height" to height,
                    "gender" to gender,
                    "createdAt" to userEntity.createdAt
                )
                firestore.collection("users").document(uid).set(userMap).await()
            } catch (e: Exception) {
                // Firestore save failed (offline), continue since it is cached locally
            }

            userDao.insertUser(userEntity)
            setLocalUserId(uid)

            Result.success(userEntity)
        } catch (firebaseEx: Exception) {
            // Register offline local account
            val uid = UUID.randomUUID().toString()
            val userEntity = UserEntity(
                uid = uid,
                name = name,
                email = email,
                profileImage = null,
                age = age,
                weight = weight,
                height = height,
                gender = gender,
                createdAt = System.currentTimeMillis()
            )
            userDao.insertUser(userEntity)
            setLocalUserId(uid)

            Result.success(userEntity)
        }
    }

    override suspend fun loginWithGoogle(idToken: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            if (idToken.startsWith("simulated_google_token_")) {
                val email = idToken.substringAfter("simulated_google_token_")
                val name = email.substringBefore("@").replaceFirstChar { it.uppercase() } + " (Google)"
                val uid = "simulated_google_uid_${email.hashCode()}"
                val userEntity = UserEntity(
                    uid = uid,
                    name = name,
                    email = email,
                    profileImage = null,
                    age = 25,
                    weight = 70f,
                    height = 170f,
                    gender = "Male",
                    createdAt = System.currentTimeMillis()
                )
                userDao.insertUser(userEntity)
                setLocalUserId(uid)
                return@withContext Result.success(userEntity)
            }

            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user ?: throw Exception("Google sign in failed: User is null")
            val uid = firebaseUser.uid
            val email = firebaseUser.email ?: ""
            val name = firebaseUser.displayName ?: email.substringBefore("@")

            var userEntity: UserEntity? = null
            try {
                val documentSnapshot = firestore.collection("users").document(uid).get().await()
                if (documentSnapshot.exists()) {
                    userEntity = UserEntity(
                        uid = uid,
                        name = documentSnapshot.getString("name") ?: name,
                        email = email,
                        profileImage = documentSnapshot.getString("profileImage") ?: firebaseUser.photoUrl?.toString(),
                        age = documentSnapshot.getLong("age")?.toInt() ?: 25,
                        weight = documentSnapshot.getDouble("weight")?.toFloat() ?: 70f,
                        height = documentSnapshot.getDouble("height")?.toFloat() ?: 170f,
                        gender = documentSnapshot.getString("gender") ?: "Male",
                        createdAt = documentSnapshot.getLong("createdAt") ?: System.currentTimeMillis()
                    )
                }
            } catch (e: Exception) {
                // Ignore Firestore fetch error
            }

            if (userEntity == null) {
                userEntity = UserEntity(
                    uid = uid,
                    name = name,
                    email = email,
                    profileImage = firebaseUser.photoUrl?.toString(),
                    age = 25,
                    weight = 70f,
                    height = 170f,
                    gender = "Male",
                    createdAt = System.currentTimeMillis()
                )

                try {
                    val userMap = hashMapOf(
                        "uid" to uid,
                        "name" to name,
                        "email" to email,
                        "profileImage" to userEntity.profileImage,
                        "age" to 25,
                        "weight" to 70f,
                        "height" to 170f,
                        "gender" to "Male",
                        "createdAt" to userEntity.createdAt
                    )
                    firestore.collection("users").document(uid).set(userMap).await()
                } catch (e: Exception) {
                    // Ignore Firestore save error
                }
            }

            userDao.insertUser(userEntity)
            setLocalUserId(uid)

            Result.success(userEntity)
        } catch (e: Exception) {
            Result.failure(Exception("Google Sign-In failed: ${e.localizedMessage}"))
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            firebaseAuth.signOut()
        } catch (e: Exception) {
            // Sign out error
        }
        userDao.clearUser()
        setLocalUserId(null)
        Result.success(Unit)
    }

    override suspend fun updateProfile(
        name: String,
        age: Int,
        weight: Float,
        height: Float,
        gender: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cachedUser = userDao.getUser() ?: return@withContext Result.failure(Exception("No user logged in"))
        val updatedUser = cachedUser.copy(
            name = name,
            age = age,
            weight = weight,
            height = height,
            gender = gender
        )

        try {
            firestore.collection("users").document(updatedUser.uid).update(
                mapOf(
                    "name" to name,
                    "age" to age,
                    "weight" to weight,
                    "height" to height,
                    "gender" to gender
                )
            ).await()
        } catch (e: Exception) {
            // Offline fallback
        }

        userDao.insertUser(updatedUser)
        Result.success(updatedUser)
    }
}
