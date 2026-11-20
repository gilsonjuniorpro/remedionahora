package com.remdionahora.core.caregiver.data.mock

import com.remdionahora.core.caregiver.data.CaregiverDataSource
import com.remdionahora.core.caregiver.data.dto.DependentDto
import com.remdionahora.core.caregiver.data.dto.ListDependentsResponseDto
import com.remdionahora.core.caregiver.domain.CaregiverError
import com.remdionahora.core.demo.DemoNetworkSimulator
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockCaregiverApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : CaregiverDataSource {
    private val pending = ConcurrentHashMap<String, Int>().apply {
        CaregiverSeed.dependents.forEach { put(it.id, it.pendingDoses) }
    }
    private val notes = ConcurrentHashMap<String, String>().apply {
        CaregiverSeed.dependents.forEach { put(it.id, it.note) }
    }

    override suspend fun listDependents(): ListDependentsResponseDto =
        networkSimulator.run {
            ListDependentsResponseDto(dependents = currentDependents())
        }

    override suspend fun getDependent(dependentId: String): DependentDto =
        networkSimulator.run {
            currentDependents().firstOrNull { it.id == dependentId }
                ?: throw CaregiverError.NotFound()
        }

    override suspend fun confirmRemoteDose(dependentId: String): DependentDto =
        networkSimulator.run {
            val current = currentDependents().firstOrNull { it.id == dependentId }
                ?: throw CaregiverError.NotFound()
            val remaining = pending[dependentId] ?: current.pendingDoses
            if (remaining <= 0) throw CaregiverError.NoPendingDoses()
            pending[dependentId] = remaining - 1
            current.copy(pendingDoses = remaining - 1)
        }

    override suspend fun confirmAllPendingDoses(): ListDependentsResponseDto =
        networkSimulator.run {
            pending.keys.forEach { pending[it] = 0 }
            ListDependentsResponseDto(dependents = currentDependents())
        }

    override suspend fun updateNote(dependentId: String, note: String): DependentDto =
        networkSimulator.run {
            val current = currentDependents().firstOrNull { it.id == dependentId }
                ?: throw CaregiverError.NotFound()
            notes[dependentId] = note
            current.copy(note = note)
        }

    override suspend fun clearAllNotes(): ListDependentsResponseDto =
        networkSimulator.run {
            notes.keys.forEach { notes[it] = "" }
            ListDependentsResponseDto(dependents = currentDependents())
        }

    fun resetPendingDoses() {
        pending.clear()
        notes.clear()
        CaregiverSeed.dependents.forEach {
            pending[it.id] = it.pendingDoses
            notes[it.id] = it.note
        }
    }

    private fun currentDependents(): List<DependentDto> =
        CaregiverSeed.dependents.map { seed ->
            seed.copy(
                pendingDoses = pending[seed.id] ?: seed.pendingDoses,
                note = notes[seed.id] ?: seed.note,
            )
        }
}
