package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockDisplayMode
import com.example.data.ClockSettings
import com.example.data.HorlogePreferencesRepository
import com.example.data.StopwatchLap
import com.example.data.StopwatchUiState
import com.example.data.ThemeMode
import com.example.data.TimerPhase
import com.example.data.TimerUiState
import com.example.data.WorldCity
import com.example.data.WorldCityCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HorlogeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HorlogePreferencesRepository(application.applicationContext)

    val settings: StateFlow<ClockSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ClockSettings()
        )

    private val savedCityIds: StateFlow<List<String>> = repository.savedWorldCityIdsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorldCityCatalog.defaultCityIds
        )

    val savedCities: StateFlow<List<WorldCity>> = savedCityIds
        .map { ids -> ids.mapNotNull { WorldCityCatalog.findById(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorldCityCatalog.defaultCityIds.mapNotNull { WorldCityCatalog.findById(it) }
        )

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _stopwatchState = MutableStateFlow(StopwatchUiState())
    val stopwatchState: StateFlow<StopwatchUiState> = _stopwatchState.asStateFlow()

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _timerFinishedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val timerFinishedEvents: SharedFlow<Unit> = _timerFinishedEvents.asSharedFlow()

    // Monotonic clock anchors to prevent drift across ticks
    private var stopwatchStartElapsed: Long = 0L
    private var stopwatchAccumulatedMillis: Long = 0L
    private var lastLapTotalMillis: Long = 0L

    private var timerEndElapsed: Long = 0L

    init {
        startHighPrecisionClockLoop()
    }

    private fun startHighPrecisionClockLoop() {
        viewModelScope.launch {
            while (isActive) {
                val wallNow = System.currentTimeMillis()
                val monoNow = SystemClock.elapsedRealtime()

                _nowMillis.value = wallNow

                if (_stopwatchState.value.isRunning) {
                    val elapsed = stopwatchAccumulatedMillis + (monoNow - stopwatchStartElapsed)
                    _stopwatchState.update { it.copy(elapsedMillis = elapsed.coerceAtLeast(0L)) }
                }

                val currentTimer = _timerState.value
                if (currentTimer.phase == TimerPhase.RUNNING) {
                    val remaining = (timerEndElapsed - monoNow).coerceAtLeast(0L)
                    if (remaining <= 0L) {
                        _timerState.update {
                            it.copy(
                                phase = TimerPhase.FINISHED,
                                remainingMillis = 0L,
                                expectedEndWallMillis = null
                            )
                        }
                        _timerFinishedEvents.tryEmit(Unit)
                    } else {
                        _timerState.update { it.copy(remainingMillis = remaining) }
                    }
                }

                val needsSmoothRefresh = settings.value.sweepSecondHand ||
                    _stopwatchState.value.isRunning ||
                    _timerState.value.phase == TimerPhase.RUNNING

                if (needsSmoothRefresh) {
                    delay(33L)
                } else {
                    val msUntilNextSecond = (1_000L - (wallNow % 1_000L)).coerceIn(50L, 1_000L)
                    delay(msUntilNextSecond)
                }
            }
        }
    }

    fun syncClockNow() {
        val wallNow = System.currentTimeMillis()
        val monoNow = SystemClock.elapsedRealtime()
        _nowMillis.value = wallNow

        if (_stopwatchState.value.isRunning) {
            val elapsed = stopwatchAccumulatedMillis + (monoNow - stopwatchStartElapsed)
            _stopwatchState.update { it.copy(elapsedMillis = elapsed.coerceAtLeast(0L)) }
        }

        if (_timerState.value.phase == TimerPhase.RUNNING) {
            val remaining = (timerEndElapsed - monoNow).coerceAtLeast(0L)
            if (remaining <= 0L) {
                _timerState.update {
                    it.copy(
                        phase = TimerPhase.FINISHED,
                        remainingMillis = 0L,
                        expectedEndWallMillis = null
                    )
                }
                _timerFinishedEvents.tryEmit(Unit)
            } else {
                _timerState.update {
                    it.copy(
                        remainingMillis = remaining,
                        expectedEndWallMillis = wallNow + remaining
                    )
                }
            }
        }
    }

    // ---- Settings actions ----
    fun set24HourFormat(enabled: Boolean) {
        viewModelScope.launch { repository.updateIs24Hour(enabled) }
    }

    fun setShowSeconds(enabled: Boolean) {
        viewModelScope.launch { repository.updateShowSeconds(enabled) }
    }

    fun setSweepSecondHand(enabled: Boolean) {
        viewModelScope.launch { repository.updateSweepSecondHand(enabled) }
    }

    fun setDisplayMode(mode: ClockDisplayMode) {
        viewModelScope.launch { repository.updateDisplayMode(mode) }
    }

    fun toggleDisplayMode() {
        val next = if (settings.value.displayMode == ClockDisplayMode.ANALOG) {
            ClockDisplayMode.DIGITAL
        } else {
            ClockDisplayMode.ANALOG
        }
        setDisplayMode(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch { repository.updateKeepScreenAwake(enabled) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.updateHapticFeedback(enabled) }
    }

    // ---- World clock actions ----
    fun addWorldCity(cityId: String) {
        val current = savedCityIds.value
        if (current.contains(cityId)) return
        viewModelScope.launch { repository.saveWorldCityIds(current + cityId) }
    }

    fun removeWorldCity(cityId: String) {
        val current = savedCityIds.value
        viewModelScope.launch { repository.saveWorldCityIds(current.filterNot { it == cityId }) }
    }

    // ---- Stopwatch actions ----
    fun toggleStopwatch() {
        val current = _stopwatchState.value
        if (current.isRunning) {
            val nowMono = SystemClock.elapsedRealtime()
            stopwatchAccumulatedMillis += (nowMono - stopwatchStartElapsed)
            _stopwatchState.update {
                it.copy(
                    isRunning = false,
                    elapsedMillis = stopwatchAccumulatedMillis
                )
            }
        } else {
            stopwatchStartElapsed = SystemClock.elapsedRealtime()
            _stopwatchState.update { it.copy(isRunning = true) }
        }
    }

    fun recordLap() {
        val current = _stopwatchState.value
        if (!current.isRunning && current.elapsedMillis == 0L) return
        val total = if (current.isRunning) {
            stopwatchAccumulatedMillis + (SystemClock.elapsedRealtime() - stopwatchStartElapsed)
        } else {
            current.elapsedMillis
        }
        val split = (total - lastLapTotalMillis).coerceAtLeast(0L)
        lastLapTotalMillis = total
        val nextLap = StopwatchLap(
            number = current.laps.size + 1,
            splitMillis = split,
            totalMillis = total
        )
        _stopwatchState.update {
            it.copy(
                elapsedMillis = total,
                laps = listOf(nextLap) + it.laps
            )
        }
    }

    fun resetStopwatch() {
        stopwatchAccumulatedMillis = 0L
        stopwatchStartElapsed = 0L
        lastLapTotalMillis = 0L
        _stopwatchState.value = StopwatchUiState()
    }

    // ---- Timer actions ----
    fun selectTimerPreset(durationMillis: Long) {
        val safeDuration = durationMillis.coerceIn(1_000L, 23 * 3_600_000L + 59 * 60_000L + 59_000L)
        _timerState.value = TimerUiState(
            phase = TimerPhase.IDLE,
            configuredDurationMillis = safeDuration,
            remainingMillis = safeDuration,
            expectedEndWallMillis = null
        )
    }

    fun adjustConfiguredTimer(deltaMillis: Long) {
        val current = _timerState.value
        if (current.phase != TimerPhase.IDLE) return
        val next = (current.configuredDurationMillis + deltaMillis)
            .coerceIn(10_000L, 23 * 3_600_000L + 59 * 60_000L + 59_000L)
        _timerState.value = current.copy(
            configuredDurationMillis = next,
            remainingMillis = next
        )
    }

    fun startOrPauseTimer() {
        val current = _timerState.value
        val monoNow = SystemClock.elapsedRealtime()
        val wallNow = System.currentTimeMillis()
        when (current.phase) {
            TimerPhase.IDLE -> {
                if (current.remainingMillis <= 0L) return
                timerEndElapsed = monoNow + current.remainingMillis
                _timerState.value = current.copy(
                    phase = TimerPhase.RUNNING,
                    expectedEndWallMillis = wallNow + current.remainingMillis
                )
            }
            TimerPhase.RUNNING -> {
                val remaining = (timerEndElapsed - monoNow).coerceAtLeast(0L)
                _timerState.value = current.copy(
                    phase = TimerPhase.PAUSED,
                    remainingMillis = remaining,
                    expectedEndWallMillis = null
                )
            }
            TimerPhase.PAUSED -> {
                timerEndElapsed = monoNow + current.remainingMillis
                _timerState.value = current.copy(
                    phase = TimerPhase.RUNNING,
                    expectedEndWallMillis = wallNow + current.remainingMillis
                )
            }
            TimerPhase.FINISHED -> {
                restartTimer()
            }
        }
    }

    fun addOneMinuteToTimer() {
        val current = _timerState.value
        val extra = 60_000L
        val monoNow = SystemClock.elapsedRealtime()
        val wallNow = System.currentTimeMillis()
        when (current.phase) {
            TimerPhase.RUNNING -> {
                timerEndElapsed += extra
                val newRemaining = (timerEndElapsed - monoNow).coerceAtLeast(0L)
                _timerState.update {
                    it.copy(
                        configuredDurationMillis = maxOf(it.configuredDurationMillis, newRemaining),
                        remainingMillis = newRemaining,
                        expectedEndWallMillis = wallNow + newRemaining
                    )
                }
            }
            TimerPhase.PAUSED, TimerPhase.IDLE -> {
                val newRemaining = (current.remainingMillis + extra).coerceAtMost(24 * 3_600_000L)
                _timerState.update {
                    it.copy(
                        configuredDurationMillis = maxOf(it.configuredDurationMillis, newRemaining),
                        remainingMillis = newRemaining
                    )
                }
            }
            TimerPhase.FINISHED -> Unit
        }
    }

    fun resetTimer() {
        val configured = _timerState.value.configuredDurationMillis
        _timerState.value = TimerUiState(
            phase = TimerPhase.IDLE,
            configuredDurationMillis = configured,
            remainingMillis = configured,
            expectedEndWallMillis = null
        )
    }

    fun restartTimer() {
        val configured = _timerState.value.configuredDurationMillis
        val monoNow = SystemClock.elapsedRealtime()
        val wallNow = System.currentTimeMillis()
        timerEndElapsed = monoNow + configured
        _timerState.value = TimerUiState(
            phase = TimerPhase.RUNNING,
            configuredDurationMillis = configured,
            remainingMillis = configured,
            expectedEndWallMillis = wallNow + configured
        )
    }

    fun dismissFinishedTimer() {
        resetTimer()
    }
}
