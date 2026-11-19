package com.remdionahora.core.caregiver.fakes

import com.remdionahora.core.caregiver.domain.CaregiverRepository
import com.remdionahora.core.caregiver.domain.DependentSummary

class FakeCaregiverRepository(
    private val result: Result<List<DependentSummary>> = Result.success(emptyList()),
) : CaregiverRepository {
    override suspend fun listDependents() = result
}
