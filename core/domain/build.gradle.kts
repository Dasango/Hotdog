plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.hotdog.core.domain"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    api(project(":core:model"))
    api(project(":core:data"))
    implementation(libs.kotlinx.coroutines.android)
}
