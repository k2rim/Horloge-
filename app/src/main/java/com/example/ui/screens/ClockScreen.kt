package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockDisplayMode
import com.example.data.ClockSettings
import com.example.ui.components.HapticAndToneHelper
import com.example.ui.components.SwissClockDial
import com.example.ui.theme.HorlogeThemeExtras
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.util.LiveDateSnapshot
import com.example.util.TimeFormatters
import java.util.TimeZone

@Composable
fun ClockScreen(
    nowMillis: Long,
    settings: ClockSettings,
    onToggleDisplayMode: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme
    val localTz = remember { TimeZone.getDefault() }
    val utcTz = remember { TimeZone.getTimeZone("UTC") }

    val dateSnapshot = remember(nowMillis / 1000L, localTz) {
        TimeFormatters.buildLiveDateSnapshot(nowMillis, localTz)
    }
    val (hm, sec, amPm) = remember(nowMillis / 1000L, settings.is24HourFormat, localTz) {
        TimeFormatters.formatTimeParts(nowMillis, localTz, settings.is24HourFormat)
    }
    val utcTime = remember(nowMillis / 1000L, settings.is24HourFormat) {
        TimeFormatters.formatCompactTime(nowMillis, utcTz, is24Hour = true, showSeconds = true)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colorScheme.primary.copy(alpha = 0.06f),
                        colorScheme.background,
                        colorScheme.background
                    )
                )
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val isWide = maxWidth >= 680.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                ClockTopBar(
                    timeZoneShort = dateSnapshot.timeZoneShortName,
                    displayMode = settings.displayMode,
                    onToggleDisplayMode = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        onToggleDisplayMode()
                    },
                    onOpenSettings = {
                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                        onOpenSettings()
                    },
                    modifier = Modifier.widthIn(max = 900.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            ClockCenterpiece(
                                nowMillis = nowMillis,
                                hm = hm,
                                sec = sec,
                                amPm = amPm,
                                settings = settings,
                                dateSnapshot = dateSnapshot,
                                localTz = localTz,
                                compactDigitalUnderDial = true,
                                dialMaxSize = 360.dp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            LiveDateCard(dateSnapshot = dateSnapshot)
                            if (settings.displayMode == ClockDisplayMode.ANALOG) {
                                CompactDigitalReadoutBanner(
                                    hm = hm,
                                    sec = sec,
                                    amPm = amPm,
                                    showSeconds = settings.showSeconds
                                )
                            }
                            ClockTelemetryStrip(
                                utcTime = utcTime,
                                dateSnapshot = dateSnapshot
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        LiveDateCard(dateSnapshot = dateSnapshot)

                        ClockCenterpiece(
                            nowMillis = nowMillis,
                            hm = hm,
                            sec = sec,
                            amPm = amPm,
                            settings = settings,
                            dateSnapshot = dateSnapshot,
                            localTz = localTz,
                            compactDigitalUnderDial = true,
                            dialMaxSize = 296.dp
                        )

                        ClockTelemetryStrip(
                            utcTime = utcTime,
                            dateSnapshot = dateSnapshot
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ClockTopBar(
    timeZoneShort: String,
    displayMode: ClockDisplayMode,
    onToggleDisplayMode: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme

    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = extra.liveGreenContainer,
                border = BorderStroke(1.dp, extra.liveGreen.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(pulseAlpha)
                            .clip(CircleShape)
                            .background(extra.liveGreen)
                    )
                    Text(
                        text = stringResource(R.string.clock_live_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.liveGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (timeZoneShort.isNotBlank()) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceVariant.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, extra.border)
                ) {
                    Text(
                        text = timeZoneShort,
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.mutedText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleDisplayMode,
                modifier = Modifier.testTag("toggle_clock_mode_button")
            ) {
                Icon(
                    imageVector = if (displayMode == ClockDisplayMode.ANALOG) {
                        Icons.Rounded.Dialpad
                    } else {
                        Icons.Rounded.WatchLater
                    },
                    contentDescription = stringResource(R.string.clock_toggle_style_desc),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("open_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.clock_open_settings_desc),
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun LiveDateCard(
    dateSnapshot: LiveDateSnapshot,
    modifier: Modifier = Modifier
) {
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_date_card"),
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, extra.border),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = dateSnapshot.weekdayName.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.primary,
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "${dateSnapshot.dayNumber} ${dateSnapshot.monthAndYear}",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DateMetaPill(
                    text = stringResource(R.string.clock_week_format, dateSnapshot.weekOfYear)
                )
                DateMetaPill(
                    text = stringResource(
                        R.string.clock_day_of_year_format,
                        dateSnapshot.dayOfYear,
                        dateSnapshot.daysInYear
                    )
                )
                DateMetaPill(
                    text = dateSnapshot.utcOffsetLabel,
                    accent = true
                )
            }
        }
    }
}

@Composable
private fun DateMetaPill(
    text: String,
    accent: Boolean = false
) {
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (accent) colorScheme.primaryContainer.copy(alpha = 0.7f) else colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (accent) colorScheme.primary.copy(alpha = 0.35f) else extra.borderSubtle
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
            color = if (accent) colorScheme.primary else extra.mutedText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun ClockCenterpiece(
    nowMillis: Long,
    hm: String,
    sec: String,
    amPm: String,
    settings: ClockSettings,
    dateSnapshot: LiveDateSnapshot,
    localTz: TimeZone,
    compactDigitalUnderDial: Boolean,
    dialMaxSize: androidx.compose.ui.unit.Dp
) {
    AnimatedContent(
        targetState = settings.displayMode,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = spring(dampingRatio = 0.85f))) togetherWith
                fadeOut(tween(180))
        },
        label = "clock_mode_transition"
    ) { mode ->
        when (mode) {
            ClockDisplayMode.ANALOG -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SwissClockDial(
                        nowMillis = nowMillis,
                        sweepSecondHand = settings.sweepSecondHand,
                        showSeconds = settings.showSeconds,
                        dayProgressFraction = dateSnapshot.dayProgressFraction,
                        dayNumber = dateSnapshot.dayNumber,
                        contentDescriptionText = stringResource(R.string.clock_dial_content_desc),
                        timeZone = localTz,
                        modifier = Modifier
                            .widthIn(max = dialMaxSize)
                            .fillMaxWidth(0.92f)
                            .testTag("analog_clock_dial")
                    )

                    if (compactDigitalUnderDial) {
                        DigitalTimeInline(
                            hm = hm,
                            sec = sec,
                            amPm = amPm,
                            showSeconds = settings.showSeconds,
                            large = false
                        )
                    }
                }
            }

            ClockDisplayMode.DIGITAL -> {
                DigitalHeroCard(
                    nowMillis = nowMillis,
                    hm = hm,
                    sec = sec,
                    amPm = amPm,
                    showSeconds = settings.showSeconds,
                    sweep = settings.sweepSecondHand
                )
            }
        }
    }
}

@Composable
private fun DigitalTimeInline(
    hm: String,
    sec: String,
    amPm: String,
    showSeconds: Boolean,
    large: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.testTag("digital_time_readout")
    ) {
        Text(
            text = hm,
            style = (if (large) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displayMedium).copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = if (large) 66.sp else 40.sp,
                fontFeatureSettings = "tnum"
            ),
            color = colorScheme.onSurface
        )
        if (showSeconds) {
            Text(
                text = ":$sec",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = if (large) 30.sp else 24.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colorScheme.primary,
                modifier = Modifier.padding(bottom = if (large) 10.dp else 4.dp)
            )
        }
        if (amPm.isNotEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = amPm,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = extra.mutedText,
                modifier = Modifier.padding(bottom = if (large) 12.dp else 6.dp)
            )
        }
    }
}

