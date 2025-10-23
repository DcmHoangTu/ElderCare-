plugins {
    id("com.android.application")
    // Bật dòng dưới nếu bạn đã có google-services.json
    // id("com.google.gms.google-services")
}

android {
    namespace = "com.example.eldercare"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.eldercare"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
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

    // Java 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = false
    }
}

dependencies {
    implementation(platform("androidx.media3:media3-bom:1.4.1"))
    implementation("androidx.media3:media3-exoplayer")
    implementation("androidx.media3:media3-exoplayer-rtsp")
    implementation("androidx.media3:media3-ui")

    // Retrofit + Moshi + OkHttp log
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:5.0.0-alpha.14")

    // ✅ Media3 (thay cho ExoPlayer 2.x) + RTSP
    implementation(platform("androidx.media3:media3-bom:1.4.1"))
    implementation("androidx.media3:media3-exoplayer")
    implementation("androidx.media3:media3-exoplayer-rtsp")
    implementation("androidx.media3:media3-ui")

    // MQTT (Paho)
    implementation("org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5")
    implementation("org.eclipse.paho:org.eclipse.paho.android.service:1.1.1")

    // Room (Java)
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    // Lifecycle (Java-friendly)
    implementation("androidx.lifecycle:lifecycle-livedata:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.6")

    implementation("androidx.core:core:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.android.material:material:1.12.0")

    // Firebase Cloud Messaging (tùy chọn)
    // implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    // implementation("com.google.firebase:firebase-messaging")
}
