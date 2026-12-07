plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.wim_100"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.wim_100"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // Cambiar API_URL según el caso (guía 2.1):
        //  emulador -> http://10.0.2.2:8080 | celular físico -> http://IP-DEL-PC:8080 | desplegado -> https://...
        buildConfigField("String", "API_URL", "\"https://wim100.onrender.com\"")
        buildConfigField("String", "SUPABASE_URL", "\"https://xlwwgotfemwrerurddna.supabase.co\"")
        buildConfigField("String", "SUPABASE_KEY", "\"sb_publishable_bat61TYnrxMqcYLdF2Cnxw_Lp86qVvW\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("wim100keystore.jks")
            storePassword = "wim12345678"
            keyAlias = "wim100key"
            keyPassword = "wim12345678"
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false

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
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}