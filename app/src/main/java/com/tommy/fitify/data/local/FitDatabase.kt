package com.tommy.fitify.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tommy.fitify.data.local.dao.ActivityDao
import com.tommy.fitify.data.local.dao.BadgeDao
import com.tommy.fitify.data.local.dao.ChallengeDao
import com.tommy.fitify.data.local.dao.UserDao
import com.tommy.fitify.data.local.entities.ActivityEntity
import com.tommy.fitify.data.local.entities.BadgeEntity
import com.tommy.fitify.data.local.entities.ChallengeEntity
import com.tommy.fitify.data.local.entities.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ActivityEntity::class,
        ChallengeEntity::class,
        BadgeEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FitDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun activityDao(): ActivityDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun badgeDao(): BadgeDao
}
