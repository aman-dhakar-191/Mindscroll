plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Bank Lab: a tiny separate app (own package, no Firebase, no permissions) for finding out which
// accessibility settings make a bank app such as iMobile refuse to open. Released by the "Bank Lab" workflow.
val labVersionName = (findProperty("versionName") as String?) ?: "0.0.1"
val labVersionCode = (findProperty("versionCode") as String?)?.toInt() ?: 1

android {
    namespace = "io.github.amandhakar.banklab"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.amandhakar.banklab"
        minSdk = 26
        targetSdk = 36
        versionCode = labVersionCode
        versionName = labVersionName
    }

    signingConfigs {
        val keystore = System.getenv("KEYSTORE_FILE")
        if (keystore != null) {
            create("release") {
                storeFile = file(keystore)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
