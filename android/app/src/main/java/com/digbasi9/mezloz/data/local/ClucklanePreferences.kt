package com.digbasi9.mezloz.data.local

import android.content.Context
import android.content.SharedPreferences

class ClucklanePreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    fun readString(key: String, fallback: String): String =
        store.getString(key, fallback) ?: fallback

    fun writeString(key: String, value: String) {
        store.edit().putString(key, value).apply()
    }

    fun remove(keys: List<String>) {
        val editor = store.edit()
        keys.forEach { key -> editor.remove(key) }
        editor.apply()
    }

    companion object {
        private const val STORE_NAME = "clucklane_dash_store"
        const val KEY_BEST_LANE = "best_lane"
        const val KEY_TOTAL_RUNS = "total_runs"
        const val KEY_SWEEP_SPEED = "sweep_speed"
        const val KEY_AIM_GUIDE = "aim_guide"
        const val KEY_STAMP_PREFIX = "stamp_"
    }
}
