package com.metagridrpt.savmoney

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Project

val ktlintVersion = "1.0.1"

internal fun Project.configureSpotless(extension: SpotlessExtension) = extension.apply {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**/*.kt")
        ktlint(ktlintVersion).editorConfigOverride(
            mapOf("android" to "true"),
        )
    }

    format("kts") {
        target("**/*.kts")
        targetExclude("**/build/**/*.kts")
    }

    format("xml") {
        target("**/*.xml")
        targetExclude("**/build/**/*.xml")
    }
}
