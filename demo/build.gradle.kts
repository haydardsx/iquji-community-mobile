plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinComposePluginCompose)
}

val demoVersion = providers.gradleProperty("releaseVersion").orElse(libs.versions.mobile)
val demoVersionCode = providers.gradleProperty("releaseVersionCode")
val requireDemoSigning = providers.gradleProperty("requireDemoSigning")
    .map(String::toBooleanStrict).orElse(false)
val demoKeystore = providers.environmentVariable("ANDROID_KEYSTORE_PATH")
val demoStorePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD")
val demoKeyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS")
val demoKeyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD")
val hasDemoSigning = listOf(demoKeystore, demoStorePassword, demoKeyAlias, demoKeyPassword)
    .all { it.isPresent }
val hasPartialDemoSigning = listOf(demoKeystore, demoStorePassword, demoKeyAlias, demoKeyPassword)
    .any { it.isPresent }
check(!hasPartialDemoSigning || hasDemoSigning) { "All Android signing variables are required" }
if (requireDemoSigning.get()) {
    check(hasDemoSigning) { "Android signing variables are required for a signed release" }
    check(demoVersionCode.isPresent) { "releaseVersionCode is required for a signed release" }
}

android {
    namespace = "com.iquji.mobile.community.demo"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.iquji.mobile.community.demo"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = demoVersionCode.map(String::toInt).orElse(1).get().also {
            require(it in 1..2100000000) { "releaseVersionCode must be between 1 and 2100000000" }
        }
        versionName = demoVersion.get()
    }

    if (hasDemoSigning) {
        signingConfigs {
            create("release") {
                storeFile = file(demoKeystore.get())
                storePassword = demoStorePassword.get()
                keyAlias = demoKeyAlias.get()
                keyPassword = demoKeyPassword.get()
            }
        }
        buildTypes.named("release") {
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":demo:shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
}
