@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.gradle.kotlin.dsl.implementation
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig

plugins {
    alias(libs.plugins.darwin.kotlinCocoapods)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.serialization)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

        iosX64()
        iosArm64()
        iosSimulatorArm64()

    /**
     * Este bloco serve como um contêiner para as propriedades que o sistema de build usa para interagir com o CocoaPods,
     * garantindo que as dependências do iOS sejam resolvidas e linkadas corretamente no seu aplicativo
     * [documentação](https://www.jetbrains.com/help/kotlin-multiplatform-dev/multiplatform-cocoapods-overview.html)
     * [artigo que ajudou](https://medium.com/@harshal.chaudhari3131/integrate-cocoapod-libraries-in-compose-kmm-multiplatform-891e53d158a2)
     */
    cocoapods {
        /**
         * `homepage` especifica a URL da página inicial do projeto CocoaPods.
         * Serve para fornecer uma referência rápida sobre onde encontrar mais informações sobre o projeto.
         */
        homepage = "My Homepage"

        /**
         * `summary` oferece uma breve descrição do propósito da biblioteca ou projeto.
         * É exibido em listagens do CocoaPods e ajuda os usuários a entenderem rapidamente a funcionalidade.
         */
        summary = "My Description"

        /**
         * `version` define a versão atual do Pod.
         * Essencial para controle de versionamento e para que os usuários possam especificar a versão desejada para inclusão.
         */
        version = "2.0"

        /**
         * `ios.deploymentTarget` especifica a versão mínima do iOS que o Pod suporta.
         * Garante compatibilidade e evita problemas de execução em dispositivos com versões mais antigas do sistema operacional.
         */
        ios.deploymentTarget = "16.6"

        /**
         * `podfile` aponta para o arquivo `Podfile` do projeto iOS.
         * Necessário para que o CocoaPods saiba onde gerenciar as dependências da aplicação iOS.
         */
        podfile = project.file("../iosApp/Podfile")

        /**
         * `name` define o nome do Pod.
         * É o identificador único da biblioteca dentro do ecossistema CocoaPods.
         */
        name = "Template"

        framework {
            baseName = "ComposeApp"
            compilerOptions.optIn.add("-Xbinary=bundleId=com.example.template")
            isStatic = false
        }

        pod("GoogleSignIn") {
            version = "=9.0.0"
        }


        // Maps custom Xcode configuration to NativeBuildType
        xcodeConfigurationToNativeBuildType["CUSTOM_DEBUG"] = NativeBuildType.DEBUG
        xcodeConfigurationToNativeBuildType["CUSTOM_RELEASE"] = NativeBuildType.RELEASE

    }

    jvm("desktop")

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        // moduleName = "composeApp"
        browser {
            val rootDirPath = project.rootDir.path
            val projectDirPath = project.projectDir.path
            commonWebpackConfig {
                outputFileName = "composeApp.js"
                devServer = (devServer ?: KotlinWebpackConfig.DevServer()).apply {
                    static = (static ?: mutableListOf()).apply {
                        // Serve sources to debug inside browser
                        add(rootDirPath)
                        add(projectDirPath)
                    }
                }
            }
        }
        binaries.executable()
    }

    sourceSets {
        val desktopMain by getting

        androidMain.dependencies {
            implementation(libs.android.koin)
            implementation(libs.android.ktor.client.okhttp)
            implementation(libs.core.kotlinx.coroutines.android)
            implementation(libs.android.androidx.credentials)
            implementation(libs.android.androidx.credentials.play.services.auth)
            implementation(libs.android.google.libraries.identity.googleid)
            implementation(compose.preview)
            implementation(libs.android.koin)
            implementation(libs.androidx.activity.compose)
        }

        commonMain.dependencies {
            implementation(project(":composeFeatures:quiz"))
            implementation(project(":composeFeatures:authentication"))
            implementation(project(":composeCore:data"))
            implementation(project(":composeCore:settings"))
            implementation(project(":composeCore:network"))
            implementation(project(":composeCore:navigation"))
            implementation(project(":composeCore:ui"))

            // implementation(libs.compose.supabase.auth)
            implementation(libs.composeapp.common.ktor.client.auth)
            implementation(libs.core.kotlinx.datetime)
            implementation(libs.core.ktor.client.logging)
            implementation(libs.core.ktor.client.serialization)
            implementation(libs.core.ktor.client.content.negotiation)
            implementation(libs.core.ktor.serialization.kotlinx.json)
            implementation(libs.core.ktor.client)
            implementation(libs.core.kotlinx.coroutines)
            implementation(libs.core.multiplatform.settings)
            implementation(libs.core.multiplatform.settings.serialization)
            implementation(libs.core.kotlinx.datetime)
            implementation(libs.composeapp.common.icons.tlaster.eva)
            implementation(libs.composeapp.common.icons.extended)


//            implementation(libs.composeapp.common.icons.tlaster.eva)
            implementation(libs.composeapp.common.androidx.navigation)
            implementation(libs.composeapp.common.koin)
            implementation(libs.composeapp.common.koin.viewmodel)
            implementation(libs.composeapp.common.koin.viewmodel.navigation)
            implementation(libs.composeapp.common.window)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(projects.shared)


        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        desktopMain.dependencies {
            implementation(libs.ktor.serverCore)
            implementation(libs.ktor.serverNetty)
            implementation(libs.cio.ktor.client)
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
        }

        iosMain.dependencies {
            implementation(libs.darwin.ktor.client)
        }

        wasmJsMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-browser:0.3")
            implementation(libs.wasmjs.ktor.client)
        }
    }
}
android {
    namespace = "com.example.template"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.example.template"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}
val envShared = gradleLocalProperties(
    projectRootDir = rootDir,
    providers = providers
)

/**
 * Configuração do DeepLink no IOS
 */
val macExtraPlistKeys: String
    get() = """
    """
compose.desktop {

    application {
        mainClass = "com.example.template.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.template"
            packageVersion = "1.0.0"

            windows {
                menu = true
            }

            macOS {
                bundleID = "com.example.template"
                infoPlist {
                    extraKeysRawXml = macExtraPlistKeys
                }
            }
        }
    }
}
