plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.services)
}



android {
    namespace = "com.example.cinetrack"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.cinetrack"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Read key from local.properties at build time
        buildConfigField(
            "String",
            "TMDB_API_KEY",
            "\"${project.findProperty("TMDB_API_KEY") ?: ""}\""
        )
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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }


    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    // ── Core Android (already generated) ──────────────────────────────────
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.activity.ktx)

    // ── Fragment (Ch.6 — Les Fragments) ───────────────────────────────────
    implementation(libs.fragment.ktx)

    // ── Lifecycle / ViewModel / LiveData (MVVM) ───────────────────────────
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.runtime.ktx)

    // ── Navigation Component (manages Fragment transactions, Ch.6) ────────
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)

    // ── Firebase (Auth + Firestore) ───────────────────────────────────────
    implementation(platform(libs.firebase.bom))   // BOM = single version for all Firebase libs
    implementation(libs.firebase.auth.ktx)
    implementation(libs.firebase.firestore.ktx)

    // ── Coroutines (async: API calls, Firestore queries) ──────────────────
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.play.services)

    // ── Retrofit + OkHttp (REST API — TMDB) ──────────────────────────────
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging.interceptor)

    // ── Glide (load movie poster images into ImageViews) ──────────────────
    implementation(libs.glide)

    // ── Lottie (JSON animations for Splash screen) ────────────────────────
    implementation(libs.lottie)

    // ── Tests ──────────────────────────────────────────────────────────────
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
