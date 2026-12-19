package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.theme.HorlogeThemeExtras
import androidx.compose.material3.MaterialTheme
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SwissClockDial(
    nowMillis: Long,
    sweepSecondHand: Boolean,
    showSeconds: Boolean,
    dayProgressFraction: Float,
    dayNumber: String,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    timeZone: TimeZone = TimeZone.getDefault()
) {
    val context = LocalContext.current
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme

    val outfitTypeface: Typeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.outfit) ?: Typeface.DEFAULT_BOLD
    }
    val monoTypeface: Typeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
    }

    val calendar = remember { Calendar.getInstance() }
    calendar.timeZone = timeZone
    calendar.timeInMillis = nowMillis

    val hours = calendar.get(Calendar.HOUR_OF_DAY) % 12
    val minutes = calendar.get(Calendar.MINUTE)
    val seconds = calendar.get(Calendar.SECOND)
    val millis = calendar.get(Calendar.MILLISECOND)

    val effectiveSeconds = if (sweepSecondHand) {
        seconds + millis / 1000f
    } else {
        seconds.toFloat()
    }
    val effectiveMinutes = minutes + effectiveSeconds / 60f
    val effectiveHours = hours + effectiveMinutes / 60f

    val secondAngle = effectiveSeconds * 6f
    val minuteAngle = effectiveMinutes * 6f
    val hourAngle = effectiveHours * 30f

    val numeralColor = colorScheme.onSurface
    val accentColor = colorScheme.primary
    val secondaryColor = colorScheme.secondary
    val mutedColor = extra.mutedText
    val subtleColor = extra.subtleText
    val faceInner = extra.dialFaceInner
    val faceOuter = extra.dialFaceOuter
    val bezelLight = extra.dialBezelLight
    val bezelDark = extra.dialBezelDark
    val handPrimary = extra.handPrimary
    val handSecond = extra.handSecond
    val surfaceBg = colorScheme.surface

    val numeralPaint = remember(numeralColor, outfitTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = numeralColor.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = outfitTypeface
        }
    }
    val brandPaint = remember(mutedColor, outfitTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = outfitTypeface
            letterSpacing = 0.24f
        }
    }
    val datePaint = remember(numeralColor, monoTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = numeralColor.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(monoTypeface, Typeface.BOLD)
        }
    }
    val subLabelPaint = remember(subtleColor, monoTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subtleColor.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = monoTypeface
        }
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val diameter = size.minDimension
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer ambient halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        val bezelOuterRadius = radius * 0.96f
        val bezelWidth = radius * 0.055f
        val dialRadius = bezelOuterRadius - bezelWidth

        // Machined outer bezel ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(bezelLight, bezelDark, bezelLight.copy(alpha = 0.7f)),
                start = Offset(center.x - bezelOuterRadius, center.y - bezelOuterRadius),
                end = Offset(center.x + bezelOuterRadius, center.y + bezelOuterRadius)
            ),
            radius = bezelOuterRadius,
            center = center
        )

        // Thin chamfered gold ring accent on bezel inner edge
        drawCircle(
            color = accentColor.copy(alpha = 0.55f),
            radius = dialRadius + bezelWidth * 0.18f,
            center = center,
            style = Stroke(width = (diameter * 0.004f).coerceAtLeast(1.2f))
        )

        // Recessed dial face with subtle radial gradient
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(faceInner, faceOuter),
                center = Offset(center.x, center.y - dialRadius * 0.18f),
                radius = dialRadius * 1.15f
            ),
            radius = dialRadius,
            center = center
        )

        // Subtle guilloché concentric rings
        drawCircle(
            color = subtleColor.copy(alpha = 0.12f),
            radius = dialRadius * 0.78f,
            center = center,
            style = Stroke(width = 1f)
        )
        drawCircle(
            color = subtleColor.copy(alpha = 0.08f),
            radius = dialRadius * 0.52f,
            center = center,
            style = Stroke(width = 1f)
        )

        // Outer railroad minute ring
        val trackOuter = dialRadius * 0.94f
        val trackInner = dialRadius * 0.89f
        drawCircle(
            color = mutedColor.copy(alpha = 0.22f),
            radius = trackOuter,
            center = center,
            style = Stroke(width = 1.2f)
        )

        // 60 Precision ticks
        for (i in 0 until 60) {
            val angleRad = (i * 6.0 - 90.0) * (PI / 180.0)
            val cosA = cos(angleRad).toFloat()
            val sinA = sin(angleRad).toFloat()
            val isHour = i % 5 == 0
            val isCardinal = i % 15 == 0

            val startR = trackOuter
            val endR = when {
                isCardinal -> dialRadius * 0.78f
                isHour -> dialRadius * 0.81f
                else -> trackInner
            }
            val strokeW = when {
                isCardinal -> diameter * 0.012f
                isHour -> diameter * 0.008f
                else -> diameter * 0.0032f
            }
            val tickColor = when {
                isCardinal -> accentColor
                isHour -> numeralColor.copy(alpha = 0.88f)
                else -> mutedColor.copy(alpha = 0.45f)
            }

            if (i == 0) {
                // Iconic double baton at 12 o'clock
                val perpX = -sinA * diameter * 0.011f
                val perpY = cosA * diameter * 0.011f
                drawLine(
                    color = accentColor,
                    start = Offset(center.x + cosA * startR + perpX, center.y + sinA * startR + perpY),
                    end = Offset(center.x + cosA * endR + perpX, center.y + sinA * endR + perpY),
                    strokeWidth = strokeW * 0.65f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accentColor,
                    start = Offset(center.x + cosA * startR - perpX, center.y + sinA * startR - perpY),
                    end = Offset(center.x + cosA * endR - perpX, center.y + sinA * endR - perpY),
                    strokeWidth = strokeW * 0.65f,
                    cap = StrokeCap.Round
                )
            } else {
                drawLine(
                    color = tickColor,
                    start = Offset(center.x + cosA * startR, center.y + sinA * startR),
                    end = Offset(center.x + cosA * endR, center.y + sinA * endR),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }

        // Cardinal numerals: 12, 6, 9 (3 o'clock is the luxury date aperture!)
        numeralPaint.textSize = diameter * 0.072f
        val numeralOffsetR = dialRadius * 0.66f
        val fontMetrics = numeralPaint.fontMetrics
        val baselineAdjust = -(fontMetrics.ascent + fontMetrics.descent) / 2f

        drawContext.canvas.nativeCanvas.drawText(
            "12",
            center.x,
            center.y - numeralOffsetR + baselineAdjust,
            numeralPaint
        )
        drawContext.canvas.nativeCanvas.drawText(
            "9",
            center.x - numeralOffsetR,
            center.y + baselineAdjust,
            numeralPaint
        )
        drawContext.canvas.nativeCanvas.drawText(
            "6",
            center.x,
            center.y + numeralOffsetR + baselineAdjust,
            numeralPaint
        )

        // Subtle horological signature below 12 o'clock
        brandPaint.textSize = diameter * 0.025f
        drawContext.canvas.nativeCanvas.drawText(
            "HORLOGE",
            center.x,
            center.y - dialRadius * 0.36f,
            brandPaint
        )
        subLabelPaint.textSize = diameter * 0.020f
        drawContext.canvas.nativeCanvas.drawText(
            "CHRONOMÈTRE",
            center.x,
            center.y - dialRadius * 0.295f,
            subLabelPaint
        )

        // 24h Day Progress Sub-dial at 6 o'clock position
        val subDialCenter = Offset(center.x, center.y + dialRadius * 0.34f)
        val subDialRadius = dialRadius * 0.145f
        drawCircle(
            color = faceOuter.copy(alpha = 0.6f),
            radius = subDialRadius,
            center = subDialCenter
        )
        drawCircle(
            color = mutedColor.copy(alpha = 0.22f),
            radius = subDialRadius,
            center = subDialCenter,
            style = Stroke(width = diameter * 0.008f)
        )
        drawArc(
            color = secondaryColor,
            startAngle = -90f,
            sweepAngle = 360f * dayProgressFraction.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(subDialCenter.x - subDialRadius, subDialCenter.y - subDialRadius),
            size = Size(subDialRadius * 2f, subDialRadius * 2f),
            style = Stroke(width = diameter * 0.0085f, cap = StrokeCap.Round)
        )
        subLabelPaint.textSize = diameter * 0.021f
        val subMetrics = subLabelPaint.fontMetrics
        val pctInt = (dayProgressFraction * 100f).toInt()
        drawContext.canvas.nativeCanvas.drawText(
            "$pctInt%",
            subDialCenter.x,
            subDialCenter.y - (subMetrics.ascent + subMetrics.descent) / 2f,
            subLabelPaint
        )

        // Mechanical Date Aperture Window at 3 o'clock
        val windowWidth = diameter * 0.095f
        val windowHeight = diameter * 0.072f
        val windowCenterX = center.x + dialRadius * 0.62f
        val windowLeft = windowCenterX - windowWidth / 2f
        val windowTop = center.y - windowHeight / 2f
        drawRoundRect(
            color = surfaceBg,
            topLeft = Offset(windowLeft, windowTop),
            size = Size(windowWidth, windowHeight),
            cornerRadius = CornerRadius(diameter * 0.012f, diameter * 0.012f)
        )
        drawRoundRect(
            color = accentColor.copy(alpha = 0.85f),
            topLeft = Offset(windowLeft, windowTop),
            size = Size(windowWidth, windowHeight),
            cornerRadius = CornerRadius(diameter * 0.012f, diameter * 0.012f),
            style = Stroke(width = (diameter * 0.0042f).coerceAtLeast(1.4f))
        )
        datePaint.textSize = diameter * 0.044f
        val dMetrics = datePaint.fontMetrics
        drawContext.canvas.nativeCanvas.drawText(
            dayNumber,
            windowCenterX,
            center.y - (dMetrics.ascent + dMetrics.descent) / 2f,
            datePaint
        )

        // Tapered Dauphine Hour Hand
        drawTaperedHand(
            center = center,
            angleDegrees = hourAngle,
            length = dialRadius * 0.50f,
            tailLength = dialRadius * 0.11f,
            baseHalfWidth = diameter * 0.017f,
            color = handPrimary,
            shadowColor = Color.Black.copy(alpha = 0.30f)
        )

        // Tapered Dauphine Minute Hand
        drawTaperedHand(
            center = center,
            angleDegrees = minuteAngle,
            length = dialRadius * 0.74f,
            tailLength = dialRadius * 0.13f,
            baseHalfWidth = diameter * 0.0125f,
            color = handPrimary,
            shadowColor = Color.Black.copy(alpha = 0.25f)
        )

        // Sweeping or Ticking Second Hand
        if (showSeconds) {
            rotate(degrees = secondAngle, pivot = center) {
                // Subtle shadow
                drawLine(
                    color = Color.Black.copy(alpha = 0.25f),
                    start = Offset(center.x + 2f, center.y + dialRadius * 0.21f + 2f),
                    end = Offset(center.x + 2f, center.y - dialRadius * 0.84f + 2f),
                    strokeWidth = (diameter * 0.0055f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Round
                )
                // Main needle
                drawLine(
                    color = handSecond,
                    start = Offset(center.x, center.y + dialRadius * 0.21f),
                    end = Offset(center.x, center.y - dialRadius * 0.84f),
                    strokeWidth = (diameter * 0.0055f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Round
                )
                // Counterweight disc
                drawCircle(
                    color = handSecond,
                    radius = diameter * 0.014f,
                    center = Offset(center.x, center.y + dialRadius * 0.16f)
                )
            }
        }

        // Center machined brass pinion
        drawCircle(
            color = handPrimary,
            radius = diameter * 0.024f,
            center = center
        )
        drawCircle(
            color = handSecond,
            radius = diameter * 0.013f,
            center = center
        )
        drawCircle(
            color = faceOuter,
            radius = diameter * 0.005f,
            center = center
        )
    }
}

private fun DrawScope.drawTaperedHand(
    center: Offset,
    angleDegrees: Float,
    length: Float,
    tailLength: Float,
    baseHalfWidth: Float,
    color: Color,
    shadowColor: Color
) {
    rotate(degrees = angleDegrees, pivot = center) {
        val shadowPath = Path().apply {
            moveTo(center.x + 3f, center.y - length + 3f)
            lineTo(center.x + baseHalfWidth + 3f, center.y + 3f)
            lineTo(center.x + baseHalfWidth * 0.45f + 3f, center.y + tailLength + 3f)
            lineTo(center.x - baseHalfWidth * 0.45f + 3f, center.y + tailLength + 3f)
            lineTo(center.x - baseHalfWidth + 3f, center.y + 3f)
            close()
        }
        drawPath(path = shadowPath, color = shadowColor)

        val handPath = Path().apply {
            moveTo(center.x, center.y - length)
            lineTo(center.x + baseHalfWidth, center.y)
            lineTo(center.x + baseHalfWidth * 0.45f, center.y + tailLength)
            lineTo(center.x - baseHalfWidth * 0.45f, center.y + tailLength)
            lineTo(center.x - baseHalfWidth, center.y)
            close()
        }
        drawPath(path = handPath, color = color)
    }
}
