package com.remdionahora.core.caregiver.data.mock

import com.remdionahora.core.caregiver.data.dto.DependentDto

object CaregiverSeed {
    val dependents = listOf(
        DependentDto("dep_maria", "Maria Souza", "Mãe", 2),
        DependentDto("dep_joao", "João Souza", "Pai", 0),
        DependentDto("dep_ana", "Ana Lima", "Avó", 1),
    )
}
