package com.remdionahora.core.medication.data.mock

import com.remdionahora.core.demo.DemoNetworkSimulator
import com.remdionahora.core.medication.data.MedicationDataSource
import com.remdionahora.core.medication.data.dto.DoseEventDto
import com.remdionahora.core.medication.data.dto.ListMedicationsResponseDto
import com.remdionahora.core.medication.data.dto.MedicationDto
import com.remdionahora.core.medication.domain.MedicationError
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockMedicationApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : MedicationDataSource {
    private val stock = ConcurrentHashMap<String, Int>().apply {
        MedicationSeed.medications.forEach { put(it.id, it.remainingDoses) }
    }
    private val lastTaken = ConcurrentHashMap<String, String>()
    private val events = mutableListOf<DoseEventDto>()

    override suspend fun listMedications(): ListMedicationsResponseDto =
        networkSimulator.run {
            ListMedicationsResponseDto(medications = currentMedications())
        }

    override suspend fun getMedication(medicationId: String): MedicationDto =
        networkSimulator.run {
            currentMedications().firstOrNull { it.id == medicationId }
                ?: throw MedicationError.NotFound()
        }

    override suspend fun markDoseTaken(medicationId: String): MedicationDto =
        networkSimulator.run {
            val current = currentMedications().firstOrNull { it.id == medicationId }
                ?: throw MedicationError.NotFound()
            val remaining = stock[medicationId] ?: current.remainingDoses
            if (remaining <= 0) throw MedicationError.OutOfStock()
            stock[medicationId] = remaining - 1
            lastTaken[medicationId] = DEMO_LAST_TAKEN_LABEL
            events.add(0, DoseEventDto(medicationId, current.name, DEMO_LAST_TAKEN_LABEL))
            current.copy(
                remainingDoses = remaining - 1,
                lastTakenLabel = DEMO_LAST_TAKEN_LABEL,
            )
        }

    override suspend fun refillStock(medicationId: String): MedicationDto =
        networkSimulator.run {
            val seed = MedicationSeed.medications.firstOrNull { it.id == medicationId }
                ?: throw MedicationError.NotFound()
            stock[medicationId] = seed.remainingDoses
            seed.copy(lastTakenLabel = lastTaken[medicationId])
        }

    override suspend fun skipDose(medicationId: String): MedicationDto =
        networkSimulator.run {
            val current = currentMedications().firstOrNull { it.id == medicationId }
                ?: throw MedicationError.NotFound()
            lastTaken[medicationId] = DEMO_SKIPPED_LABEL
            events.add(0, DoseEventDto(medicationId, current.name, DEMO_SKIPPED_LABEL))
            current.copy(lastTakenLabel = DEMO_SKIPPED_LABEL)
        }

    override suspend fun listDoseEvents(): List<DoseEventDto> =
        networkSimulator.run { events.toList() }

    override suspend fun clearDoseEvents() {
        networkSimulator.run { events.clear() }
    }

    fun resetStock() {
        stock.clear()
        lastTaken.clear()
        events.clear()
        MedicationSeed.medications.forEach { stock[it.id] = it.remainingDoses }
    }

    private fun currentMedications(): List<MedicationDto> =
        MedicationSeed.medications.map { seed ->
            seed.copy(
                remainingDoses = stock[seed.id] ?: seed.remainingDoses,
                lastTakenLabel = lastTaken[seed.id],
            )
        }

    companion object {
        const val DEMO_LAST_TAKEN_LABEL = "Agora (demo)"
        const val DEMO_SKIPPED_LABEL = "Adiada (demo)"
    }
}
