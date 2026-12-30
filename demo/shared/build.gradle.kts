import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.jetbrainsKotlinMultiplatform)
    alias(libs.plugins.androidLibraryForKmp)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.jetbrainsKotlinComposePluginCompose)
}

val demoVersion = providers.gradleProperty("releaseVersion").orElse(libs.versions.mobile)
val demoVersionCode = providers.gradleProperty("releaseVersionCode").orElse("1")
val minimumIosVersion = libs.versions.ios.minSdk.get()

kotlin {
    android {
        namespace = "com.iquji.mobile.community.demo.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.compilerOptions.freeCompilerArgs.add("-Xoverride-konan-properties=minVersion.ios=$minimumIosVersion")
        target.binaries.framework {
            baseName = "IqujiUiDemo"
            isStatic = true
            binaryOption("bundleShortVersionString", demoVersion.get())
            binaryOption("bundleVersion", demoVersionCode.get())
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.kotlinx.coroutines.core)
            implementation(project(":shape"))
            implementation(project(":blur"))
            implementation(project(":glass"))
            implementation(project(":theme"))
            implementation(project(":core"))
            implementation(project(":iquji-community-mobile-component"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
