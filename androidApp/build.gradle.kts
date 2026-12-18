import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// Upload-key details live in keystore.properties at the project root (git-ignored, never committed):
// storeFile, storePassword, keyAlias, keyPassword. Without that file, release builds stay unsigned.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Declared directly here so their Android resources merge into the app.
    // The shared module uses the KMP library plugin, which does not propagate
    // its implementation dependencies' resources to the consuming app module
    // (AGP 9.0.x), so media3's View resources (ExoStyledControls styles, ids,
    // dimens) must be visible to :androidApp's resource merge.
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "com.ynotlabs.cathopedia"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ynotlabs.cathopedia"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "0.1.2"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    // The images (~500 MB) go to Google Play in an install-time asset pack; the base download
    // is capped at 200 MB. Install-time packs are merged into the app's AssetManager, which is
    // where Compose resources read from, so no code changes. Debug APKs keep the images inside.
    assetPacks += listOf(":imagepack")

    signingConfigs {
        if (keystoreProps.getProperty("storeFile") != null) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Lets Play Console show readable native crash reports.
            ndk { debugSymbolLevel = "SYMBOL_TABLE" }
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
        // The release code (R8 on) signed with the debug key and with the images inside, so it can be
        // installed beside the normal app on a test phone: ./gradlew :androidApp:installR8test
        create("r8test") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".r8test"
            matchingFallbacks += "release"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// Release builds leave the images out of the base module: :imagepack carries them.
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        variant.androidResources.ignoreAssetsPatterns.add("<dir>drawable")
        // Never ship the ICEL draft texts until permission is complete (see IcelTexts).
        variant.androidResources.ignoreAssetsPatterns.add("<dir>icel")
    }
}
