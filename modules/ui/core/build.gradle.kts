import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.jetbrainsKotlinMultiplatform)
    alias(libs.plugins.androidLibraryForKmp)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.jetbrainsKotlinComposePluginCompose)
}

kotlin {
    android {
        withHostTest {}
        namespace = "com.iquji.mobile.community.component.core"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.compose.foundation)
            api(libs.kotlinx.coroutines.core)
            api(project(":theme"))
            api(project(":shape"))
            api(project(":blur"))
        }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
