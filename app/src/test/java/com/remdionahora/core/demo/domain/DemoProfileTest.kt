package com.remdionahora.core.demo.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DemoProfileTest {

    @Test
    fun fromStorageKey_mapsKnownKeys() {
        assertThat(DemoProfile.fromStorageKey("patient")).isEqualTo(DemoProfile.PATIENT)
        assertThat(DemoProfile.fromStorageKey("caregiver")).isEqualTo(DemoProfile.CAREGIVER)
    }

    @Test
    fun fromStorageKey_returnsNullForUnknownOrMissingKeys() {
        assertThat(DemoProfile.fromStorageKey(null)).isNull()
        assertThat(DemoProfile.fromStorageKey("")).isNull()
        assertThat(DemoProfile.fromStorageKey("admin")).isNull()
    }

    @Test
    fun storageKeys_areStableForDemoPersistence() {
        assertThat(DemoProfile.PATIENT.storageKey).isEqualTo("patient")
        assertThat(DemoProfile.CAREGIVER.storageKey).isEqualTo("caregiver")
    }
}
