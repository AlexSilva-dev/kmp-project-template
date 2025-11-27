rootProject.name = "template"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":composeApp")
include(":server")
include(":shared")
include("composeFeatures")
include("composeFeatures")
include("composeFeatures:login")
include("composeCore:ui")
include("composeFeatures:authentication")
include("composeFeatures:authentication:desktopMain")
include("composeCore:data")
include("composeCore:network")
include("composeCore:navigation")
include("composeCore:setting")
include("composeCore:settings")
include("composeCore:auth-api")
include("composeFeatures:quiz")
include("composeFeatures:user")
include("serverCore:database")
include("serverFeatures:authentication")
include("serverFeatures:quiz")
include("serverFeatures:ai")
include("serverCore:utils")
include("serverCore:settings")