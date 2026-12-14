plugins { id("com.android.application") }
android {
 namespace = "com.mamlok.ai"
 compileSdk = 35
 defaultConfig { applicationId = "com.mamlok.ai"; minSdk = 24; targetSdk = 28; versionCode = 1; versionName = "1.0-beta" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
