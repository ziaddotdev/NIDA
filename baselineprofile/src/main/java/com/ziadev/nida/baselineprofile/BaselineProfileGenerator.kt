package com.ziadev.nida.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Walks the app on a device or emulator and writes the profile rules the compiler uses:
 *
 *   ./gradlew :app:generateReleaseBaselineProfile
 *
 * The result lands in app/src/release/generated/baselineProfiles/baseline-prof.txt. Copy it into
 * app/src/main/baseline-prof.txt and commit it, because CI has no device to regenerate it.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

  @get:Rule
  val rule = BaselineProfileRule()

  @Before
  fun seedOnboarding() = skipOnboarding()

  @Test
  fun generate() = rule.collect(
    packageName = PACKAGE,
    includeInStartupProfile = true
  ) {
    pressHome()
    startActivityAndWait()
    device.wait(Until.hasObject(By.pkg(PACKAGE)), 5_000)

    openEveryTab(device)
    scrollTheDayList(device)
  }
}
