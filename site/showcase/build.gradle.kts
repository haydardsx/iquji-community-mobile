plugins {
    alias(libs.plugins.jetbrainsKotlinMultiplatform)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.jetbrainsKotlinComposePluginCompose)
}

plugins.withType<org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsPlugin> {
    extensions.configure<org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsEnvSpec> {
        download.set(false)
    }
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
kotlin {
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "showcase.js"
                sourceMaps = false
            }
        }
        binaries.executable()
    }
    sourceSets {
        commonMain {
            kotlin.srcDir("../../modules/ui/shape/src/commonMain/kotlin")
            kotlin.srcDir("../../modules/ui/blur/src/commonMain/kotlin")
            kotlin.srcDir("../../modules/ui/glass/src/commonMain/kotlin")
            kotlin.srcDir("../../modules/ui/theme/src/commonMain/kotlin")
            kotlin.srcDir("../../modules/ui/core/src/commonMain/kotlin")
            kotlin.srcDir("../../modules/ui/widgets/src/commonMain/kotlin")
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.ui)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
    }
}
