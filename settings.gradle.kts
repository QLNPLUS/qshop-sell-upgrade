pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.architectury.dev")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.kikugie.dev/releases")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.2"
}

rootProject.name = "qshop_sell_upgrade"

stonecutter {
    kotlinController = true
    centralScript = "build.gradle.kts"
    create(rootProject) {
        version("1.20.1-forge", "1.20.1")
        version("1.21.1-neoforge", "1.21.1").buildscript("build-neoforge.gradle.kts")
        version("26.1.2-neoforge", "26.1.2").buildscript("build-neoforge.gradle.kts")
        vcsVersion = "1.21.1-neoforge"
    }
}
