package com.ziadev.nida.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ziadev.nida.prayer.DayGlyphState
import com.ziadev.nida.ui.theme.NidaMotion

private const val CIRCLE_K = 0.5523f

/**
 * Update 01 §7.4.2: Morphing outline state glyph.
 *
 * Four cubic segments parameterized by vertical radius [a] and horizontal radius [b]:
 * - BETWEEN_PRAYERS:   a = 7.2dp, b = 3.6dp (narrow lens — slot is open)
 * - IN_PRAYER_TIME:    a = 8.4dp, b = 8.4dp (full circle — the call is out)
 * - AFTER_LAST_PRAYER: a = 2.0dp, b = 9.6dp (flat line — the day is closed)
 *
 * Morphs over 520 ms with Material 3 EmphasizedDecel. Shape carries the state; colour only confirms it.
 */
@Composable
fun StateGlyph(
    state: DayGlyphState,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    val scale = size.value / 24f

    val targetA = when (state) {
        DayGlyphState.BETWEEN_PRAYERS -> 7.2f * scale
        DayGlyphState.IN_PRAYER_TIME -> 8.4f * scale
        DayGlyphState.AFTER_LAST_PRAYER -> 2.0f * scale
    }
    val targetB = when (state) {
        DayGlyphState.BETWEEN_PRAYERS -> 3.6f * scale
        DayGlyphState.IN_PRAYER_TIME -> 8.4f * scale
        DayGlyphState.AFTER_LAST_PRAYER -> 9.6f * scale
    }
    val targetColor = when (state) {
        DayGlyphState.BETWEEN_PRAYERS -> MaterialTheme.colorScheme.onSurfaceVariant
        DayGlyphState.IN_PRAYER_TIME -> MaterialTheme.colorScheme.primary
        DayGlyphState.AFTER_LAST_PRAYER -> MaterialTheme.colorScheme.outline
    }
    val ruleColor = MaterialTheme.colorScheme.outline
    val accentColor = MaterialTheme.colorScheme.primary

    val animA by animateFloatAsState(
        targetValue = targetA,
        animationSpec = NidaMotion.glyphMorphTween(),
        label = "glyph_a"
    )
    val animB by animateFloatAsState(
        targetValue = targetB,
        animationSpec = NidaMotion.glyphMorphTween(),
        label = "glyph_b"
    )
    val outlineColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = NidaMotion.glyphMorphTween(),
        label = "glyph_color"
    )

    val path = remember { Path() }

    Canvas(
        modifier = modifier
            .size(size)
            .clearAndSetSemantics {}
    ) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val a = animA.dp.toPx()
        val b = animB.dp.toPx()
        val strokePx = (1.5f * scale.coerceAtLeast(0.75f)).dp.toPx()

        // Inner horizontal line anchored to current b (or crossing rule at ±14dp when IN_PRAYER_TIME)
        val innerHalf = if (state == DayGlyphState.IN_PRAYER_TIME) {
            (14f * scale).dp.toPx().coerceAtMost(this.size.width / 2f)
        } else {
            b
        }
        val innerColor = if (state == DayGlyphState.IN_PRAYER_TIME) accentColor else ruleColor
        drawLine(
            color = innerColor,
            start = Offset(c.x - innerHalf, c.y),
            end = Offset(c.x + innerHalf, c.y),
            strokeWidth = (1.1f * scale.coerceAtLeast(0.75f)).dp.toPx(),
            cap = StrokeCap.Butt
        )

        // Four-cubic outline
        path.reset()
        path.moveTo(c.x, c.y - a)
        path.cubicTo(c.x + CIRCLE_K * b, c.y - a, c.x + b, c.y - CIRCLE_K * a, c.x + b, c.y)
        path.cubicTo(c.x + b, c.y + CIRCLE_K * a, c.x + CIRCLE_K * b, c.y + a, c.x, c.y + a)
        path.cubicTo(c.x - CIRCLE_K * b, c.y + a, c.x - b, c.y + CIRCLE_K * a, c.x - b, c.y)
        path.cubicTo(c.x - b, c.y - CIRCLE_K * a, c.x - CIRCLE_K * b, c.y - a, c.x, c.y - a)
        path.close()

        drawPath(
            path = path,
            color = outlineColor,
            style = Stroke(width = strokePx)
        )
    }
}
