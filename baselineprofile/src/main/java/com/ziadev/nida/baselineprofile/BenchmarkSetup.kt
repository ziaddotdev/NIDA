package com.ziadev.nida.baselineprofile

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import java.io.ByteArrayOutputStream
import java.io.File

const val PACKAGE = "com.ziadev.nida"

/**
 * NIDA opens on its three-step onboarding until `onboarding_completed` is in its DataStore file,
 * and a benchmark always starts from a fresh install, so that one flag is written before the app
 * launches. The city and the calculation method fall back to the app's own defaults (Cairo, the
 * Egyptian Authority method), so nothing else has to be seeded.
 *
 * This works because the test APK is instrumented into the app's own process, so it can write the
 * app's private files with the app's own permissions.
 */
fun skipOnboarding() {
  val instrumentation = InstrumentationRegistry.getInstrumentation()
  UiDevice.getInstance(instrumentation).executeShellCommand("am force-stop $PACKAGE")

  val file = File(instrumentation.targetContext.filesDir, "datastore/nida_settings.preferences_pb")
  file.parentFile?.mkdirs()
  file.writeBytes(preferencesFile("onboarding_completed", true))
}

/** The DataStore Preferences protobuf for a map that holds a single boolean. */
private fun preferencesFile(key: String, value: Boolean): ByteArray {
  val keyBytes = key.toByteArray(Charsets.UTF_8)
  // Value { bool boolean = 1 } -> tag 0x08, then the byte.
  val valueBytes = byteArrayOf(0x08, if (value) 1 else 0)
  val entry = ByteArrayOutputStream().apply {
    write(0x0A); write(keyBytes.size); write(keyBytes) // Entry.key
    write(0x12); write(valueBytes.size); write(valueBytes) // Entry.value
  }.toByteArray()
  return ByteArrayOutputStream().apply {
    write(0x0A); write(entry.size); write(entry) // PreferenceMap.preferences
  }.toByteArray()
}

/**
 * Taps a tab by its label. The day screen also shows chips with the same words, so the lowest
 * match wins: the bottom bar sits under everything else.
 */
fun openTab(device: UiDevice, label: String) {
  val target = device.findObjects(By.text(label)).maxByOrNull { it.visibleBounds.top } ?: return
  target.click()
  device.waitForIdle()
}

fun openEveryTab(device: UiDevice) {
  openTab(device, "الشهر")
  openTab(device, "الأذان")
  openTab(device, "الإعدادات")
  openTab(device, "اليوم")
}

fun scrollTheDayList(device: UiDevice) {
  val scrollable: UiObject2? = device.findObject(By.scrollable(true))
  if (scrollable != null) {
    scrollable.setGestureMargin(device.displayWidth / 5)
    repeat(2) {
      scrollable.scroll(Direction.DOWN, 0.8f)
      device.waitForIdle()
    }
    repeat(2) {
      scrollable.scroll(Direction.UP, 0.8f)
      device.waitForIdle()
    }
  } else {
    val width = device.displayWidth
    val height = device.displayHeight
    repeat(2) {
      device.swipe(width / 2, (height * 0.75f).toInt(), width / 2, (height * 0.35f).toInt(), 20)
      device.waitForIdle()
    }
  }
}
