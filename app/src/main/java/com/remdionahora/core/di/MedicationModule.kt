package com.remdionahora.core.di

import com.remdionahora.core.medication.data.MedicationDataSource
import com.remdionahora.core.medication.data.MedicationRepositoryImpl
import com.remdionahora.core.medication.data.mock.MockMedicationApi
import com.remdionahora.core.medication.domain.MedicationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MedicationBindingsModule {
    @Binds
    @Singleton
    abstract fun bindMedicationDataSource(impl: MockMedicationApi): MedicationDataSource

    @Binds
    @Singleton
    abstract fun bindMedicationRepository(impl: MedicationRepositoryImpl): MedicationRepository
}
