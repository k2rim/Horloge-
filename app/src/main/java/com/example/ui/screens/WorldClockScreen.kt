package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockSettings
import com.example.data.WorldCity
import com.example.data.WorldCityCatalog
import com.example.ui.components.HapticAndToneHelper
import com.example.ui.theme.HorlogeThemeExtras
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.util.TimeFormatters
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldClockScreen(
    nowMillis: Long,
    settings: ClockSettings,
    savedCities: List<WorldCity>,
    onAddCity: (String) -> Unit,
    onRemoveCity: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors
    var showAddSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 14.dp)
            ) {
                Text(
                    text = stringResource(R.string.world_title),
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = OutfitFontFamily),
                    color = colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.world_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.mutedText
                )
            }

            if (savedCities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colorScheme.surfaceVariant,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Public,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.world_empty_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.world_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 96.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savedCities, key = { it.id }) { city ->
                        WorldCityCard(
                            city = city,
                            nowMillis = nowMillis,
                            settings = settings,
                            onRemove = {
                                HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                                onRemoveCity(city.id)
                            }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                showAddSheet = true
            },
            containerColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_world_city_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.world_add_city)
            )
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        AddWorldCitySheet(
            sheetState = sheetState,
            savedCityIds = savedCities.map { it.id }.toSet(),
            nowMillis = nowMillis,
            settings = settings,
            onDismiss = { showAddSheet = false },
            onSelectCity = { cityId ->
                HapticAndToneHelper.performClickHaptic(context, settings.hapticFeedback)
                onAddCity(cityId)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun WorldCityCard(
    city: WorldCity,
    nowMillis: Long,
    settings: ClockSettings,
    onRemove: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors
    val targetTz = remember(city.timeZoneId) { TimeZone.getTimeZone(city.timeZoneId) }
    val localTz = remember { TimeZone.getDefault() }

    val (hm, sec, amPm) = remember(nowMillis / 1000L, settings.is24HourFormat, targetTz) {
        TimeFormatters.formatTimeParts(nowMillis, targetTz, settings.is24HourFormat)
    }
    val offsetDiff = remember(nowMillis / 60_000L, targetTz, localTz) {
        TimeFormatters.formatRelativeOffsetFromLocal(nowMillis, targetTz, localTz)
    }
    val (relDay, shortDate) = remember(nowMillis / 60_000L, targetTz, localTz) {
        TimeFormatters.formatRelativeDayLabel(nowMillis, targetTz, localTz)
    }
    val isDay = remember(nowMillis / 60_000L, targetTz) {
        TimeFormatters.isDaytime(nowMillis, targetTz)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("world_city_card_${city.id}"),
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, extra.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isDay) Icons.Outlined.WbSunny else Icons.Outlined.DarkMode,
                        contentDescription = if (isDay) {
                            stringResource(R.string.world_day_indicator)
                        } else {
                            stringResource(R.string.world_night_indicator)
                        },
                        tint = if (isDay) colorScheme.primary else colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = city.cityName,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = OutfitFontFamily),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "${city.countryName} · $relDay, $shortDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (offsetDiff == "Même heure") {
                        extra.liveGreenContainer
                    } else {
                        colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = offsetDiff,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
                        color = if (offsetDiff == "Même heure") extra.liveGreen else extra.mutedText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = hm,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum",
                            fontSize = 26.sp
                        ),
                        color = colorScheme.onSurface
                    )
                    if (settings.showSeconds) {
                        Text(
                            text = ":$sec",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                    if (amPm.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = amPm,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.mutedText,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_city_${city.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.world_remove_city_desc),
                        tint = extra.subtleText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddWorldCitySheet(
    sheetState: androidx.compose.material3.SheetState,
    savedCityIds: Set<String>,
    nowMillis: Long,
    settings: ClockSettings,
    onDismiss: () -> Unit,
    onSelectCity: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val extra = HorlogeThemeExtras.colors
    var searchQuery by remember { mutableStateOf("") }

    val filteredCities = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            WorldCityCatalog.allCities
        } else {
            WorldCityCatalog.allCities.filter {
                it.cityName.lowercase().contains(q) ||
                    it.countryName.lowercase().contains(q) ||
                    it.region.lowercase().contains(q) ||
                    it.timeZoneId.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.world_add_city),
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onSurface
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.world_search_hint),
                        color = extra.subtleText
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = extra.mutedText
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = extra.border,
                    focusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    unfocusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("world_city_search_input")
            )

            if (filteredCities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.world_no_results),
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.mutedText
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredCities, key = { it.id }) { city ->
                        val isAdded = savedCityIds.contains(city.id)
                        val tz = remember(city.timeZoneId) { TimeZone.getTimeZone(city.timeZoneId) }
                        val cityTime = remember(nowMillis / 60_000L, settings.is24HourFormat, tz) {
                            TimeFormatters.formatCompactTime(
                                nowMillis,
                                tz,
                                is24Hour = settings.is24HourFormat,
                                showSeconds = false
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isAdded) { onSelectCity(city.id) }
                                .background(
                                    if (isAdded) colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    else colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("pick_city_${city.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = city.cityName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "${city.countryName} · ${city.region}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.mutedText
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = cityTime,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (isAdded) colorScheme.primary else colorScheme.onSurface
                                )
                                if (isAdded) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
