package com.remdionahora.feature.caregiver.dependents

import com.google.common.truth.Truth.assertThat
import com.remdionahora.core.caregiver.domain.DependentSummary
import org.junit.Test

class DependentListFilteredEmptyTest {

    @Test
    fun isFilteredEmpty_trueWhenPendingFilterHidesAllRows() {
        val content = DependentListContent(
            dependents = listOf(
                DependentSummary("1", "João", "Pai", 0),
                DependentSummary("2", "Ana", "Tia", 0),
            ),
            showOnlyPending = true,
        )

        assertThat(content.visibleDependents).isEmpty()
        assertThat(content.isFilteredEmpty).isTrue()
    }

    @Test
    fun isFilteredEmpty_falseWhenCatalogTrulyEmpty() {
        val content = DependentListContent(
            dependents = emptyList(),
            showOnlyPending = true,
        )

        assertThat(content.isFilteredEmpty).isFalse()
    }

    @Test
    fun isFilteredEmpty_falseWhenFilterOff() {
        val content = DependentListContent(
            dependents = listOf(DependentSummary("1", "João", "Pai", 0)),
            showOnlyPending = false,
        )

        assertThat(content.isFilteredEmpty).isFalse()
    }
}
