package com.example.data

enum class HorlogeTab {
    CLOCK,
    WORLD,
    STOPWATCH,
    TIMER
}

enum class ClockDisplayMode {
    ANALOG,
    DIGITAL
}

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

data class ClockSettings(
    val is24HourFormat: Boolean = true,
    val showSeconds: Boolean = true,
    val sweepSecondHand: Boolean = true,
    val displayMode: ClockDisplayMode = ClockDisplayMode.ANALOG,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val keepScreenAwake: Boolean = false,
    val hapticFeedback: Boolean = true
)

data class WorldCity(
    val id: String,
    val cityName: String,
    val countryName: String,
    val timeZoneId: String,
    val region: String
)

object WorldCityCatalog {
    val defaultCityIds = listOf("paris", "london", "new_york", "tokyo", "dubai", "montreal")

    val allCities: List<WorldCity> = listOf(
        WorldCity("paris", "Paris", "France", "Europe/Paris", "Europe"),
        WorldCity("london", "Londres", "Royaume-Uni", "Europe/London", "Europe"),
        WorldCity("zurich", "Zurich", "Suisse", "Europe/Zurich", "Europe"),
        WorldCity("brussels", "Bruxelles", "Belgique", "Europe/Brussels", "Europe"),
        WorldCity("madrid", "Madrid", "Espagne", "Europe/Madrid", "Europe"),
        WorldCity("rome", "Rome", "Italie", "Europe/Rome", "Europe"),
        WorldCity("berlin", "Berlin", "Allemagne", "Europe/Berlin", "Europe"),
        WorldCity("amsterdam", "Amsterdam", "Pays-Bas", "Europe/Amsterdam", "Europe"),
        WorldCity("lisbon", "Lisbonne", "Portugal", "Europe/Lisbon", "Europe"),
        WorldCity("athens", "Athènes", "Grèce", "Europe/Athens", "Europe"),
        WorldCity("casablanca", "Casablanca", "Maroc", "Africa/Casablanca", "Afrique"),
        WorldCity("algiers", "Alger", "Algérie", "Africa/Algiers", "Afrique"),
        WorldCity("tunis", "Tunis", "Tunisie", "Africa/Tunis", "Afrique"),
        WorldCity("dakar", "Dakar", "Sénégal", "Africa/Dakar", "Afrique"),
        WorldCity("cairo", "Le Caire", "Égypte", "Africa/Cairo", "Afrique"),
        WorldCity("johannesburg", "Johannesburg", "Afrique du Sud", "Africa/Johannesburg", "Afrique"),
        WorldCity("new_york", "New York", "États-Unis", "America/New_York", "Amériques"),
        WorldCity("montreal", "Montréal", "Canada", "America/Toronto", "Amériques"),
        WorldCity("los_angeles", "Los Angeles", "États-Unis", "America/Los_Angeles", "Amériques"),
        WorldCity("chicago", "Chicago", "États-Unis", "America/Chicago", "Amériques"),
        WorldCity("mexico_city", "Mexico", "Mexique", "America/Mexico_City", "Amériques"),
        WorldCity("sao_paulo", "São Paulo", "Brésil", "America/Sao_Paulo", "Amériques"),
        WorldCity("buenos_aires", "Buenos Aires", "Argentine", "America/Argentina/Buenos_Aires", "Amériques"),
        WorldCity("dubai", "Dubaï", "Émirats arabes unis", "Asia/Dubai", "Moyen-Orient"),
        WorldCity("riyadh", "Riyad", "Arabie saoudite", "Asia/Riyadh", "Moyen-Orient"),
        WorldCity("istanbul", "Istanbul", "Turquie", "Europe/Istanbul", "Moyen-Orient"),
        WorldCity("mumbai", "Mumbai", "Inde", "Asia/Kolkata", "Asie"),
        WorldCity("bangkok", "Bangkok", "Thaïlande", "Asia/Bangkok", "Asie"),
        WorldCity("singapore", "Singapour", "Singapour", "Asia/Singapore", "Asie"),
        WorldCity("hong_kong", "Hong Kong", "Chine", "Asia/Hong_Kong", "Asie"),
        WorldCity("shanghai", "Shanghai", "Chine", "Asia/Shanghai", "Asie"),
        WorldCity("tokyo", "Tokyo", "Japon", "Asia/Tokyo", "Asie"),
        WorldCity("seoul", "Séoul", "Corée du Sud", "Asia/Seoul", "Asie"),
        WorldCity("sydney", "Sydney", "Australie", "Australia/Sydney", "Océanie"),
        WorldCity("auckland", "Auckland", "Nouvelle-Zélande", "Pacific/Auckland", "Océanie"),
        WorldCity("utc", "UTC / GMT", "Temps universel", "UTC", "Référence")
    )

    fun findById(id: String): WorldCity? = allCities.firstOrNull { it.id == id }
}

data class StopwatchLap(
    val number: Int,
    val splitMillis: Long,
    val totalMillis: Long
)

data class StopwatchUiState(
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<StopwatchLap> = emptyList()
)

enum class TimerPhase {
    IDLE,
    RUNNING,
    PAUSED,
    FINISHED
}

data class TimerPreset(
    val label: String,
    val durationMillis: Long
)

val defaultTimerPresets = listOf(
    TimerPreset("1 min", 60_000L),
    TimerPreset("3 min", 3 * 60_000L),
    TimerPreset("5 min", 5 * 60_000L),
    TimerPreset("10 min", 10 * 60_000L),
    TimerPreset("15 min", 15 * 60_000L),
    TimerPreset("30 min", 30 * 60_000L),
    TimerPreset("1 h", 60 * 60_000L)
)

data class TimerUiState(
    val phase: TimerPhase = TimerPhase.IDLE,
    val configuredDurationMillis: Long = 5 * 60_000L,
    val remainingMillis: Long = 5 * 60_000L,
    val expectedEndWallMillis: Long? = null
)
