package com.example.ime

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.example.ui.theme.BanglaBodyFontFamily

private val standaloneBanglaMarks = setOf(
    "া", "ি", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ",
    "ং", "ঃ", "ঁ", "্", "্য", "্র", "্ব",
)

/**
 * Renders key glyphs without the unwanted Unicode dotted circle (◌) on standalone
 * Bangla vowel signs (কার) and diacritics, matching Ridmik Keyboard's clean keycaps.
 */
@Composable
fun KeyCharacterLabel(
    text: String,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    if (text !in standaloneBanglaMarks) {
        Text(
            text = text,
            color = color,
            fontFamily = BanglaBodyFontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier,
        )
        return
    }

    val boxDp = with(LocalDensity.current) { (fontSize * 1.18f).toDp() }
    val strokeMultiplier = when (fontWeight) {
        FontWeight.Bold -> 1.15f
        FontWeight.SemiBold -> 1.06f
        else -> 0.96f
    }

    Canvas(modifier = modifier.size(boxDp)) {
        val w = size.width
        val h = size.height
        val strokePx = (size.minDimension * 0.088f * strokeMultiplier).coerceAtLeast(1.4f)
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (text) {
            "া" -> drawAaKar(w, h, color, stroke)
            "ি" -> drawIKar(w, h, color, stroke, strokePx)
            "ী" -> drawIiKar(w, h, color, stroke, strokePx)
            "ু" -> drawUKar(w, h, color, stroke, strokePx)
            "ূ" -> drawUuKar(w, h, color, stroke, strokePx)
            "ৃ" -> drawRiKar(w, h, color, stroke)
            "ে" -> drawEKar(w, h, color, stroke, strokePx)
            "ৈ" -> drawOiKar(w, h, color, stroke, strokePx)
            "ো" -> drawOKar(w, h, color, stroke, strokePx)
            "ৌ" -> drawOuKar(w, h, color, stroke, strokePx)
            "ং" -> drawOnusshar(w, h, color, stroke)
            "ঃ" -> drawBisarga(w, h, color, stroke)
            "ঁ" -> drawChandrabindu(w, h, color, stroke, strokePx)
            "্" -> drawHasanta(w, h, color, stroke)
            "্য" -> drawJophola(w, h, color, stroke, strokePx)
            "্র" -> drawRaphala(w, h, color, stroke)
            "্ব" -> drawBophola(w, h, color, stroke)
        }
    }
}

private fun DrawScope.drawAaKar(w: Float, h: Float, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(w * 0.34f, h * 0.34f)
        lineTo(w * 0.34f, h * 0.25f)
        lineTo(w * 0.70f, h * 0.25f)
        moveTo(w * 0.53f, h * 0.25f)
        lineTo(w * 0.53f, h * 0.80f)
    }
    drawPath(path, color = color, style = stroke)
}

private fun DrawScope.drawIKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    val path = Path().apply {
        moveTo(w * 0.24f, h * 0.30f)
        lineTo(w * 0.44f, h * 0.30f)
        moveTo(w * 0.35f, h * 0.30f)
        lineTo(w * 0.35f, h * 0.80f)
        moveTo(w * 0.35f, h * 0.30f)
        cubicTo(
            w * 0.37f, h * 0.04f,
            w * 0.74f, h * 0.04f,
            w * 0.76f, h * 0.26f,
        )
    }
    drawPath(path, color = color, style = stroke)
    drawCircle(color = color, radius = strokePx * 0.65f, center = Offset(w * 0.74f, h * 0.27f))
}

private fun DrawScope.drawIiKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    val path = Path().apply {
        moveTo(w * 0.48f, h * 0.30f)
        lineTo(w * 0.72f, h * 0.30f)
        moveTo(w * 0.61f, h * 0.30f)
        lineTo(w * 0.61f, h * 0.80f)
        moveTo(w * 0.61f, h * 0.30f)
        cubicTo(
            w * 0.59f, h * 0.04f,
            w * 0.26f, h * 0.06f,
            w * 0.24f, h * 0.25f,
        )
    }
    drawPath(path, color = color, style = stroke)
    drawCircle(color = color, radius = strokePx * 0.65f, center = Offset(w * 0.26f, h * 0.26f))
}

