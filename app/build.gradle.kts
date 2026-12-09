import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Les clés d'API sont lues (dans cet ordre) :
//  1. dans le fichier local.properties (sur votre ordinateur, jamais envoyé sur GitHub)
//  2. dans les variables d'environnement (les « Secrets » GitHub)
// Si une clé est absente, la source correspondante est simplement ignorée.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun secret(name: String): String {
    val value = localProps.getProperty(name) ?: System.getenv(name) ?: ""
    return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}

android {
    namespace = "com.emploifacile.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.emploifacile.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "FT_CLIENT_ID", secret("FT_CLIENT_ID"))
        buildConfigField("String", "FT_CLIENT_SECRET", secret("FT_CLIENT_SECRET"))
        buildConfigField("String", "ADZUNA_APP_ID", secret("ADZUNA_APP_ID"))
        buildConfigField("String", "ADZUNA_APP_KEY", secret("ADZUNA_APP_KEY"))
        buildConfigField("String", "JOOBLE_KEY", secret("JOOBLE_KEY"))
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Pour la démo, la version « release » est signée avec la clé de debug
            // afin de pouvoir être installée directement.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
