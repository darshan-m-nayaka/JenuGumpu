package com.jenugumpu.app.di

import android.content.Context
import androidx.room.Room
import com.jenugumpu.app.data.local.JenuGumpuDatabase
import com.jenugumpu.app.data.local.dao.*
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
    fun provideDatabase(@ApplicationContext context: Context): JenuGumpuDatabase {
        return Room.databaseBuilder(
            context,
            JenuGumpuDatabase::class.java,
            JenuGumpuDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideHarvestDao(db: JenuGumpuDatabase): HarvestDao = db.harvestDao()

    @Provides
    fun provideBatchDao(db: JenuGumpuDatabase): BatchDao = db.batchDao()

    @Provides
    fun provideMemberDao(db: JenuGumpuDatabase): MemberDao = db.memberDao()

    @Provides
    fun providePriceDao(db: JenuGumpuDatabase): PriceDao = db.priceDao()

    @Provides
    fun provideProfitDao(db: JenuGumpuDatabase): ProfitDao = db.profitDao()
}
