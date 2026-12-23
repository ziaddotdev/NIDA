package com.ziadev.nida.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.ziadev.nida.ui.theme.NidaMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun buildSpiralPath(
    center: Offset,
    r0: Float,
    r1: Float,
    turns: Float = 2.25f,
    steps: Int = 240
): Path = Path().apply {
    val twoPi = (2.0 * PI).toFloat()
    val startOffset = (-PI / 2.0).toFloat()
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val theta = t * turns * twoPi + startOffset
        val r = r0 + (r1 - r0) * t
        val x = center.x + r * cos(theta)
        val y = center.y + r * sin(theta)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
}

/**
 * Update 01 §7.4.1: Archimedean spiral countdown indicator.
 *
 * - 2.25 turns, 240 sample points, clockwise from 12 o'clock (-π/2).
 * - Static track lives in its own drawBehind node (not invalidated during sweeps).
 * - Zero Path / FloatArray allocations inside the draw scope.
 * - Theme-calibrated stroke weight (thinner in dark to counter blooming) and inverted dark head dot.
 * - Three-beat hero prayer change: close to 1.0 (160ms) → snap to 0.0 → sweep forward.
 * - Respects system ANIMATOR_DURATION_SCALE automatically via Animatable.
 * - No infinite animation; only animates when elapsed or prayerKey changes while RESUMED.
 */
@Composable
fun NextPrayerSpiral(
    elapsed: Float,
    leadStart: Float,
    prayerKey: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme()
) {
    val target = elapsed.coerceIn(0f, 1f)
    val clampedLead = leadStart.coerceIn(0f, 1f)

    val anim = remember { Animatable(target) }
    val lastPrayerKey = remember { arrayOf(prayerKey) }

    LaunchedEffect(prayerKey, target) {
        if (lastPrayerKey[0] != prayerKey) {
            // Hero 3-beat prayer rollover: close cleanly, snap to zero, never unwind backwards.
            anim.animateTo(1f, NidaMotion.heroCloseTween())
            anim.snapTo(0f)
            lastPrayerKey[0] = prayerKey
            anim.animateTo(target, NidaMotion.spiralSweepTween())
        } else {
            anim.animateTo(target, NidaMotion.spiralSweepTween())
        }
    }

    val trackColor = MaterialTheme.colorScheme.outline
    val inkColor = MaterialTheme.colorScheme.onBackground
    val accentColor = MaterialTheme.colorScheme.primary
    val paperColor = MaterialTheme.colorScheme.background

    val progressStrokeDp = if (darkTheme) 2.0.dp else 2.25.dp
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.clearAndSetSemantics {}) {
        val sideDp = min(maxWidth, maxHeight)
        val sidePx = with(density) { sideDp.toPx() }
        val r0Px = with(density) { 10.dp.toPx() }
        val r1Px = (sidePx / 2f - with(density) { 8.dp.toPx() }).coerceAtLeast(r0Px + 12f)
        val center = Offset(sidePx / 2f, sidePx / 2f)

        val path = remember(sidePx, r0Px, r1Px) {
            buildSpiralPath(center, r0Px, r1Px, turns = 2.25f, steps = 240)
        }
        val measure = remember(path) {
            PathMeasure().apply { setPath(path, false) }
        }
        // Reused draw-phase buffer: zero per-frame allocations.
        val seg = remember { Path() }

        val trackStrokePx = with(density) { 1.75.dp.toPx() }
        val progStrokePx = with(density) { progressStrokeDp.toPx() }
        val holeRadiusPx = with(density) { 4.5.dp.toPx() }
        val lightDotRadiusPx = with(density) { 3.0.dp.toPx() }
        val darkDotRadiusPx = with(density) { 2.6.dp.toPx() }
        val darkRingStrokePx = with(density) { 1.25.dp.toPx() }

        Box(modifier = Modifier.fillMaxSize()) {
            // Separate static draw node: reads no animated state.
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawPath(
                            path = path,
                            color = trackColor,
                            style = Stroke(width = trackStrokePx, cap = StrokeCap.Round)
                        )
                    }
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = anim.value.coerceIn(0f, 1f)
                val len = measure.length
                val endDist = len * p

                // Inked progress from centre outward
                if (endDist > 0.5f) {
                    seg.reset()
                    measure.getSegment(0f, endDist, seg, true)
                    drawPath(
                        path = seg,
                        color = inkColor,
                        style = Stroke(width = progStrokePx, cap = StrokeCap.Round)
                    )
                }

                // Final stretch (last leadMinutes): drawn in accent to mean "this is now"
                val leadDist = len * clampedLead
                if (endDist > leadDist && p > clampedLead) {
                    seg.reset()
                    measure.getSegment(leadDist, endDist, seg, true)
                    drawPath(
                        path = seg,
                        color = accentColor,
                        style = Stroke(width = progStrokePx, cap = StrokeCap.Round)
                    )
                }

                // Head dot placed strictly via getPosition at current progress
                val head = measure.getPosition(endDist)
                if (head.isSpecified) {
                    drawCircle(color = paperColor, radius = holeRadiusPx, center = head)
                    if (darkTheme) {
                        drawCircle(color = paperColor, radius = darkDotRadiusPx, center = head)
                        drawCircle(
                            color = accentColor,
                            radius = darkDotRadiusPx,
                            center = head,
                            style = Stroke(width = darkRingStrokePx)
                        )
                    } else {
                        drawCircle(color = accentColor, radius = lightDotRadiusPx, center = head)
                    }
                }
            }
        }
    }
}
