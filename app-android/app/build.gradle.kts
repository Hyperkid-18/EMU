plugins {
    id("com.android.application")
}

android {
    namespace = "com.hyperkid.sol"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.hyperkid.sol"
        minSdk = 24
        targetSdk = 35
        versionCode = 4
        versionName = "1.3"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
