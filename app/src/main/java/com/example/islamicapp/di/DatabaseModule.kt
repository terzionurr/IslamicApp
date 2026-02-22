package com.example.islamicapp.di

import android.content.Context
import com.example.islamicapp.data.local.database.IslamicDatabase
import com.example.islamicapp.data.local.dao.ReligiousEventDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob())
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        scope: CoroutineScope
    ): IslamicDatabase {
        return IslamicDatabase.getDatabase(context, scope)
    }

    @Provides
    fun provideReligiousEventDao(database: IslamicDatabase): ReligiousEventDao {
        return database.religiousEventDao()
    }
}
