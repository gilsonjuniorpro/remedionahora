package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListSortTest {
    private val content = DependentListContent(
        dependents = listOf(
            DependentSummary("1", "Ana", "Filha", 1),
            DependentSummary("2", "Bruno", "Filho", 5),
            DependentSummary("3", "Carla", "Mãe", 3),
        ),
    )

    @Test
    fun pendingDesc_ordersByMostPendingFirst() {
        val sorted = content.copy(sortOrder = DependentSortOrder.PENDING_DESC).visibleDependents
        assertThat(sorted.map { it.id }).containsExactly("2", "3", "1").inOrder()
    }

    @Test
    fun pendingAsc_ordersByLeastPendingFirst() {
        val sorted = content.copy(sortOrder = DependentSortOrder.PENDING_ASC).visibleDependents
        assertThat(sorted.map { it.id }).containsExactly("1", "3", "2").inOrder()
    }
}
