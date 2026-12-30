// [impl->adr~kotlin-multiplatform~1]
// Platform-independent todo.txt logic. The JVM target serves the desktop app
// and, as a JVM library, the Android app; the other one the web version.

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvmToolchain(25)

    jvm()

    // [impl->dsn~web-target~1]
    // The logic is tested on the JVM, which needs no browser in the build.
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser { testTask { enabled = false } } }

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
            implementation(libs.kaml)
            // The JSON elements need no compiler plugin.
            implementation(libs.kotlinx.serialization.json)
        }
        jvmMain.dependencies {
            implementation(libs.jgit)
            implementation(libs.jgit.ssh)
            // HTTP with the methods of WebDAV, which the client of the platform refuses on Android.
            implementation(libs.okhttp)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        jvmTest.dependencies {
            // An SSH server that serves a git repository, for the test of the SSH transport.
            implementation(libs.jgit.junit.ssh)
        }
    }
}

// As on Android, which has no home folder of the user: the SSH library fails there unless `GitSetup` names one.
// It also keeps the tests apart from the git configuration of whoever runs them.
tasks.withType<Test>().configureEach {
    systemProperty("user.home", "")
    // The author and committer of the environment would win over the one the tests expect.
    environment.keys.removeAll { it.startsWith("GIT_AUTHOR_") || it.startsWith("GIT_COMMITTER_") }
}
