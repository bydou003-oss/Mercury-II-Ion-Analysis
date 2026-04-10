plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.nitriteanalyzer"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.nitriteanalyzer"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        // 暂时不用测试就不写 runner，避免依赖麻烦
        // testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug { }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // ✅ EXIF 读取（解决 ExifInterface 报红/无法编译）
    implementation("androidx.exifinterface:exifinterface:1.3.7")

    // 你是 Java 项目，不需要 activity-ktx（可留可删，建议删掉更干净）
    // implementation("androidx.activity:activity-ktx:1.8.0")
}
