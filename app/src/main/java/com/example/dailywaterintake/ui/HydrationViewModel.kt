package com.example.dailywaterintake.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Represents a single quick-add water intake entry for today.
 * Ready to be observed by Person B's HistoryFragment (Task C2).
 */
data class WaterIntakeLog(
    val amountMl: Int,
    val dateFormatted: String,
    val timeFormatted: String,
    val timestampMillis: Long
)

/**
 * PERSON A - Task A3 (Shared ViewModel for Calculator & Home Integration)
 *
 * Scoped to the hosting Activity using:
 *   ViewModelProvider(requireActivity())[HydrationViewModel::class.java]
 *
 * Shared state available to BOTH Person A & Person B:
 * - dailyGoalMl: Active daily target in ml (updated by CalculatorFragment or ProfileFragment)
 * - currentIntakeMl: Total water consumed today in ml (updated by HomeFragment quick-add buttons)
 * - todayLogs: Chronological list of today's water intake entries (ready for HistoryFragment)
 * - lastWeightKg / lastActivityLevel / lastCalculatedGoalMl: Restores Calculator screen state
 * - userName: Optional display name (Person B's ProfileFragment can call setUserName())
 */
class HydrationViewModel : ViewModel() {

    private val _dailyGoalMl = MutableLiveData(DEFAULT_DAILY_GOAL_ML)
    val dailyGoalMl: LiveData<Int> = _dailyGoalMl

    private val _currentIntakeMl = MutableLiveData(0)
    val currentIntakeMl: LiveData<Int> = _currentIntakeMl

    private val _todayLogs = MutableLiveData<List<WaterIntakeLog>>(emptyList())
    val todayLogs: LiveData<List<WaterIntakeLog>> = _todayLogs

    private val _lastWeightKg = MutableLiveData<Double?>(null)
    val lastWeightKg: LiveData<Double?> = _lastWeightKg

    private val _lastActivityLevel = MutableLiveData(CalculatorFragment.ACTIVITY_MODERATE)
    val lastActivityLevel: LiveData<String> = _lastActivityLevel

    private val _lastCalculatedGoalMl = MutableLiveData<Int?>(null)
    val lastCalculatedGoalMl: LiveData<Int?> = _lastCalculatedGoalMl

    private val _userName = MutableLiveData("")
    val userName: LiveData<String> = _userName

    /**
     * Updates the active daily goal (called by CalculatorFragment "APPLY GOAL TO HOME"
     * or by Person B's ProfileFragment when the user edits their target).
     */
    fun setDailyGoal(goalMl: Int) {
        if (goalMl > 0) {
            _dailyGoalMl.value = goalMl
        }
    }

    /**
     * Adds water intake (e.g., +250 ml or +500 ml) and logs the entry with date & time.
     * Returns the updated total intake in ml.
     */
    fun addWaterIntake(amountMl: Int): Int {
        if (amountMl <= 0) return _currentIntakeMl.value ?: 0

        val now = Date()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        val newEntry = WaterIntakeLog(
            amountMl = amountMl,
            dateFormatted = dateFormat.format(now),
            timeFormatted = timeFormat.format(now),
            timestampMillis = now.time
        )

        val updatedLogs = _todayLogs.value.orEmpty().toMutableList().apply {
            add(newEntry)
        }
        _todayLogs.value = updatedLogs

        val newTotal = (_currentIntakeMl.value ?: 0) + amountMl
        _currentIntakeMl.value = newTotal
        return newTotal
    }

    /**
     * Removes the most recent water intake entry.
     * Returns the removed amount in ml, or null if there are no entries.
     */
    fun undoLastIntake(): Int? {
        val currentLogs = _todayLogs.value.orEmpty().toMutableList()
        if (currentLogs.isEmpty()) return null

        val removed = currentLogs.removeAt(currentLogs.lastIndex)
        _todayLogs.value = currentLogs

        val newTotal = ((_currentIntakeMl.value ?: 0) - removed.amountMl).coerceAtLeast(0)
        _currentIntakeMl.value = newTotal
        return removed.amountMl
    }

    /**
     * Resets today's total water intake and clears today's log entries.
     */
    fun resetTodayIntake() {
        _todayLogs.value = emptyList()
        _currentIntakeMl.value = 0
    }

    /**
     * Saves the latest calculation details from CalculatorFragment.
     */
    fun saveCalculation(weightKg: Double, activityLevel: String, calculatedGoalMl: Int) {
        _lastWeightKg.value = weightKg
        _lastActivityLevel.value = activityLevel
        _lastCalculatedGoalMl.value = calculatedGoalMl
    }

    /**
     * Clears stored calculation details when user taps CLEAR on CalculatorFragment.
     */
    fun clearCalculation() {
        _lastWeightKg.value = null
        _lastActivityLevel.value = CalculatorFragment.ACTIVITY_MODERATE
        _lastCalculatedGoalMl.value = null
    }

    /**
     * Optional helper for Person B (ProfileFragment / SharedPreferences).
     */
    fun setUserName(name: String) {
        _userName.value = name.trim()
    }

    /**
     * Optional helper for Person B (Task B4 - SharedPreferences).
     */
    fun syncFromPreferences(savedGoalMl: Int, savedIntakeMl: Int = 0, savedUserName: String = "") {
        if (savedGoalMl > 0) {
            _dailyGoalMl.value = savedGoalMl
        }
        _currentIntakeMl.value = savedIntakeMl.coerceAtLeast(0)
        if (savedUserName.isNotBlank()) {
            _userName.value = savedUserName.trim()
        }
    }

    fun getCompletionPercentage(): Double {
        val goal = _dailyGoalMl.value ?: DEFAULT_DAILY_GOAL_ML
        val intake = _currentIntakeMl.value ?: 0
        if (goal <= 0) return 0.0
        return (intake.toDouble() / goal.toDouble()) * 100.0
    }

    fun getRemainingIntakeMl(): Int {
        val goal = _dailyGoalMl.value ?: DEFAULT_DAILY_GOAL_ML
        val intake = _currentIntakeMl.value ?: 0
        return (goal - intake).coerceAtLeast(0)
    }

    companion object {
        const val DEFAULT_DAILY_GOAL_ML = 2000
    }
}
