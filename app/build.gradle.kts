plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ikhlas234.ruangpasar"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.ikhlas234.ruangpasar"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // SRS 4.3 A: base URL backend. 10.0.2.2 adalah alamat laptop jika dilihat dari emulator.
        buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:3000/api/\"")
        // REQ-8: Web Client ID dipakai sebagai serverClientId. Ini bukan rahasia (tanpa client secret).
        buildConfigField(
            "String",
            "GOOGLE_WEB_CLIENT_ID",
            "\"345577686489-jff06ikm604gbtsikvpgke45l60lkl5v.apps.googleusercontent.com\""
        )
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // SRS 2.4, Tabel 4.1: rute layar. REQ-9, REQ-10: akun tersimpan dan token terenkripsi
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    // REQ-8: Masuk/Daftar dengan Google lewat Credential Manager
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    // SRS 2.4: Retrofit 2+, OkHttp 4, Kotlinx Serialization
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    // REQ-67: kunci biometrik (BiometricPrompt membutuhkan FragmentActivity dari AppCompat)
    // REQ-70: AppCompat juga dipakai untuk bahasa per-aplikasi
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.biometric)
    // REQ-68: pengecekan berita baru tiap 15 menit
    implementation(libs.androidx.work.runtime)
    // REQ-17: gambar berita dari URL
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}