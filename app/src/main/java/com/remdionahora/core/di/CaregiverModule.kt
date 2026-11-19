package com.remdionahora.core.di

import com.remdionahora.core.caregiver.data.CaregiverDataSource
import com.remdionahora.core.caregiver.data.CaregiverRepositoryImpl
import com.remdionahora.core.caregiver.data.mock.MockCaregiverApi
import com.remdionahora.core.caregiver.domain.CaregiverRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CaregiverBindingsModule {
    @Binds
    @Singleton
    abstract fun bindCaregiverDataSource(impl: MockCaregiverApi): CaregiverDataSource

    @Binds
    @Singleton
    abstract fun bindCaregiverRepository(impl: CaregiverRepositoryImpl): CaregiverRepository
}
