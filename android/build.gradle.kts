// [impl->dsn~android-shell~1]
// The Android application: a thin shell around the shared UI in :app.

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// [impl->dsn~build-version~1]
// The commit the APK is built from, as `<short sha> (<yyyy-MM-dd HH:mm>)`; empty outside a git checkout.
val gitCommitLine: String = runCatching {
    providers.exec {
        commandLine("git", "show", "--no-patch", "--date=format:%Y-%m-%d %H:%M", "--format=%h (%cd)", "HEAD")
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim()
}.getOrDefault("")

android {
    namespace = "io.github.koppor.koppter.android"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "io.github.koppor.koppter"
        minSdk = 26
        targetSdk = 36
        // ponytail: one version code for all builds; they install over each other as long as it never decreases.
        // Derive it from the release date when a store or an updater needs to tell builds apart.
        versionCode = 1
        // The release workflow passes the day of the release.
        versionName = providers.environmentVariable("KOPPTER_VERSION").getOrElse("0")
        buildConfigField("String", "GIT_COMMIT_LINE", "\"$gitCommitLine\"")
    }

    // The key of the published APK is not in the repository (decision 0010).
    // Without it, as on a developer machine, the release APK stays unsigned and the debug APK is the one to install.
    // [impl->adr~signing-key-as-secret~1]
    val keystoreFile = providers.environmentVariable("KOPPTER_KEYSTORE_FILE").orNull
    if (keystoreFile != null) {
        val password = providers.environmentVariable("KOPPTER_KEYSTORE_PASSWORD").get()
        signingConfigs {
            create("published") {
                storeFile = file(keystoreFile)
                storeType = "PKCS12"
                storePassword = password
                keyAlias = "koppter"
                keyPassword = password
            }
        }
        buildTypes {
            getByName("release") {
                signingConfig = signingConfigs.getByName("published")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // The launcher icon, which the watch application in :wear shows as well.
    sourceSets["main"].res.srcDir("src/icon/res")

    // JGit and Apache MINA sshd are OSGi bundles; several of their jars carry bundle metadata under the same name.
    packaging {
        resources.excludes += setOf("OSGI-INF/**", "META-INF/DEPENDENCIES", "META-INF/LICENSE*", "META-INF/NOTICE*", "about.html", "plugin.properties")
    }
}

dependencies {
    implementation(project(":app"))
    implementation(project(":core"))
    implementation(libs.compose.runtime)
    implementation(libs.androidx.activity.compose)
    // [impl->adr~file-dialogs-of-filekit~1]
    implementation(libs.filekit.dialogs)
    // [impl->adr~watch-through-data-layer~1]
    implementation(libs.play.services.wearable)
    // [impl->adr~log-messages-through-tinylog~1]
    implementation(libs.tinylog.api)
    runtimeOnly(libs.tinylog.slf4j)
    runtimeOnly(libs.tinylog.impl)
}
