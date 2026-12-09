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
    // trim() : enlève les espaces ou retours à la ligne collés par erreur
    val value = (localProps.getProperty(name) ?: System.getenv(name) ?: "").trim()
    return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}

android {
    namespace = "com.emploifacile.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.emploifacile.app"
        minSdk = 26
        targetSdk = 35
        // Le numéro de version suit le numéro de construction GitHub (1, 2, 3…),
        // ce qui permet à l'appli de savoir qu'une version plus récente existe.
        val build = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionCode = build
        versionName = "1.0.$build"

        buildConfigField("String", "FT_CLIENT_ID", secret("FT_CLIENT_ID"))
        buildConfigField("String", "FT_CLIENT_SECRET", secret("FT_CLIENT_SECRET"))
        buildConfigField("String", "ADZUNA_APP_ID", secret("ADZUNA_APP_ID"))
        buildConfigField("String", "ADZUNA_APP_KEY", secret("ADZUNA_APP_KEY"))
        buildConfigField("String", "JOOBLE_KEY", secret("JOOBLE_KEY"))
    }

    // Signature : toujours la même clé, sinon les mises à jour ne s'installent pas.
    // Le fichier release.jks est recréé par GitHub à partir du secret KEYSTORE_BASE64
    // (il n'est jamais enregistré dans le dépôt).
    val keystoreFile = file("release.jks")
    val keystorePassword = localProps.getProperty("KEYSTORE_PASSWORD") ?: System.getenv("KEYSTORE_PASSWORD") ?: ""
    val hasReleaseKey = keystoreFile.exists() && keystorePassword.isNotBlank()
    signingConfigs {
        create("release") {
            storeFile = keystoreFile
            storePassword = keystorePassword
            keyAlias = "emploifacile"
            keyPassword = keystorePassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName(if (hasReleaseKey) "release" else "debug")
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
