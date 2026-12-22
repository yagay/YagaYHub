plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ciArm64Only = providers.gradleProperty("ciArm64Only").orNull == "true"

android {
    namespace = "com.yagay.YagaYHub"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.yagay.YagaYHub"
        minSdk = 31
        targetSdk = 37
        versionCode = 23
        versionName = "1.8.1-migration"

        if (ciArm64Only) {
            ndk {
                abiFilters.clear()
                abiFilters += "arm64-v8a"
            }
        }

        val githubClientId = providers
            .environmentVariable("YAGAY_GITHUB_CLIENT_ID")
            .orNull
            .orEmpty()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        val githubClientSecret = providers
            .environmentVariable("YAGAY_GITHUB_CLIENT_SECRET")
            .orNull
            .orEmpty()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")

        buildConfigField(
            "String",
            "GITHUB_OAUTH_CLIENT_ID",
            "\"$githubClientId\""
        )
        buildConfigField(
            "String",
            "GITHUB_OAUTH_CLIENT_SECRET",
            "\"$githubClientSecret\""
        )
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.08.00")
    implementation(composeBom)

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.browser:browser:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

// Shared independent-app runtime (locked YCommon source, existing app identity retained).
apply(from = rootProject.file("gradle/ycommon-runtime.gradle"))
