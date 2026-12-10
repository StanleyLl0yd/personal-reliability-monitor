import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.protobuf)
}

android {
    namespace = "com.sl.uptivue"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        applicationId = "com.sl.uptivue"
        minSdk = 33
        ndk { abiFilters.addAll(listOf("arm64-v8a", "x86_64")) }
        targetSdk = 37
        versionCode = 2
        versionName = "0.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testProguardFiles("proguard-android-test.pro")
    }
    testBuildType = "release"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    val signingPath = providers.environmentVariable("UPTIVUE_CI_KEYSTORE").orNull
    val releasePropertiesPath = providers.environmentVariable("UPTIVUE_RELEASE_SIGNING_PROPERTIES").orNull
    val ciBlackBox = providers.environmentVariable("UPTIVUE_CI_BLACKBOX").orNull == "true"
    require(!ciBlackBox || (signingPath != null && releasePropertiesPath == null)) {
        "Black-box tests require disposable CI signing"
    }
    require(signingPath == null || releasePropertiesPath == null) { "Conflicting signing configuration" }
    signingConfigs {
        if (releasePropertiesPath != null) {
            val properties = Properties().apply {
                file(releasePropertiesPath).inputStream().use { load(it) }
            }
            fun required(name: String): String =
                requireNotNull(properties.getProperty(name)?.takeIf { it.isNotEmpty() }) {
                    "Missing release signing input: $name"
                }
            create("official") {
                storeFile = file(required("storeFile"))
                storePassword = required("storePassword")
                keyAlias = required("keyAlias")
                keyPassword = required("keyPassword")
            }
        }
        if (signingPath != null) {
            create("ciOnly") {
                storeFile = file(signingPath)
                storePassword = "ci-only"
                keyAlias = "ci"
                keyPassword = "ci-only"
            }
        }
    }
    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            if (signingPath != null) {
                signingConfig = signingConfigs.getByName("ciOnly")
                if (!ciBlackBox) proguardFiles("proguard-ci-instrumentation.pro", "proguard-ci-storage.pro")
            }
            if (releasePropertiesPath != null) signingConfig = signingConfigs.getByName("official")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

androidComponents {
    beforeVariants(selector().withBuildType("debug")) { it.enable = false }
}
kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}
protobuf {
    protoc { artifact = "com.google.protobuf:protoc:${libs.versions.protobuf.get()}" }
    generateProtoTasks {
        all().configureEach {
            builtins { create("java") { option("lite") } }
        }
    }
}
dependencies {
    implementation(project(":core"))
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.datastore)
    implementation(libs.okhttp)
    implementation(libs.protobuf.lite)
    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.okhttp.tls)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
    androidTestImplementation(libs.uiautomator)
    androidTestImplementation(libs.errorprone.annotations)
}
