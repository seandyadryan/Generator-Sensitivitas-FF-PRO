import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val signingProperties = Properties().apply {
    val source = rootProject.file("signing.properties")
    if (source.isFile) source.inputStream().use(::load)
}

fun signingValue(property: String, variable: String): String? =
    providers.environmentVariable(variable).orNull ?: signingProperties.getProperty(property)

val uploadStore = signingValue("storeFile", "SENSI_UPLOAD_STORE")
val uploadPassword = signingValue("storePassword", "SENSI_UPLOAD_STORE_PASSWORD")
val uploadAlias = signingValue("keyAlias", "SENSI_UPLOAD_KEY_ALIAS")
val uploadKeyPassword = signingValue("keyPassword", "SENSI_UPLOAD_KEY_PASSWORD")
val canSign = listOf(uploadStore, uploadPassword, uploadAlias, uploadKeyPassword)
    .all { !it.isNullOrBlank() }

android {
    namespace = "com.deploydulupulangnanti.sensiffpro"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.deploydulupulangnanti.sensiffpro"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    if (canSign) {
        signingConfigs.create("upload") {
            storeFile = rootProject.file(requireNotNull(uploadStore))
            storePassword = uploadPassword
            keyAlias = uploadAlias
            keyPassword = uploadKeyPassword
        }
    }

    buildTypes {
        release {
            if (canSign) signingConfig = signingConfigs.getByName("upload")
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui")
    testImplementation("junit:junit:4.13.2")
}
