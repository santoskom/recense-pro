plugins {
    id("com.android.application")
}

android {
    namespace = "com.recensepro.mobile"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.recensepro.mobile"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    // Appels HTTP vers l'API + conversion JSON <-> objets Java
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // Affiche les requêtes et réponses dans le Logcat (utile pour déboguer)
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    // Listes défilantes
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
