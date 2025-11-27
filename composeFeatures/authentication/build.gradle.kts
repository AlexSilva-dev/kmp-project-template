
plugins {
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.serialization)
}

group = "com.example.template.features.authentication"
version = "unspecified"


kotlin {
    androidTarget()
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    jvm("desktop")
    wasmJs {
        browser()
    }

    sourceSets {

        androidMain.dependencies {
            implementation(libs.android.androidx.credentials)
            implementation(libs.android.androidx.credentials.play.services.auth)
            implementation(libs.android.google.libraries.identity.googleid)
        }

        commonMain.dependencies {
            implementation(libs.compose.supabase.auth)
            implementation(libs.composeapp.common.icons.tlaster.eva)
            implementation(libs.composeapp.common.icons.extended)
            implementation(libs.core.multiplatform.settings)
            implementation(libs.core.multiplatform.settings.serialization)
            implementation(libs.core.ktor.client.logging)
            implementation(libs.core.ktor.client.serialization)
            implementation(libs.core.ktor.client.content.negotiation)
            implementation(libs.core.ktor.serialization.kotlinx.json)
            implementation(libs.core.ktor.client)
            implementation(libs.core.kotlinx.coroutines)

            implementation(projects.composeCore.data)
            implementation(projects.composeCore.network)
            implementation(projects.composeCore.navigation)
            implementation(projects.composeCore.ui)
            implementation(projects.shared)
            implementation(libs.composeapp.common.androidx.navigation)
            implementation(libs.composeapp.common.koin)
            implementation(libs.composeapp.common.koin.viewmodel)
            implementation(libs.composeapp.common.koin.viewmodel.navigation)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.composeapp.common.window)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
        }

        val desktopMain by getting
        desktopMain.dependencies {
            implementation(libs.core.ktor.client.content.negotiation)
            implementation(libs.core.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.serverCore)
            implementation(libs.ktor.serverNetty)
            implementation(libs.cio.ktor.client)
        }
    }
}

android {
    namespace = "com.example.template.authentication"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

