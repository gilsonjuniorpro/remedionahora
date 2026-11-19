package com.remdionahora.core.demo.domain

import kotlinx.coroutines.flow.Flow

interface DemoSessionRepository {
    val activeProfile: Flow<DemoProfile?>
    suspend fun selectProfile(profile: DemoProfile)
    suspend fun clearProfile()
    suspend fun resetDemo()
}
