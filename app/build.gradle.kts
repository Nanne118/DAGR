plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// Version scheme (see RELEASING.md): versionName is the phase version x.y.z, set by hand.
// The build number is the git commit count; it is also the versionCode, so it always increases.
// Commit before every build that goes on the phone (scripts/install-apk.ps1 enforces this),
// so each installed build has its own number.
fun git(vararg args: String): String? = try {
    providers.exec { commandLine("git", *args) }.standardOutput.asText.get().trim()
} catch (_: Exception) {
    null
}
val gitBuildNumber = git("rev-list", "--count", "HEAD")?.toIntOrNull() ?: 1
val gitCommit = git("rev-parse", "--short", "HEAD") ?: "unknown"

// Room writes each database version's schema here; commit them so migrations can be checked.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

android {
    namespace = "org.dagr.navigation"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.dagr.navigation"
        minSdk = 26
        targetSdk = 35
        versionCode = gitBuildNumber
        versionName = "0.1.0"
        buildConfigField("String", "GIT_COMMIT", "\"$gitCommit\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)

    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("org.osmdroid:osmdroid-android:6.1.20")
    implementation("mil.nga:mgrs:2.1.3")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
