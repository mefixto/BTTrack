package com.example.bttrack.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isMonitoring: Boolean
        get() = prefs.getBoolean(KEY_IS_MONITORING, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_MONITORING, value).apply()

    var deviceName: String?
        get() = prefs.getString(KEY_DEVICE_NAME, null)
        set(value) = prefs.edit().putString(KEY_DEVICE_NAME, value).apply()

    var deviceAddress: String?
        get() = prefs.getString(KEY_DEVICE_ADDRESS, null)
        set(value) = prefs.edit().putString(KEY_DEVICE_ADDRESS, value).apply()

    fun clearMonitoring() {
        prefs.edit()
            .remove(KEY_IS_MONITORING)
            .remove(KEY_DEVICE_NAME)
            .remove(KEY_DEVICE_ADDRESS)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "bttrack_prefs"
        private const val KEY_IS_MONITORING = "is_monitoring"
        private const val KEY_DEVICE_NAME = "device_name"
        private const val KEY_DEVICE_ADDRESS = "device_address"
    }
}
