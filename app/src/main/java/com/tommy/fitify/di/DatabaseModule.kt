package com.tommy.fitify.di

import android.content.Context
import androidx.room.Room
import com.tommy.fitify.data.local.FitDatabase
import com.tommy.fitify.data.local.dao.ActivityDao
import com.tommy.fitify.data.local.dao.BadgeDao
import com.tommy.fitify.data.local.dao.ChallengeDao
import com.tommy.fitify.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): FitDatabase {
        return Room.databaseBuilder(
            context,
            FitDatabase::class.java,
            "fittrack_database"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideUserDao(db: FitDatabase): UserDao = db.userDao()

    @Provides
    fun provideActivityDao(db: FitDatabase): ActivityDao = db.activityDao()

    @Provides
    fun provideChallengeDao(db: FitDatabase): ChallengeDao = db.challengeDao()

    @Provides
    fun provideBadgeDao(db: FitDatabase): BadgeDao = db.badgeDao()
}
