package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.ClockDisplayMode
import com.example.data.ClockSettings
import com.example.data.ThemeMode
import com.example.ui.components.HapticAndToneHelper
import com.example.ui.theme.HorlogeThemeExtras
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.util.TimeFormatters
import java.util.TimeZone

@Composable
fun SettingsScreen(
    nowMillis: Long,
    settings: ClockSettings,
    onBack: () -> Unit,
    onSet24Hour: (Boolean) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onSetSweepSecondHand: (Boolean) -> Unit,
    onSetDisplayMode: (ClockDisplayMode) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetKeepScreenAwake: (Boolean) -> Unit,
    onSetHapticFeedback: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors
    val localTz = remember { TimeZone.getDefault() }
    val utcOffset = remember(nowMillis / 60_000L, localTz) {
        TimeFormatters.formatUtcOffset(localTz.getOffset(nowMillis))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.settings_back_desc),
                    tint = colorScheme.onSurface
                )
            }
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = OutfitFontFamily),
                color = colorScheme.onSurface
            )
        }

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SettingsSectionHeader(title = stringResource(R.string.settings_section_display))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, extra.border)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsToggleRow(
                        title = stringResource(R.string.settings_format_24h),
                        subtitle = stringResource(R.string.settings_format_24h_desc),
                        checked = settings.is24HourFormat,
                        onCheckedChange = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onSet24Hour(it)
                        },
                        testTag = "setting_24h_switch"
                    )
                    HorizontalDivider(color = extra.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsToggleRow(
                        title = stringResource(R.string.settings_show_seconds),
                        subtitle = stringResource(R.string.settings_show_seconds_desc),
                        checked = settings.showSeconds,
                        onCheckedChange = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onSetShowSeconds(it)
                        },
                        testTag = "setting_seconds_switch"
                    )
                    HorizontalDivider(color = extra.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsToggleRow(
                        title = stringResource(R.string.settings_sweep_hand),
                        subtitle = stringResource(R.string.settings_sweep_hand_desc),
                        checked = settings.sweepSecondHand,
                        onCheckedChange = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onSetSweepSecondHand(it)
                        },
                        testTag = "setting_sweep_switch"
                    )
                    HorizontalDivider(color = extra.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_default_mode),
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        val modes = listOf(
                            ClockDisplayMode.ANALOG to stringResource(R.string.clock_mode_analog),
                            ClockDisplayMode.DIGITAL to stringResource(R.string.clock_mode_digital)
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { index, (mode, label) ->
                                SegmentedButton(
                                    selected = settings.displayMode == mode,
                                    onClick = {
                                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                                        onSetDisplayMode(mode)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = colorScheme.primaryContainer,
                                        activeContentColor = colorScheme.primary,
                                        activeBorderColor = colorScheme.primary.copy(alpha = 0.5f),
                                        inactiveBorderColor = extra.border
                                    ),
                                    modifier = Modifier.testTag("setting_mode_${mode.name.lowercase()}")
                                ) {
                                    Text(text = label)
                                }
                            }
                        }
                    }
                }
            }

            SettingsSectionHeader(title = stringResource(R.string.settings_section_appearance))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, extra.border)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        val themes = listOf(
                            ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
                            ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
                            ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system)
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            themes.forEachIndexed { index, (themeMode, label) ->
                                SegmentedButton(
                                    selected = settings.themeMode == themeMode,
                                    onClick = {
                                        HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                                        onSetThemeMode(themeMode)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = themes.size),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = colorScheme.primaryContainer,
                                        activeContentColor = colorScheme.primary,
                                        activeBorderColor = colorScheme.primary.copy(alpha = 0.5f),
                                        inactiveBorderColor = extra.border
                                    ),
                                    modifier = Modifier.testTag("setting_theme_${themeMode.name.lowercase()}")
                                ) {
                                    Text(text = label, maxLines = 1)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = extra.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsToggleRow(
                        title = stringResource(R.string.settings_keep_awake),
                        subtitle = stringResource(R.string.settings_keep_awake_desc),
                        checked = settings.keepScreenAwake,
                        onCheckedChange = {
                            HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                            onSetKeepScreenAwake(it)
                        },
                        testTag = "setting_keep_awake_switch"
                    )

                    HorizontalDivider(color = extra.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsToggleRow(
                        title = stringResource(R.string.settings_haptics),
                        subtitle = stringResource(R.string.settings_haptics_desc),
                        checked = settings.hapticFeedback,
                        onCheckedChange = {
                            onSetHapticFeedback(it)
                            if (it) HapticAndToneHelper.performClickHaptic(context, true)
                        },
                        testTag = "setting_haptics_switch"
                    )
                }
            }

            SettingsSectionHeader(title = stringResource(R.string.settings_section_about))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colorScheme.surface,
                border = BorderStroke(1.dp, extra.border)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    InfoRow(
                        label = stringResource(R.string.settings_timezone_label),
                        value = localTz.id
                    )
                    HorizontalDivider(color = extra.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    InfoRow(
                        label = stringResource(R.string.settings_offset_label),
                        value = utcOffset
                    )
                    HorizontalDivider(color = extra.borderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                    InfoRow(
                        label = stringResource(R.string.settings_version_label),
                        value = BuildConfig.VERSION_NAME
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = extra.mutedText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.onPrimary,
                checkedTrackColor = colorScheme.primary,
                uncheckedBorderColor = extra.border
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String
) {
    val extra = HorlogeThemeExtras.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.mutedText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
