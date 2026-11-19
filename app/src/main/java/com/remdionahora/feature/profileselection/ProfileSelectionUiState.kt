package com.remdionahora.feature.profileselection

import com.remdionahora.core.demo.domain.DemoProfile

data class ProfileSelectionUiState(
    val isLoading: Boolean = true,
    val selectedProfile: DemoProfile? = null,
    val availableProfiles: List<DemoProfile> = DemoProfile.entries,
    val forceFailure: Boolean = false,
    val latencyMillis: Long = 250L,
)
