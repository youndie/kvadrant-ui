pluginManagement {
    repositories {
        // First, and filtered: an error from any repository in front of it (Central answers GitHub
        // runners 429) fails the plugin lookup as "was not found", with no status code, though the
        // plugin is right here. See sborka's docs/migration.md.
        // The viddik Gradle plugin is not on the plugin portal, and neither are the build
        // conventions. This has to be spelled out by hand: `pluginManagement` is evaluated before
        // any settings plugin is applied — including the sborka one, which is fetched through it.
        maven("https://reposilite.kotlin.website/snapshots") {
            content {
                // One group, and it is the only one left: the portfolio's move to
                // `io.github.youndie` is finished. viddik was the reason the old group was
                // listed and this repository is on 0.4.0, which is published under the new
                // one — a filter for a group nothing here asks about reads as a dependency
                // that is still there.
                includeGroupAndSubgroups("io.github.youndie")
            }
        }
        // The Android Gradle plugin is published only here. Filtered like every other third-party
        // repository in this file - an unfiltered one takes part in resolving *every* plugin, and
        // the day its host is unreachable Gradle disables it and fails plugins that live elsewhere.
        google {
            content {
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
                includeGroupAndSubgroups("androidx")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // Where dependencies are looked for, and it is the same list this file used to spell out:
    // google() and mavenCentral() with their group filters, and the Reposilite viddik and the
    // toolkits are published to — filtered there too, because an unfiltered repository takes part in
    // resolving *every* dependency, so the day its host is unreachable Gradle disables it and fails
    // artefacts that live elsewhere.
    //
    // It also brings the shared `.editorconfig` check, which is the other half of pinning the
    // formatter's version.
    id("io.github.youndie.sborka.settings") version "0.5.0.157"
}

rootProject.name = "kvadrant-ui"

include(":kvadrant-core")
include(":kvadrant-material-adapter")
// B-34. The previews the documentation site mounts, in a module of their own so that the site and
// the library are not the same artefact.
include(":kvadrant-previews")
include(":sample")
include(":sample-android")
