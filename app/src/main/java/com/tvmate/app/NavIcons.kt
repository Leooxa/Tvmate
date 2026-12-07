package com.tvmate.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** The pictures of the side menu, drawn as simple outlines so no icon library is needed. */
internal enum class NavIcon { SEARCH, TV, MOVIES, SHOWS, SETTINGS, STAR, STAR_FILLED, PLAYLIST_ADD, GUIDE, HISTORY, TRASH, CHEVRON_DOWN,
    LIST, VIDEO, AUDIO, SUBTITLES, ASPECT, SLEEP, INFO, PLAY }

@Composable
internal fun NavIconView(icon: NavIcon, color: Color, size: Dp = 26.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val s = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (icon) {
            NavIcon.SEARCH -> {
                drawCircle(color, radius = w * 0.29f, center = Offset(w * 0.42f, w * 0.42f), style = s)
                drawLine(color, Offset(w * 0.63f, w * 0.63f), Offset(w * 0.88f, w * 0.88f), s.width, StrokeCap.Round)
            }
            NavIcon.TV -> {
                drawRoundRect(color, Offset(w * 0.08f, w * 0.16f), Size(w * 0.84f, w * 0.56f), CornerRadius(w * 0.06f), style = s)
                drawLine(color, Offset(w * 0.32f, w * 0.86f), Offset(w * 0.68f, w * 0.86f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.5f, w * 0.72f), Offset(w * 0.5f, w * 0.86f), s.width, StrokeCap.Round)
            }
            NavIcon.MOVIES -> {
                // a clapperboard
                drawRoundRect(color, Offset(w * 0.1f, w * 0.38f), Size(w * 0.8f, w * 0.48f), CornerRadius(w * 0.05f), style = s)
                drawLine(color, Offset(w * 0.1f, w * 0.38f), Offset(w * 0.86f, w * 0.2f), s.width, StrokeCap.Round)
                for (i in 0..2) {
                    val x = w * (0.28f + i * 0.2f)
                    drawLine(color, Offset(x, w * 0.34f), Offset(x + w * 0.08f, w * 0.24f), s.width * 0.8f, StrokeCap.Round)
                }
            }
            NavIcon.SHOWS -> {
                // stacked screens with a play sign
                drawRoundRect(color, Offset(w * 0.24f, w * 0.12f), Size(w * 0.66f, w * 0.62f), CornerRadius(w * 0.05f), style = s)
                drawLine(color, Offset(w * 0.1f, w * 0.28f), Offset(w * 0.1f, w * 0.88f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.1f, w * 0.88f), Offset(w * 0.74f, w * 0.88f), s.width, StrokeCap.Round)
                val p = Path().apply {
                    moveTo(w * 0.47f, w * 0.29f); lineTo(w * 0.69f, w * 0.43f); lineTo(w * 0.47f, w * 0.57f); close()
                }
                drawPath(p, color)
            }
            NavIcon.SETTINGS -> gear(color, w)
            NavIcon.STAR -> drawPath(star(w), color, style = s)
            NavIcon.STAR_FILLED -> drawPath(star(w), color)
            NavIcon.PLAYLIST_ADD -> {
                // three lines of a list and a plus
                val h = w * 0.085f
                drawRect(color, Offset(w * 0.04f, w * 0.18f), Size(w * 0.58f, h))
                drawRect(color, Offset(w * 0.04f, w * 0.38f), Size(w * 0.58f, h))
                drawRect(color, Offset(w * 0.04f, w * 0.58f), Size(w * 0.38f, h))
                drawRect(color, Offset(w * 0.52f, w * 0.58f), Size(w * 0.44f, h))
                drawRect(color, Offset(w * 0.74f - h / 2, w * 0.4f), Size(h, w * 0.44f))
            }
            NavIcon.GUIDE -> {
                // a list: small squares and bars, three rows
                for (i in 0..2) {
                    val y = w * (0.14f + i * 0.26f)
                    drawRect(color, Offset(w * 0.06f, y), Size(w * 0.2f, w * 0.18f))
                    drawRect(color, Offset(w * 0.32f, y), Size(w * 0.62f, w * 0.18f))
                }
            }
            NavIcon.HISTORY -> {
                // a clock with an arrow going back round it
                drawArc(
                    color, startAngle = 200f, sweepAngle = 300f, useCenter = false,
                    topLeft = Offset(w * 0.14f, w * 0.12f), size = Size(w * 0.76f, w * 0.76f), style = s
                )
                val head = Path().apply {
                    moveTo(w * 0.02f, w * 0.40f); lineTo(w * 0.30f, w * 0.40f); lineTo(w * 0.14f, w * 0.62f); close()
                }
                drawPath(head, color)
                drawLine(color, Offset(w * 0.52f, w * 0.30f), Offset(w * 0.52f, w * 0.52f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.52f, w * 0.52f), Offset(w * 0.68f, w * 0.62f), s.width, StrokeCap.Round)
            }
            NavIcon.TRASH -> {
                drawRect(color, Offset(w * 0.18f, w * 0.14f), Size(w * 0.64f, w * 0.08f))
                drawRect(color, Offset(w * 0.40f, w * 0.06f), Size(w * 0.20f, w * 0.08f))
                drawRoundRect(color, Offset(w * 0.24f, w * 0.26f), Size(w * 0.52f, w * 0.68f), CornerRadius(w * 0.05f))
            }
            NavIcon.LIST -> {
                for (i in 0..2) {
                    val y = w * (0.24f + i * 0.26f)
                    drawCircle(color, w * 0.05f, Offset(w * 0.14f, y))
                    drawLine(color, Offset(w * 0.3f, y), Offset(w * 0.9f, y), s.width, StrokeCap.Round)
                }
            }
            NavIcon.VIDEO -> {
                // a camera: body and lens
                drawRoundRect(color, Offset(w * 0.06f, w * 0.26f), Size(w * 0.6f, w * 0.48f), CornerRadius(w * 0.06f), style = s)
                val lens = Path().apply {
                    moveTo(w * 0.66f, w * 0.44f); lineTo(w * 0.94f, w * 0.28f); lineTo(w * 0.94f, w * 0.72f); lineTo(w * 0.66f, w * 0.56f); close()
                }
                drawPath(lens, color, style = s)
            }
            NavIcon.AUDIO -> {
                // a speaker with two waves
                val body = Path().apply {
                    moveTo(w * 0.08f, w * 0.38f); lineTo(w * 0.26f, w * 0.38f); lineTo(w * 0.48f, w * 0.18f)
                    lineTo(w * 0.48f, w * 0.82f); lineTo(w * 0.26f, w * 0.62f); lineTo(w * 0.08f, w * 0.62f); close()
                }
                drawPath(body, color)
                drawArc(color, -45f, 90f, false, Offset(w * 0.4f, w * 0.3f), Size(w * 0.4f, w * 0.4f), style = s)
                drawArc(color, -45f, 90f, false, Offset(w * 0.34f, w * 0.14f), Size(w * 0.64f, w * 0.72f), style = s)
            }
            NavIcon.SUBTITLES -> {
                drawRoundRect(color, Offset(w * 0.06f, w * 0.2f), Size(w * 0.88f, w * 0.6f), CornerRadius(w * 0.08f), style = s)
                drawLine(color, Offset(w * 0.2f, w * 0.44f), Offset(w * 0.44f, w * 0.44f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.54f, w * 0.44f), Offset(w * 0.8f, w * 0.44f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.2f, w * 0.6f), Offset(w * 0.62f, w * 0.6f), s.width, StrokeCap.Round)
            }
            NavIcon.ASPECT -> {
                drawRoundRect(color, Offset(w * 0.06f, w * 0.2f), Size(w * 0.88f, w * 0.6f), CornerRadius(w * 0.06f), style = s)
                drawLine(color, Offset(w * 0.2f, w * 0.34f), Offset(w * 0.2f, w * 0.48f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.2f, w * 0.34f), Offset(w * 0.34f, w * 0.34f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.8f, w * 0.66f), Offset(w * 0.8f, w * 0.52f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.8f, w * 0.66f), Offset(w * 0.66f, w * 0.66f), s.width, StrokeCap.Round)
            }
            NavIcon.SLEEP -> {
                // a crescent moon
                val moon = Path().apply {
                    addOval(Rect(center = Offset(w * 0.48f, w * 0.5f), radius = w * 0.36f))
                }
                val cut = Path().apply {
                    addOval(Rect(center = Offset(w * 0.68f, w * 0.36f), radius = w * 0.3f))
                }
                drawPath(Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, moon, cut), color)
            }
            NavIcon.INFO -> {
                drawCircle(color, w * 0.42f, Offset(w / 2, w / 2), style = s)
                drawLine(color, Offset(w * 0.5f, w * 0.44f), Offset(w * 0.5f, w * 0.72f), s.width, StrokeCap.Round)
                drawCircle(color, w * 0.055f, Offset(w * 0.5f, w * 0.3f))
            }
            NavIcon.PLAY -> {
                val p = Path().apply { moveTo(w * 0.26f, w * 0.14f); lineTo(w * 0.86f, w * 0.5f); lineTo(w * 0.26f, w * 0.86f); close() }
                drawPath(p, color)
            }
            NavIcon.CHEVRON_DOWN -> {
                drawLine(color, Offset(w * 0.2f, w * 0.36f), Offset(w * 0.5f, w * 0.64f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.5f, w * 0.64f), Offset(w * 0.8f, w * 0.36f), s.width, StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.gear(color: Color, w: Float) {
    val c = Offset(w / 2, w / 2)
    val teeth = 8
    val path = Path()
    for (i in 0 until teeth * 2) {
        val r = if (i % 2 == 0) w * 0.46f else w * 0.34f
        val a1 = Math.PI * 2 * i / (teeth * 2) - Math.PI / (teeth * 2)
        val a2 = Math.PI * 2 * (i + 1) / (teeth * 2) - Math.PI / (teeth * 2)
        val p1 = Offset(c.x + (r * cos(a1)).toFloat(), c.y + (r * sin(a1)).toFloat())
        val p2 = Offset(c.x + (r * cos(a2)).toFloat(), c.y + (r * sin(a2)).toFloat())
        if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
        path.lineTo(p2.x, p2.y)
    }
    path.close()
    // the hole in the middle
    path.addOval(Rect(center = c, radius = w * 0.15f))
    path.fillType = PathFillType.EvenOdd
    drawPath(path, color)
}

private fun star(w: Float): Path = Path().apply {
    val c = w / 2
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) w * 0.46f else w * 0.2f
        val a = -Math.PI / 2 + Math.PI * i / 5
        val x = c + (r * cos(a)).toFloat()
        val y = c + (r * sin(a)).toFloat() + w * 0.04f
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
