// Measures the app on a device or emulator:
//
//   ./gradlew :macrobenchmark:connectedBenchmarkAndroidTest
//
// StartupTimingMetric for cold start, FrameTimingMetric for scrolling the prayer list and for
// moving between the four tabs.
plugins {
  alias(libs.plugins.android.test)
}

android {
  namespace = "com.ziadev.nida.macrobenchmark"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    minSdk = 26
    targetSdk = 37
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  targetProjectPath = ":app"
  experimentalProperties["android.experimental.self-instrumenting"] = true

  buildTypes {
    create("benchmark") {
      isDebuggable = true
      signingConfig = signingConfigs.getByName("debug")
      matchingFallbacks += listOf("release")
    }
  }
}

dependencies {
  implementation(libs.androidx.junit)
  implementation(libs.androidx.test.core)
  implementation(libs.androidx.test.runner)
  implementation(libs.androidx.test.uiautomator)
  implementation(libs.androidx.benchmark.macro.junit4)
}
