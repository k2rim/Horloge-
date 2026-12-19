package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockSettings
import com.example.data.TimerPhase
import com.example.data.TimerUiState
import com.example.data.defaultTimerPresets
import com.example.ui.components.HapticAndToneHelper
import com.example.ui.theme.HorlogeThemeExtras
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.util.TimeFormatters
import java.util.TimeZone

@Composable
fun TimerScreen(
    state: TimerUiState,
    settings: ClockSettings,
    onSelectPreset: (Long) -> Unit,
    onAdjustDuration: (Long) -> Unit,
    onStartOrPause: () -> Unit,
    onAddOneMinute: () -> Unit,
    onReset: () -> Unit,
    onDismissFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors
    val localTz = remember { TimeZone.getDefault() }

    val progress = if (state.configuredDurationMillis > 0L) {
        (state.remainingMillis.toFloat() / state.configuredDurationMillis.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val formattedTime = remember(state.remainingMillis) {
        TimeFormatters.formatTimer(state.remainingMillis)
    }
    val endClockText = remember(state.expectedEndWallMillis, settings.is24HourFormat, localTz) {
        state.expectedEndWallMillis?.let {
            TimeFormatters.formatCompactTime(
                millis = it,
                timeZone = localTz,
                is24Hour = settings.is24HourFormat,
                showSeconds = false
            )
        }
    }

    val totalSec = state.configuredDurationMillis / 1000L
    val cfgHours = (totalSec / 3600L).toInt()
    val cfgMinutes = ((totalSec % 3600L) / 60L).toInt()
    val cfgSeconds = (totalSec % 60L).toInt()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.timer_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = OutfitFontFamily),
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.timer_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = extra.mutedText
            )
        }

        AnimatedVisibility(
            visible = state.phase == TimerPhase.FINISHED,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .testTag("timer_finished_banner"),
                shape = RoundedCornerShape(18.dp),
                color = colorScheme.primaryContainer,
                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.timer_finished_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.timer_finished_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Countdown circular gauge
        Box(
            modifier = Modifier
                .widthIn(max = 264.dp)
                .fillMaxWidth(0.76f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            val arcColor = when (state.phase) {
                TimerPhase.FINISHED -> extra.alertRed
                TimerPhase.PAUSED -> colorScheme.secondary
                else -> colorScheme.primary
            }
            val trackColor = colorScheme.surfaceVariant

            Canvas(modifier = Modifier.fillMaxSize()) {
                val diameter = size.minDimension
                val radius = diameter / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val ringRadius = radius * 0.88f
                val strokeW = diameter * 0.042f

                drawCircle(
                    color = trackColor,
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = strokeW)
                )
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = if (formattedTime.length > 5) 36.sp else 50.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (state.phase == TimerPhase.FINISHED) extra.alertRed else colorScheme.onSurface,
                    modifier = Modifier.testTag("timer_readout")
                )

                if (endClockText != null && state.phase == TimerPhase.RUNNING) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = stringResource(R.string.timer_end_at, endClockText),
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.mutedText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Quick controls
        Row(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.phase == TimerPhase.FINISHED) {
                OutlinedButton(
                    onClick = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        onDismissFinished()
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("timer_dismiss_button")
                ) {
                    Text(text = stringResource(R.string.timer_dismiss))
                }
                Button(
                    onClick = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        onStartOrPause()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("timer_restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.timer_restart))
                }
            } else {
                OutlinedButton(
                    onClick = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        if (state.phase == TimerPhase.RUNNING || state.phase == TimerPhase.PAUSED) {
                            onAddOneMinute()
                        } else {
                            onReset()
                        }
                    },
                    enabled = state.phase != TimerPhase.IDLE || state.remainingMillis != state.configuredDurationMillis,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extra.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("timer_secondary_button")
                ) {
                    Text(
                        text = if (state.phase == TimerPhase.IDLE) {
                            stringResource(R.string.timer_reset)
                        } else {
                            stringResource(R.string.timer_add_minute)
                        }
                    )
                }

                Button(
                    onClick = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        onStartOrPause()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.phase == TimerPhase.RUNNING) colorScheme.secondaryContainer else colorScheme.primary,
                        contentColor = if (state.phase == TimerPhase.RUNNING) colorScheme.secondary else colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(52.dp)
                        .testTag("timer_start_pause_button")
                ) {
                    Icon(
                        imageVector = if (state.phase == TimerPhase.RUNNING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (state.phase) {
                            TimerPhase.RUNNING -> stringResource(R.string.timer_pause)
                            TimerPhase.PAUSED -> stringResource(R.string.timer_resume)
                            else -> stringResource(R.string.timer_start)
                        }
                    )
                }
            }
        }

        if (state.phase == TimerPhase.PAUSED) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                    onReset()
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, extra.border),
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("timer_reset_paused_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.timer_reset))
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Fine duration stepper card (visible when IDLE)
        AnimatedVisibility(visible = state.phase == TimerPhase.IDLE) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, extra.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DurationStepperColumn(
                        label = stringResource(R.string.timer_hours),
                        value = cfgHours,
                        onIncrement = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onAdjustDuration(3_600_000L)
                        },
                        onDecrement = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onAdjustDuration(-3_600_000L)
                        },
                        tagPrefix = "timer_hours"
                    )
                    DurationStepperColumn(
                        label = stringResource(R.string.timer_minutes),
                        value = cfgMinutes,
                        onIncrement = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onAdjustDuration(60_000L)
                        },
                        onDecrement = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onAdjustDuration(-60_000L)
                        },
                        tagPrefix = "timer_minutes"
                    )
                    DurationStepperColumn(
                        label = stringResource(R.string.timer_seconds),
                        value = cfgSeconds,
                        onIncrement = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onAdjustDuration(10_000L)
                        },
                        onDecrement = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onAdjustDuration(-10_000L)
                        },
                        tagPrefix = "timer_seconds"
                    )
                }
            }
        }

        // Quick preset chips
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.timer_presets_title),
                style = MaterialTheme.typography.titleSmall,
                color = extra.mutedText
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                defaultTimerPresets.forEach { preset ->
                    val selected = state.configuredDurationMillis == preset.durationMillis &&
                        state.phase == TimerPhase.IDLE
                    FilterChip(
                        selected = selected,
                        onClick = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onSelectPreset(preset.durationMillis)
                        },
                        label = {
                            Text(
                                text = preset.label,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorScheme.primaryContainer,
                            selectedLabelColor = colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = extra.border,
                            selectedBorderColor = colorScheme.primary.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.testTag("timer_preset_${preset.durationMillis}")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DurationStepperColumn(
    label: String,
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    tagPrefix: String
) {
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onIncrement,
            modifier = Modifier.testTag("${tagPrefix}_inc")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.timer_increase_desc),
                tint = colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = String.format("%02d", value),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontFeatureSettings = "tnum"
            ),
            color = colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = extra.mutedText
        )
        IconButton(
            onClick = onDecrement,
            modifier = Modifier.testTag("${tagPrefix}_dec")
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.timer_decrease_desc),
                tint = extra.mutedText,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
