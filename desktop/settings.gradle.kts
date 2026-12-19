pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        google()
        maven("https://jitpack.io")
    }
}

includeBuild("../providers/youtube/extractor") {
    name = "VeluneExtractor"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VeluneExtractor")).using(project(":"))
    }
}

rootProject.name = "velune-desktop"

include(":core")
include(":player")
include(":app")
include(":velune-audio-dsp")
project(":velune-audio-dsp").projectDir = file("../modules/audio-dsp")
