plugins { id("com.android.application") version "8.7.3" }
dependencies { implementation("com.google.mlkit:translate:17.0.3") }
android {
 ndkVersion = "27.2.12479018"
 externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
 namespace = "com.duopilot"; compileSdk = 35
 defaultConfig { ndk { abiFilters += listOf("arm64-v8a") }; applicationId = "com.duopilot"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "0.1" }
}
