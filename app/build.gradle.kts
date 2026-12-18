plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
}

val natives: Configuration by configurations.creating
val gdxVersion = libs.versions.gdx.get()

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.sangim.bikerace"
    minSdk = 26
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  sourceSets {
    named("main") {
      jniLibs.directories.add("libs")
    }
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

abstract class CopyAndroidNativesTask : DefaultTask() {
  @get:InputFiles
  abstract val nativeJars: ConfigurableFileCollection

  @get:OutputDirectory
  abstract val libsOutputDir: DirectoryProperty

  @get:Inject
  abstract val archiveOperations: ArchiveOperations

  @get:Inject
  abstract val fileSystemOperations: FileSystemOperations

  @TaskAction
  fun extractNatives() {
    val baseDir = libsOutputDir.get().asFile
    val abiDirs = listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
    abiDirs.forEach { abi -> File(baseDir, abi).mkdirs() }

    nativeJars.files.forEach { jar ->
      val abi = when {
        jar.name.endsWith("natives-armeabi-v7a.jar") -> "armeabi-v7a"
        jar.name.endsWith("natives-arm64-v8a.jar") -> "arm64-v8a"
        jar.name.endsWith("natives-x86.jar") -> "x86"
        jar.name.endsWith("natives-x86_64.jar") -> "x86_64"
        else -> null
      }
      if (abi != null) {
        val destDir = File(baseDir, abi)
        fileSystemOperations.copy {
          from(archiveOperations.zipTree(jar))
          include("*.so")
          into(destDir)
        }
      }
    }
  }
}

val copyAndroidNatives by tasks.registering(CopyAndroidNativesTask::class) {
  nativeJars.from(natives)
  libsOutputDir.set(layout.projectDirectory.dir("libs"))
}

tasks.matching { it.name.contains("JniLibFolders") || it.name == "preBuild" }.configureEach {
  dependsOn(copyAndroidNatives)
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.fragment.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)

  // LibGDX + Box2D + Native Binaries
  implementation(libs.gdx.core)
  implementation(libs.gdx.backend.android)
  implementation(libs.gdx.box2d)
  natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-armeabi-v7a")
  natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-arm64-v8a")
  natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-x86")
  natives("com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-x86_64")
  natives("com.badlogicgames.gdx:gdx-box2d-platform:$gdxVersion:natives-armeabi-v7a")
  natives("com.badlogicgames.gdx:gdx-box2d-platform:$gdxVersion:natives-arm64-v8a")
  natives("com.badlogicgames.gdx:gdx-box2d-platform:$gdxVersion:natives-x86")
  natives("com.badlogicgames.gdx:gdx-box2d-platform:$gdxVersion:natives-x86_64")

  // Google Mobile Ads (AdMob)
  implementation(libs.play.services.ads)

  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}
