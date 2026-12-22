import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask.FailureLevel

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
}

kotlin {
    jvmToolchain(25)
}

version = "271.0.0"

sourceSets {
    main {
        // The lexers, the parsers, the PSI and the icon class generated from src/main/grammar and the icons.
        java.srcDir("src/main/gen")
        kotlin.srcDir("src/main/gen")
    }
}

// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    implementation(libs.gauge.java) {
        // The IDE provides these libraries.
        exclude(group = "org.assertj", module = "assertj-core")
        exclude(group = "com.google.guava", module = "guava")
        exclude(group = "commons-io", module = "commons-io")
        exclude(group = "com.google.protobuf", module = "protobuf-java")
        exclude(group = "io.grpc", module = "grpc-netty-shaded")
        exclude(group = "io.grpc", module = "grpc-protobuf")
        exclude(group = "io.grpc", module = "grpc-stub")
        exclude(group = "javax.annotation", module = "javax.annotation-api")
    }

    // The platform test framework needs JUnit 4 on the classpath.
    testImplementation(libs.junit)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        intellijIdea("2026.3.1")
        testFramework(TestFrameworkType.Platform)
        testFramework(TestFrameworkType.JUnit5)

        bundledPlugin("com.intellij.java")
        bundledPlugin("com.intellij.modules.json")
        bundledPlugin("com.intellij.properties")
        bundledPlugin("com.intellij.platform.testRunner")
        bundledPlugin("org.jetbrains.idea.maven")
        bundledPlugin("com.intellij.gradle")
    }
}

intellijPlatform {
    // The *.form files keep the GUI Designer layout. The layout code is already generated into the Java sources.
    instrumentCode = false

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
