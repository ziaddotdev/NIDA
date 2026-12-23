package com.ziadev.nida.macrobenchmark

import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Cold start, measured from the launcher tap to the first frame of the day screen:
 *
 *   ./gradlew :macrobenchmark:connectedBenchmarkAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {

  @get:Rule
  val rule = MacrobenchmarkRule()

  @Before
  fun seedOnboarding() = skipOnboarding()

  @Test
  fun coldStartup() = rule.measureRepeated(
    packageName = PACKAGE,
    metrics = listOf(StartupTimingMetric()),
    iterations = 5,
    startupMode = StartupMode.COLD,
    setupBlock = { pressHome() }
  ) {
    startActivityAndWait()
  }
}
