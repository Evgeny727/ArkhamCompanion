package com.arkhamcompanion.di

import com.arkhamcompanion.domain.repository.AnalyticsRepository
import com.arkhamcompanion.domain.repository.CardsRepository
import com.arkhamcompanion.domain.repository.DecksRepository
import com.arkhamcompanion.domain.repository.MetaRepository
import com.arkhamcompanion.domain.usecase.GetDeckbuildingPacksFlowUseCase
import com.arkhamcompanion.domain.usecase.GetResolvedDeckByIdFlowUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    @Singleton
    fun provideGetResolvedDeckByIdFlowUseCase(
        decksRepository: DecksRepository,
        cardsRepository: CardsRepository,
        analyticsRepository: AnalyticsRepository
    ): GetResolvedDeckByIdFlowUseCase = GetResolvedDeckByIdFlowUseCase(
        decksRepository,
        cardsRepository,
        analyticsRepository
    )

    @Provides
    @Singleton
    fun provideGetDeckbuildingPacksFlowUseCase(
        metaRepository: MetaRepository
    ): GetDeckbuildingPacksFlowUseCase = GetDeckbuildingPacksFlowUseCase(
        metaRepository
    )
}