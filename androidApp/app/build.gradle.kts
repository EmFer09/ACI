plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.aci.agendacultural"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.aci.agendacultural"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += setOf(
                "armeabi-v7a",
                "x86",
                "x86_64",
                "arm64-v8a"
            )
        }
    }
    /*splits {
        abi {
            isEnable = true
            reset()
            include(
                "x86",
                "x86_64",
                "armeabi-v7a",
                "arm64-v8a"
            )
            isUniversalApk = true
        }
    }*/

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
        isCoreLibraryDesugaringEnabled = true

        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.kizitonwose.calendar:view:2.10.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.3")
}