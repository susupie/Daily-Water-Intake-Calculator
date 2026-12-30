package my.utem.ftmk.dailywatercalculatorintake.utils

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class WaterHistoryItem(
    val id: String,
    val date: String,
    val amountMl: Int,
    val goalMl: Int
) {
    val percentage: Int
        get() = if (goalMl > 0) ((amountMl.toDouble() / goalMl.toDouble()) * 100).toInt() else 0
}

class SharedPrefManager private constructor(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "water_intake_prefs"

        // Profile Keys
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_USER_AGE = "key_user_age"
        private const val KEY_USER_WEIGHT = "key_user_weight"
        private const val KEY_DAILY_GOAL = "key_daily_goal"

        // Settings Keys
        private const val KEY_REMINDER_ENABLED = "key_reminder_enabled"
        private const val KEY_SOUND_VIBRATION = "key_sound_vibration"
        private const val KEY_REMINDER_INTERVAL = "key_reminder_interval"

        // History Key
        private const val KEY_HISTORY_DATA = "key_history_data"

        @Volatile
        private var INSTANCE: SharedPrefManager? = null

        fun getInstance(context: Context): SharedPrefManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SharedPrefManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    // --- Profile Operations ---
    fun saveUserProfile(name: String, weight: Double, dailyGoal: Int) {
        prefs.edit()
            .putString(KEY_USER_NAME, name)
            .putFloat(KEY_USER_WEIGHT, weight.toFloat())
            .putInt(KEY_DAILY_GOAL, dailyGoal)
            .apply()
    }

    fun saveUserAge(age: Int) {
        prefs.edit()
            .putInt(KEY_USER_AGE, age)
            .apply()
    }

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "Ali") ?: "Ali"

    fun getUserAge(): Int = prefs.getInt(KEY_USER_AGE, 0)

    fun getUserWeight(): Double = prefs.getFloat(KEY_USER_WEIGHT, 65.0f).toDouble()

    fun getDailyGoal(): Int = prefs.getInt(KEY_DAILY_GOAL, 2275)

    // --- Settings Operations ---
    fun saveSettings(reminderEnabled: Boolean, soundVibrationEnabled: Boolean, interval: String) {
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, reminderEnabled)
            .putBoolean(KEY_SOUND_VIBRATION, soundVibrationEnabled)
            .putString(KEY_REMINDER_INTERVAL, interval)
            .apply()
    }

    fun isReminderEnabled(): Boolean = prefs.getBoolean(KEY_REMINDER_ENABLED, true)

    fun isSoundVibrationEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_VIBRATION, true)

    fun getReminderInterval(): String = prefs.getString(KEY_REMINDER_INTERVAL, "Every 2 hours") ?: "Every 2 hours"

    // --- History Operations ---
    fun getHistoryList(): List<WaterHistoryItem> {
        val jsonString = prefs.getString(KEY_HISTORY_DATA, null)
        if (jsonString.isNullOrEmpty()) {
            val initialList = listOf(
                WaterHistoryItem("1", "Monday", 1800, 2000),
                WaterHistoryItem("2", "Tuesday", 2000, 2000),
                WaterHistoryItem("3", "Wednesday", 1500, 2000),
                WaterHistoryItem("4", "Thursday", 2275, 2275),
                WaterHistoryItem("5", "Friday", 1900, 2275)
            )
            saveHistoryList(initialList)
            return initialList
        }

        val result = mutableListOf<WaterHistoryItem>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(
                    WaterHistoryItem(
                        id = obj.optString("id", i.toString()),
                        date = obj.getString("date"),
                        amountMl = obj.getInt("amountMl"),
                        goalMl = obj.getInt("goalMl")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    fun saveHistoryList(list: List<WaterHistoryItem>) {
        val jsonArray = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("date", item.date)
                put("amountMl", item.amountMl)
                put("goalMl", item.goalMl)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY_DATA, jsonArray.toString()).apply()
    }

    fun addOrUpdateHistoryRecord(date: String, amountMl: Int, goalMl: Int) {
        val currentList = getHistoryList().toMutableList()
        val index = currentList.indexOfFirst { it.date.equals(date, ignoreCase = true) }
        if (index != -1) {
            val existing = currentList[index]
            currentList[index] = WaterHistoryItem(existing.id, date, amountMl, goalMl)
        } else {
            currentList.add(0, WaterHistoryItem(System.currentTimeMillis().toString(), date, amountMl, goalMl))
        }
        saveHistoryList(currentList)
    }
}