@file:OptIn(ExperimentalWasmDsl::class)

import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import com.codingfeline.buildkonfig.compiler.FieldSpec
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.serialization)
    alias(libs.plugins.buildKonfig)
}

group = "com.example.template.core"
version = "1.0v"
compose.resources.publicResClass = true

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
        val desktopMain by getting

        commonMain.dependencies {
            implementation(project(":composeCore:data"))
            implementation(libs.core.ktor.client.serialization)
            implementation(libs.core.ktor.client.content.negotiation)
            implementation(libs.core.ktor.serialization.kotlinx.json)
            implementation(compose.runtime)
            implementation(libs.composeapp.common.koin)
        }

        commonTest {

        }

        androidMain.dependencies {

        }

        iosMain.dependencies {

        }

        desktopMain.dependencies {

        }

        wasmJsMain.dependencies {

        }
    }
}

android {
    namespace = "com.example.template.settings"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

buildkonfig {
    packageName = "com.example.template.settings"

    val envShared = gradleLocalProperties(
        projectRootDir = rootDir,
        providers = providers
    )

    defaultConfigs {

        buildConfigField(
            type = FieldSpec.Type.STRING,
            name = "SERVER_PORT",
            value = envShared.getProperty("dev.server.port")
        )

        buildConfigField(
            type = FieldSpec.Type.STRING,
            name = "SERVER_HOST",
            value = envShared.getProperty("dev.server.host")
        )

        buildConfigField(
            type = FieldSpec.Type.STRING,
            name = "SERVER_PROTOCOL",
            value = envShared.getProperty("dev.server.protocol")
        )

        buildConfigField(
            type = FieldSpec.Type.STRING,
            name = "DEEPLINK_BASEPATH",
            value = envShared.getProperty("deeplink.basepath")
        )

        buildConfigField(
            type = FieldSpec.Type.STRING,
            name = "GOOGLE_AUTH_CLIENT_ID",
            value = envShared.getProperty("auth.google.clientid.android")
        )

        buildConfigField(
            type = FieldSpec.Type.STRING,
            name = "SUPABASE_URL",
            value = envShared.getProperty("supabase.url")
        )

        buildConfigField(
            type = FieldSpec.Type.STRING,
            name = "SUPABASE_KEY",
            value = envShared.getProperty("supabase.key")
        )
    }

    targetConfigs {
        create("android") {
            buildConfigField(
                type = FieldSpec.Type.STRING,
                name = "SERVER_HOST",
                value = "10.0.2.2"
            )

            buildConfigField(
                type = FieldSpec.Type.STRING,
                name = "SUPABASE_URL",
                value = envShared.getProperty("android.supabase.url")
            )
        }

        create("ios") {
            buildConfigField(
                type = FieldSpec.Type.STRING,
                name = "SERVER_PORT",
                value = envShared.getProperty("dev.server.port")
            )

            buildConfigField(
                type = FieldSpec.Type.STRING,
                name = "SERVER_HOST",
                value = envShared.getProperty("dev.server.host")
            )
        }

        create("jvm") {

        }

        create("release") {

            buildConfigField(
                type = FieldSpec.Type.STRING,
                name = "SERVER_PORT",
                value = envShared.getProperty("server.port")
            )

            buildConfigField(
                type = FieldSpec.Type.STRING,
                name = "SERVER_HOST",
                value = envShared.getProperty("server.host")
            )

            buildConfigField(
                type = FieldSpec.Type.STRING,
                name = "SERVER_PROTOCOL",
                value = envShared.getProperty("server.protocol")
            )
        }
    }
}
