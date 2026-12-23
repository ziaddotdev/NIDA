// Generates app/src/release/generated/baselineProfiles/baseline-prof.txt by walking the app on a
// device or emulator:
//
//   ./gradlew :app:generateReleaseBaselineProfile
//
// The generated file is copied into app/src/main/baseline-prof.txt and committed. CI cannot run
// this (it needs a device), so it checks the committed profile is inside the APK instead.
plugins {
  alias(libs.plugins.android.test)
  alias(libs.plugins.androidx.baselineprofile)
}

android {
  namespace = "com.ziadev.nida.baselineprofile"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    minSdk = 26
    targetSdk = 37
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  targetProjectPath = ":app"

  // This module instruments itself against the app, so it must not be installable on its own.
  experimentalProperties["android.experimental.self-instrumenting"] = true
}

dependencies {
  implementation(libs.androidx.junit)
  implementation(libs.androidx.test.core)
  implementation(libs.androidx.test.runner)
  implementation(libs.androidx.test.uiautomator)
  implementation(libs.androidx.benchmark.macro.junit4)
}
