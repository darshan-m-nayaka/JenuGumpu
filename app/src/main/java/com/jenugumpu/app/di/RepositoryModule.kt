package com.jenugumpu.app.di

import com.jenugumpu.app.data.repository.*
import com.jenugumpu.app.domain.repository.*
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
    abstract fun bindHarvestRepository(impl: HarvestRepositoryImpl): HarvestRepository

    @Binds
    @Singleton
    abstract fun bindBatchRepository(impl: BatchRepositoryImpl): BatchRepository

    @Binds
    @Singleton
    abstract fun bindMemberRepository(impl: MemberRepositoryImpl): MemberRepository

    @Binds
    @Singleton
    abstract fun bindPriceRepository(impl: PriceRepositoryImpl): PriceRepository

    @Binds
    @Singleton
    abstract fun bindGradingRepository(impl: GradingRepositoryImpl): GradingRepository

    @Binds
    @Singleton
    abstract fun bindProfitRepository(impl: ProfitRepositoryImpl): ProfitRepository
}