@Composable
private fun CompactDigitalReadoutBanner(
    hm: String,
    sec: String,
    amPm: String,
    showSeconds: Boolean
) {
    val extra = HorlogeThemeExtras.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extra.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.clock_mode_digital),
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.mutedText
                )
            }
            DigitalTimeInline(
                hm = hm,
                sec = sec,
                amPm = amPm,
                showSeconds = showSeconds,
                large = false
            )
        }
    }
}

@Composable
private fun DigitalHeroCard(
    nowMillis: Long,
    hm: String,
    sec: String,
    amPm: String,
    showSeconds: Boolean,
    sweep: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors
    val secondProgress = remember(nowMillis, sweep) {
        val secVal = (nowMillis / 1000L) % 60L
        val msVal = if (sweep) (nowMillis % 1000L) / 1000f else 0f
        ((secVal + msVal) / 60f).coerceIn(0f, 1f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("digital_hero_card"),
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, extra.border),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            colorScheme.primary.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "CHRONOMÈTRE NUMÉRIQUE",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                letterSpacing = 2.sp
            )

            DigitalTimeInline(
                hm = hm,
                sec = sec,
                amPm = amPm,
                showSeconds = showSeconds,
                large = true
            )

            if (showSeconds) {
                LinearProgressIndicator(
                    progress = { secondProgress },
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(4.dp)
                        .clip(CircleShape),
                    color = colorScheme.primary,
                    trackColor = colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun ClockTelemetryStrip(
    utcTime: String,
    dateSnapshot: LiveDateSnapshot,
    modifier: Modifier = Modifier
) {
    val extra = HorlogeThemeExtras.colors
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // UTC Reference Card
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, extra.border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Public,
                        contentDescription = null,
                        tint = colorScheme.secondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.clock_utc_reference),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = utcTime,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1
                )

                Text(
                    text = dateSnapshot.timeZoneId,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Day Progress Card
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, extra.border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.clock_day_progress_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = dateSnapshot.dayProgressPercentLabel,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1
                )

                LinearProgressIndicator(
                    progress = { dateSnapshot.dayProgressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = colorScheme.secondary,
                    trackColor = colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )

                Text(
                    text = stringResource(
                        R.string.clock_remaining_format,
                        dateSnapshot.remainingUntilMidnightLabel
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
