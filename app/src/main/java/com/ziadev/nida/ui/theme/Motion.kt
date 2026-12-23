package com.ziadev.nida.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween

/**
 * Centralized motion curves (Update 01 §7.4).
 *
 * Rules:
 * - No rememberInfiniteTransition anywhere in the app.
 * - No animation outlives the RESUMED lifecycle.
 * - Time ticks live in NidaViewModel behind the single injected Clock (NIDA-Fix-05).
 */
object NidaMotion {
    const val STATE_DURATION_MS = 220
    const val HERO_DURATION_MS = 320
    const val REVEAL_DURATION_MS = 320
    const val SPIRAL_SWEEP_MS = 420
    const val GLYPH_MORPH_MS = 520

    val EaseOut = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f)
    val StandardEase = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EmphasizedDecel = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    fun <T> stateTween(): TweenSpec<T> = tween(durationMillis = STATE_DURATION_MS, easing = EaseOut)
    fun <T> spiralSweepTween(): TweenSpec<T> = tween(durationMillis = SPIRAL_SWEEP_MS, easing = StandardEase)
    fun <T> heroCloseTween(): TweenSpec<T> = tween(durationMillis = 160, easing = EmphasizedDecel)
    fun <T> glyphMorphTween(): TweenSpec<T> = tween(durationMillis = GLYPH_MORPH_MS, easing = EmphasizedDecel)
}
