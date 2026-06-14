package com.tommy.fitify.di

import com.tommy.fitify.data.repository.ActivityRepository
import com.tommy.fitify.data.repository.ActivityRepositoryImpl
import com.tommy.fitify.data.repository.AuthRepository
import com.tommy.fitify.data.repository.AuthRepositoryImpl
import com.tommy.fitify.data.repository.ChallengeRepository
import com.tommy.fitify.data.repository.ChallengeRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindActivityRepository(
        impl: ActivityRepositoryImpl
    ): ActivityRepository

    @Binds
    @Singleton
    abstract fun bindChallengeRepository(
        impl: ChallengeRepositoryImpl
    ): ChallengeRepository
}
