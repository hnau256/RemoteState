rootProject.name = "RemoteState"

pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

plugins {
    id("org.hnau.plugin.settings") version "1.34.7"
}

hnau {
    publish {
        version = "1.6.0"
        gitUrl = "https://github.com/hnau256/remote_state"
        exclude = listOf(
            ":test:common",
            ":test:server",
            ":test:app",
        )
    }
}
