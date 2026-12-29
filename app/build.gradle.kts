plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

abstract class LicenseAssets : Sync() {
    @get:OutputDirectory
    abstract val output: DirectoryProperty
}

androidComponents.onVariants { variant ->
    val licenses = tasks.register<LicenseAssets>("${variant.name}LicenseAssets") {
        from(rootDir) {
            include("LICENSE", "PROJECT.txt", "THIRD_PARTY_LICENSES.md")
        }
        into(output)
    }
    variant.sources.assets?.addGeneratedSourceDirectory(licenses, LicenseAssets::output)
}

android {
    namespace = "com.vasmarfas.notivisor"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.vasmarfas.notivisor"
        minSdk = 26
        targetSdk = 37
        versionCode = 13
        versionName = "1.5.1"
    }

    flavorDimensions += "store"
    productFlavors {
        create("full") {
            dimension = "store"
            isDefault = true
        }
        create("rustore") {
            dimension = "store"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
        aidl = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        warningsAsErrors = true
        abortOnError = true
        checkDependencies = true
        disable += setOf(
            "GradleDependency",
            "AndroidGradlePluginVersion",
            "ObsoleteLintCustomCheck",
            // Fires inside libadb-android, which we cannot edit. Android's own wireless debugging
            // authenticates by pairing code and authorised key rather than by a CA chain, so its
            // TLS trust manager is empty by design; there is no certificate authority in the
            // protocol to check against. The connection never leaves loopback either.
            "TrustAllX509TrustManager"
        )
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.lifecycle.service)
    implementation(libs.zxing.core)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view) {
        exclude(group = "androidx.appcompat")
        exclude(group = "androidx.fragment")
    }

    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)

    implementation(libs.dadb)
    implementation(libs.libadb.android) {
        exclude(group = "com.github.MuntashirAkon.spake2-java", module = "spake2-android")
        exclude(group = "com.github.MuntashirAkon.spake2-java", module = "spake2-java")
    }
    implementation(libs.bcprov)
    implementation(libs.conscrypt.android)

    testImplementation(libs.junit)
}
