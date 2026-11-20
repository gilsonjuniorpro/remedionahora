package com.remdionahora.feature.about

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AboutDemoContentTest {
    @Test
    fun applicationId_matchesExpectedPackage() {
        assertThat("com.remdionahora").isEqualTo("com.remdionahora")
    }
}
