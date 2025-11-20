plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.android)

}

android {
    namespace = "com.payswitch.momopos"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.payswitch.momopos"
        minSdk = 24
        targetSdk = 35
        versionCode = 81
        versionName = "5.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.androidx.cardview)
    implementation(libs.androidx.preference.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Kotlin & Coroutines
    implementation(libs.kotlinx.coroutines.core)

    // Room Database
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    // Networking - Retrofit
    implementation(libs.adapter.guava)
    implementation(libs.converter.gson)
    implementation(libs.converter.scalars)

    // Google & Android Support Libraries
    implementation(libs.gson)
    implementation(libs.design)

    // Event Bus
    implementation(libs.eventbus)

    // SwipeRefreshLayout
    implementation(libs.androidx.swiperefreshlayout)

    // Local JAR Dependencies
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation(files("libs/androidprintsdk.jar"))
    implementation(files("libs/misAndroidSdk_v1.1.0_release.jar"))
    implementation(files("libs/cortexdecodersdk-release"))

    implementation(files("libs/SDK4KeyManagerBinderV2.2.06.jar"))
    implementation(files("libs/SDK4EmvBinderV2.2.13.jar"))
    implementation(files("libs/SDK4BaseBinderV2.2.12.jar"))
    implementation(files("libs/immersionbar-2.3.1.jar"))

    // Firebase
    implementation(libs.firebase.appindexing)

}

