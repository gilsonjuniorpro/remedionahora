package com.remdionahora.feature.about

import com.google.common.truth.Truth.assertThat
import com.remdionahora.BuildConfig
import org.junit.Test

class AboutDemoVersionTest {
    @Test
    fun buildConfig_exposesNonBlankVersionName() {
        assertThat(BuildConfig.VERSION_NAME).isNotEmpty()
    }
}
