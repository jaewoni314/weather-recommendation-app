package com.example.project.util

import android.content.Context
import android.content.SharedPreferences

object SettingsManager {
    private const val PREFS_NAME = "app_settings"

    // Keys
    private const val KEY_ALARM_ON = "alarm_on"
    private const val KEY_ALARM_HOUR = "alarm_hour"
    private const val KEY_ALARM_MINUTE = "alarm_minute"
    private const val KEY_RAIN_ALERT = "rain_alert"
    private const val KEY_COLD_ALERT = "cold_alert"
    private const val KEY_TEMP_DIFF_ALERT = "temp_diff_alert"
    private const val KEY_TEMP_UNIT = "temp_unit" // "C" or "F"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // 코디 알림 ON/OFF
    fun isAlarmOn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ALARM_ON, true)

    fun setAlarmOn(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_ALARM_ON, on).apply()
    }

    // 알림 시간
    fun getAlarmHour(context: Context): Int =
        prefs(context).getInt(KEY_ALARM_HOUR, 7)

    fun getAlarmMinute(context: Context): Int =
        prefs(context).getInt(KEY_ALARM_MINUTE, 0)

    fun setAlarmTime(context: Context, hour: Int, minute: Int) {
        prefs(context).edit()
            .putInt(KEY_ALARM_HOUR, hour)
            .putInt(KEY_ALARM_MINUTE, minute)
            .apply()
    }

    // 비 예보 알림
    fun isRainAlertOn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_RAIN_ALERT, true)

    fun setRainAlertOn(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_RAIN_ALERT, on).apply()
    }

    // 한파 알림
    fun isColdAlertOn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_COLD_ALERT, true)

    fun setColdAlertOn(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_COLD_ALERT, on).apply()
    }

    // 일교차 알림
    fun isTempDiffAlertOn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_TEMP_DIFF_ALERT, false)

    fun setTempDiffAlertOn(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_TEMP_DIFF_ALERT, on).apply()
    }

    // 온도 단위 ("C" or "F")
    fun getTempUnit(context: Context): String =
        prefs(context).getString(KEY_TEMP_UNIT, "C") ?: "C"

    fun setTempUnit(context: Context, unit: String) {
        prefs(context).edit().putString(KEY_TEMP_UNIT, unit).apply()
    }
}