private fun DrawScope.drawUKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    val path = Path().apply {
        moveTo(w * 0.44f, h * 0.50f)
        cubicTo(
            w * 0.60f, h * 0.50f,
            w * 0.58f, h * 0.72f,
            w * 0.40f, h * 0.72f,
        )
        cubicTo(
            w * 0.28f, h * 0.72f,
            w * 0.32f, h * 0.58f,
            w * 0.48f, h * 0.64f,
        )
        lineTo(w * 0.70f, h * 0.80f)
    }
    drawPath(path, color = color, style = stroke)
    drawCircle(color = color, radius = strokePx * 0.55f, center = Offset(w * 0.43f, h * 0.52f))
}

private fun DrawScope.drawUuKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    val path = Path().apply {
        moveTo(w * 0.45f, h * 0.48f)
        cubicTo(
            w * 0.28f, h * 0.52f,
            w * 0.30f, h * 0.68f,
            w * 0.48f, h * 0.66f,
        )
        cubicTo(
            w * 0.66f, h * 0.64f,
            w * 0.64f, h * 0.80f,
            w * 0.36f, h * 0.78f,
        )
        lineTo(w * 0.72f, h * 0.84f)
    }
    drawPath(path, color = color, style = stroke)
    drawCircle(color = color, radius = strokePx * 0.55f, center = Offset(w * 0.45f, h * 0.49f))
}

private fun DrawScope.drawRiKar(w: Float, h: Float, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(w * 0.64f, h * 0.56f)
        lineTo(w * 0.34f, h * 0.69f)
        lineTo(w * 0.66f, h * 0.82f)
    }
    drawPath(path, color = color, style = stroke)
}

private fun DrawScope.drawEKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    drawEKarAt(xOffset = 0f, scaleX = 1f, w = w, h = h, color = color, stroke = stroke, strokePx = strokePx)
}

private fun DrawScope.drawEKarAt(
    xOffset: Float,
    scaleX: Float,
    w: Float,
    h: Float,
    color: Color,
    stroke: Stroke,
    strokePx: Float,
) {
    fun px(x: Float) = w * (xOffset + x * scaleX)
    val path = Path().apply {
        moveTo(px(0.56f), h * 0.38f)
        cubicTo(
            px(0.56f), h * 0.22f,
            px(0.32f), h * 0.28f,
            px(0.32f), h * 0.52f,
        )
        cubicTo(
            px(0.32f), h * 0.72f,
            px(0.48f), h * 0.76f,
            px(0.68f), h * 0.78f,
        )
    }
    drawPath(path, color = color, style = stroke)
    drawCircle(color = color, radius = strokePx * 0.75f, center = Offset(px(0.56f), h * 0.38f))
}

private fun DrawScope.drawOiKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    drawEKarAt(xOffset = 0.04f, scaleX = 0.94f, w = w, h = h, color = color, stroke = stroke, strokePx = strokePx)
    val crest = Path().apply {
        moveTo(w * 0.44f, h * 0.28f)
        cubicTo(
            w * 0.28f, h * 0.20f,
            w * 0.44f, h * 0.04f,
            w * 0.66f, h * 0.16f,
        )
    }
    drawPath(crest, color = color, style = stroke)
}

private fun DrawScope.drawOKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    drawEKarAt(xOffset = -0.02f, scaleX = 0.68f, w = w, h = h, color = color, stroke = stroke, strokePx = strokePx)
    val bar = Path().apply {
        moveTo(w * 0.54f, h * 0.33f)
        lineTo(w * 0.54f, h * 0.25f)
        lineTo(w * 0.80f, h * 0.25f)
        moveTo(w * 0.68f, h * 0.25f)
        lineTo(w * 0.68f, h * 0.80f)
    }
    drawPath(bar, color = color, style = stroke)
}

