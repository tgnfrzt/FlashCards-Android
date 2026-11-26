package com.example.flashcards.data.ai

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

data class ApiUsageStats(
    val rpmCount: Int = 0,
    val maxRpm: Int = 15,
    val rpdCount: Int = 0,
    val maxRpd: Int = 1500
)

@Singleton
class ApiRateLimiter @Inject constructor() {

    private val _usage = MutableStateFlow(ApiUsageStats())
    val usage: StateFlow<ApiUsageStats> = _usage.asStateFlow()

    private var currentMinuteWindow: Long = System.currentTimeMillis() / 60_000
    private var currentDayWindow: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    @Synchronized
    fun recordApiCall() {
        val nowMinute = System.currentTimeMillis() / 60_000
        val nowDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

        _usage.update { current ->
            val newRpm = if (nowMinute != currentMinuteWindow) {
                currentMinuteWindow = nowMinute
                1
            } else {
                current.rpmCount + 1
            }

            val newRpd = if (nowDay != currentDayWindow) {
                currentDayWindow = nowDay
                1
            } else {
                current.rpdCount + 1
            }

            current.copy(rpmCount = newRpm, rpdCount = newRpd)
        }
    }
}
