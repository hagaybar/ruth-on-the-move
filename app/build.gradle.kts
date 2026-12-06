import com.android.build.api.variant.HasUnitTestBuilder

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

/**
 * Release signing comes from four values, read from environment variables (CI) or Gradle
 * properties (a local ~/.gradle/gradle.properties). They are NEVER committed. Without them the
 * release build still assembles, just unsigned, and debug builds are unaffected.
 */
fun secret(name: String): String? =
    System.getenv(name)?.takeIf { it.isNotBlank() } ?: providers.gradleProperty(name).orNull

android {
    namespace = "io.github.hagaybar.ruthonthemove"
    compileSdk = 36
    // Named so AGP uses the installed build-tools rather than fetching another copy.
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "io.github.hagaybar.ruthonthemove"
        // Android 9. Health Connect itself supports Android 9+ (as a Play Store app below 14,
        // built into the system from 14).
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        val storePath = secret("RUTH_STORE_FILE")
        if (storePath != null) {
            create("release") {
                storeFile = file(storePath)
                storePassword = secret("RUTH_STORE_PASSWORD")
                keyAlias = secret("RUTH_KEY_ALIAS")
                keyPassword = secret("RUTH_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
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

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.compose.compiler.get()
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                // Conscrypt ships no JNI library for linux-aarch64 (the development box). Nothing
                // under test uses it.
                it.systemProperty("robolectric.conscryptMode", "OFF")
                // Screenshot tests write their PNGs here; CI uploads the folder.
                it.systemProperty("screenshots.dir", layout.buildDirectory.dir("screenshots").get().asFile.absolutePath)
            }
        }
    }

    // Unit tests run against the debug variant only: compose-ui-test-manifest (which the
    // screenshot tests need) is debugImplementation and must not ship in the release APK.
    androidComponents {
        beforeVariants(selector().withBuildType("release")) { variant ->
            (variant as HasUnitTestBuilder).enableUnitTest = false
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Steps come from Health Connect, written there by whatever records them (the phone, a band's
    // companion app, Google Fit, Samsung Health). This app only reads.
    implementation(libs.androidx.health.connect)
    // Health Connect brings Guava at runtime but not at compile time; see MetaSelf's notes.
    compileOnly(libs.guava)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)

    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    // Pure logic: JUnit 5.
    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testImplementation(libs.junit.jupiter.params)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)

    // Rendering (share card and screens) on the JVM: Robolectric, whose runner is JUnit 4 and is
    // run on the JUnit 5 platform by the vintage engine.
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
    testImplementation(composeBom)
    testImplementation(libs.compose.ui.test.junit4)
    testRuntimeOnly(libs.junit.vintage.engine)
}

/**
 * The Android runtimes Robolectric needs: SDK 34 to run the tests on (pinned in
 * src/test/resources/robolectric.properties) and SDK 35, the newest it knows, which it always uses
 * to read the app's resources. Robolectric would download them itself, but from CI that download
 * was refused by Maven Central (HTTP 429, too many requests) and failed every screenshot test. So
 * Gradle fetches them (cached, retried), copies them into one folder, and Robolectric runs offline
 * against it. Versions must match Robolectric's own table (DefaultSdkProvider) for its version.
 */
// Two configurations, because within one Gradle would resolve the two versions of the same
// artifact down to the newer.
val robolectricSdk34: Configuration by configurations.creating
val robolectricSdk35: Configuration by configurations.creating

dependencies {
    robolectricSdk34("org.robolectric:android-all-instrumented:14-robolectric-10818077-i7")
    robolectricSdk35("org.robolectric:android-all-instrumented:15-robolectric-12650502-i7")
}

val robolectricRuntimeDir = layout.buildDirectory.dir("robolectric-runtime")

val syncRobolectricRuntime by tasks.registering(Sync::class) {
    from(robolectricSdk34, robolectricSdk35)
    into(robolectricRuntimeDir)
}

tasks.withType<Test> {
    useJUnitPlatform()
    dependsOn(syncRobolectricRuntime)
    val dir = robolectricRuntimeDir
    jvmArgumentProviders.add(
        CommandLineArgumentProvider {
            listOf(
                "-Drobolectric.offline=true",
                "-Drobolectric.dependency.dir=${dir.get().asFile.absolutePath}",
            )
        },
    )
}
