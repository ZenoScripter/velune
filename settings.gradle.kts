pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "com.spotify.ruler") {
                useModule("com.spotify.ruler:ruler-gradle-plugin:${requested.version ?: "2.0.0-beta-3"}")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

includeBuild("providers/youtube/extractor") {
    name = "VeluneExtractor"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VeluneExtractor")).using(project(":"))
    }
}

includeBuild("modules/nexus") {
    name = "VeluneNexus"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VeluneNexus")).using(project(":"))
    }
}

includeBuild("modules/automix") {
    name = "VeluneAutoMix"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VeluneAutoMix")).using(project(":"))
    }
}

rootProject.name = "Velune"
include(":app")
include(":baselineprofile")
include(":velune-recognition")
include(":velune-native-audio")
include(":velune-extraction")
include(":velune-audio-dsp")
include(":velune-js")

project(":velune-recognition").projectDir = file("modules/recognition")
project(":velune-native-audio").projectDir = file("modules/native-audio")
project(":velune-extraction").projectDir = file("providers/youtube/player-analysis")
project(":velune-audio-dsp").projectDir = file("modules/audio-dsp")
project(":velune-js").projectDir = file("providers/youtube/js-runtime")
project(":baselineprofile").projectDir = file("modules/baselineprofile")