private fun DrawScope.drawOuKar(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    drawEKarAt(xOffset = -0.02f, scaleX = 0.65f, w = w, h = h, color = color, stroke = stroke, strokePx = strokePx)
    val bar = Path().apply {
        moveTo(w * 0.52f, h * 0.28f)
        lineTo(w * 0.74f, h * 0.28f)
        moveTo(w * 0.62f, h * 0.28f)
        lineTo(w * 0.62f, h * 0.80f)
        moveTo(w * 0.62f, h * 0.28f)
        cubicTo(
            w * 0.66f, h * 0.08f,
            w * 0.84f, h * 0.08f,
            w * 0.82f, h * 0.24f,
        )
    }
    drawPath(bar, color = color, style = stroke)
}

private fun DrawScope.drawOnusshar(w: Float, h: Float, color: Color, stroke: Stroke) {
    drawCircle(
        color = color,
        radius = w * 0.14f,
        center = Offset(w * 0.52f, h * 0.34f),
        style = stroke,
    )
    val tail = Path().apply {
        moveTo(w * 0.44f, h * 0.48f)
        cubicTo(
            w * 0.42f, h * 0.62f,
            w * 0.54f, h * 0.66f,
            w * 0.66f, h * 0.78f,
        )
    }
    drawPath(tail, color = color, style = stroke)
}

private fun DrawScope.drawBisarga(w: Float, h: Float, color: Color, stroke: Stroke) {
    drawCircle(
        color = color,
        radius = w * 0.12f,
        center = Offset(w * 0.50f, h * 0.34f),
        style = stroke,
    )
    drawCircle(
        color = color,
        radius = w * 0.12f,
        center = Offset(w * 0.50f, h * 0.66f),
        style = stroke,
    )
}

private fun DrawScope.drawChandrabindu(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    drawCircle(
        color = color,
        radius = strokePx * 0.90f,
        center = Offset(w * 0.50f, h * 0.25f),
    )
    val arc = Path().apply {
        moveTo(w * 0.22f, h * 0.36f)
        cubicTo(
            w * 0.34f, h * 0.56f,
            w * 0.66f, h * 0.56f,
            w * 0.78f, h * 0.36f,
        )
    }
    drawPath(arc, color = color, style = stroke)
}

private fun DrawScope.drawHasanta(w: Float, h: Float, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(w * 0.34f, h * 0.56f)
        lineTo(w * 0.68f, h * 0.80f)
    }
    drawPath(path, color = color, style = stroke)
}

private fun DrawScope.drawJophola(w: Float, h: Float, color: Color, stroke: Stroke, strokePx: Float) {
    val path = Path().apply {
        moveTo(w * 0.24f, h * 0.34f)
        cubicTo(
            w * 0.24f, h * 0.20f,
            w * 0.44f, h * 0.24f,
            w * 0.48f, h * 0.38f,
        )
        moveTo(w * 0.44f, h * 0.26f)
        lineTo(w * 0.74f, h * 0.26f)
        moveTo(w * 0.60f, h * 0.26f)
        lineTo(w * 0.60f, h * 0.78f)
    }
    drawPath(path, color = color, style = stroke)
    drawCircle(color = color, radius = strokePx * 0.65f, center = Offset(w * 0.25f, h * 0.35f))
}

private fun DrawScope.drawRaphala(w: Float, h: Float, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(w * 0.28f, h * 0.66f)
        cubicTo(
            w * 0.42f, h * 0.54f,
            w * 0.58f, h * 0.66f,
            w * 0.72f, h * 0.72f,
        )
    }
    drawPath(path, color = color, style = stroke)
}

private fun DrawScope.drawBophola(w: Float, h: Float, color: Color, stroke: Stroke) {
    val path = Path().apply {
        moveTo(w * 0.36f, h * 0.54f)
        lineTo(w * 0.66f, h * 0.54f)
        lineTo(w * 0.66f, h * 0.82f)
        lineTo(w * 0.38f, h * 0.68f)
        close()
    }
    drawPath(path, color = color, style = stroke)
}
