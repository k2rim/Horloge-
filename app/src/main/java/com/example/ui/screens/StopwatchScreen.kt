package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockSettings
import com.example.data.StopwatchLap
import com.example.data.StopwatchUiState
import com.example.ui.components.HapticAndToneHelper
import com.example.ui.theme.HorlogeThemeExtras
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.util.TimeFormatters
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StopwatchScreen(
    state: StopwatchUiState,
    settings: ClockSettings,
    onToggle: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors

    val (mainText, centiText) = remember(state.elapsedMillis) {
        TimeFormatters.formatStopwatch(state.elapsedMillis)
    }

    val bestLapId = remember(state.laps) {
        if (state.laps.size >= 2) state.laps.minByOrNull { it.splitMillis }?.number else null
    }
    val slowestLapId = remember(state.laps) {
        if (state.laps.size >= 2) state.laps.maxByOrNull { it.splitMillis }?.number else null
    }

    val sweepFraction = ((state.elapsedMillis % 60_000L) / 60_000f).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 10.dp)
        ) {
            Text(
                text = stringResource(R.string.stopwatch_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = OutfitFontFamily),
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.stopwatch_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = extra.mutedText
            )
        }

        // Precision circular chronograph gauge
        Box(
            modifier = Modifier
                .widthIn(max = 264.dp)
                .fillMaxWidth(0.76f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            val primaryColor = colorScheme.primary
            val trackColor = colorScheme.surfaceVariant
            val mutedColor = extra.mutedText

            Canvas(modifier = Modifier.fillMaxSize()) {
                val diameter = size.minDimension
                val radius = diameter / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val ringRadius = radius * 0.88f
                val strokeWidth = diameter * 0.032f

                // Outer tick ring
                for (i in 0 until 60) {
                    val angle = (i * 6.0 - 90.0) * (PI / 180.0)
                    val isMajor = i % 5 == 0
                    val rStart = radius * 0.99f
                    val rEnd = if (isMajor) radius * 0.93f else radius * 0.96f
                    drawLine(
                        color = if (isMajor) mutedColor.copy(alpha = 0.65f) else mutedColor.copy(alpha = 0.25f),
                        start = Offset(center.x + cos(angle).toFloat() * rStart, center.y + sin(angle).toFloat() * rStart),
                        end = Offset(center.x + cos(angle).toFloat() * rEnd, center.y + sin(angle).toFloat() * rEnd),
                        strokeWidth = if (isMajor) 2.5f else 1.2f,
                        cap = StrokeCap.Round
                    )
                }

                // Base ring
                drawCircle(
                    color = trackColor,
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = strokeWidth)
                )

                // Active elapsed arc
                if (state.elapsedMillis > 0L) {
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * sweepFraction,
                        useCenter = false,
                        topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                        size = Size(ringRadius * 2f, ringRadius * 2f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Orbiting marker dot
                rotate(degrees = 360f * sweepFraction, pivot = center) {
                    drawCircle(
                        color = primaryColor,
                        radius = strokeWidth * 0.72f,
                        center = Offset(center.x, center.y - ringRadius)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.testTag("stopwatch_readout")
                ) {
                    Text(
                        text = mainText,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = if (mainText.length > 5) 30.sp else 40.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = ".$centiText",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 22.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colorScheme.primary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                if (state.laps.isNotEmpty()) {
                    val currentLapSplit = state.elapsedMillis - state.laps.first().totalMillis
                    Text(
                        text = "Tour ${state.laps.size + 1} · ${TimeFormatters.formatStopwatchCompact(currentLapSplit)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.mutedText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Controls row
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.isRunning) {
                OutlinedButton(
                    onClick = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        onLap()
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("stopwatch_lap_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.stopwatch_lap))
                }
            } else {
                OutlinedButton(
                    onClick = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        onReset()
                    },
                    enabled = state.elapsedMillis > 0L || state.laps.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("stopwatch_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.stopwatch_reset))
                }
            }

            Button(
                onClick = {
                    HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                    onToggle()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isRunning) colorScheme.secondaryContainer else colorScheme.primary,
                    contentColor = if (state.isRunning) colorScheme.secondary else colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1.25f)
                    .height(52.dp)
                    .testTag("stopwatch_start_pause_button")
            ) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        state.isRunning -> stringResource(R.string.stopwatch_pause)
                        state.elapsedMillis > 0L -> stringResource(R.string.stopwatch_resume)
                        else -> stringResource(R.string.stopwatch_start)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Laps card
        Surface(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, extra.border)
        ) {
            if (state.laps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.stopwatch_empty_laps),
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.stopwatch_col_lap),
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.subtleText,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(R.string.stopwatch_col_split),
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.subtleText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(R.string.stopwatch_col_total),
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.subtleText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = extra.borderSubtle)

                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.laps, key = { it.number }) { lap ->
                            StopwatchLapRow(
                                lap = lap,
                                isBest = lap.number == bestLapId,
                                isSlowest = lap.number == slowestLapId
                            )
                            HorizontalDivider(
                                color = extra.borderSubtle.copy(alpha = 0.6f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StopwatchLapRow(
    lap: StopwatchLap,
    isBest: Boolean,
    isSlowest: Boolean
) {
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme
    val accentColor = when {
        isBest -> extra.liveGreen
        isSlowest -> extra.alertRed
        else -> colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = String.format("#%02d", lap.number),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontFeatureSettings = "tnum"
                ),
                color = accentColor
            )
            if (isBest || isSlowest) {
                Surface(
                    shape = CircleShape,
                    color = if (isBest) extra.liveGreenContainer else extra.alertRedContainer
                ) {
                    Text(
                        text = stringResource(if (isBest) R.string.stopwatch_best else R.string.stopwatch_slowest),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Text(
            text = TimeFormatters.formatStopwatchCompact(lap.splitMillis),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            ),
            color = accentColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = TimeFormatters.formatStopwatchCompact(lap.totalMillis),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontFeatureSettings = "tnum"
            ),
            color = extra.mutedText,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
