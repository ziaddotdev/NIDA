package com.ziadev.nida.macrobenchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Frame timing for the two things a person does most: scrolling the day list and moving between
 * the four tabs.
 */
@RunWith(AndroidJUnit4::class)
class FrameTimingBenchmark {

  @get:Rule
  val rule = MacrobenchmarkRule()

  @Before
  fun seedOnboarding() = skipOnboarding()

  @Test
  fun scrollTheDayList() = rule.measureRepeated(
    packageName = PACKAGE,
    metrics = listOf(FrameTimingMetric()),
    iterations = 5,
    startupMode = StartupMode.WARM,
    setupBlock = {
      startActivityAndWait()
      device.waitForIdle()
    }
  ) {
    scrollTheDayList(device)
  }

  @Test
  fun switchTabs() = rule.measureRepeated(
    packageName = PACKAGE,
    metrics = listOf(FrameTimingMetric()),
    iterations = 5,
    startupMode = StartupMode.WARM,
    setupBlock = {
      startActivityAndWait()
      device.waitForIdle()
    }
  ) {
    openEveryTab(device)
  }
}
