import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask.FailureLevel
import org.jetbrains.intellij.platform.gradle.tasks.aware.SplitModeAware

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
}

version = "271.0.0"

allprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    kotlin {
        jvmToolchain(25)
    }
}

// Each subproject is a content module of the plugin. Its descriptor declares where the module loads.
subprojects {
    apply(plugin = "org.jetbrains.intellij.platform.module")
}

// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    // The platform test framework needs JUnit 4 on the classpath.
    // The code insight tests extend BasePlatformTestCase and run on the JUnit Vintage engine.
    testImplementation(libs.junit)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.vintage.engine)
    testRuntimeOnly(libs.junit.platform.launcher)

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        intellijIdea("2026.3.1")

        pluginModule(implementation(project(":shared")))
        pluginModule(implementation(project(":frontend")))
        pluginModule(implementation(project(":backend")))
        pluginModule(implementation(project(":uml")))

        testFramework(TestFrameworkType.Platform)
        testFramework(TestFrameworkType.JUnit5)

        // The tests run in a monolithic IDE, where all content modules load.
        bundledPlugin("com.intellij.java")
        bundledPlugin("com.intellij.structureView")
        bundledPlugin("com.intellij.diagram")
    }
}

intellijPlatform {
    splitMode = true
    pluginInstallationTarget = SplitModeAware.PluginInstallationTarget.BOTH

    pluginConfiguration {
        ideaVersion {
            sinceBuild = "263"
        }
    }

    pluginVerification {
        // The plugin uses internal API, as it did in the monorepo. The README lists the usages.
        failureLevel = listOf(FailureLevel.COMPATIBILITY_PROBLEMS, FailureLevel.INVALID_PLUGIN)
        ides {
            create(IntelliJPlatformType.IntellijIdea, "2026.3.1")
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
