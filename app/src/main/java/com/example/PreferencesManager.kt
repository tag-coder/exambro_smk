package com.example

import android.content.Context
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

class PreferencesManager(context: Context) {
    private val sharedPrefs = context.getSharedPreferences("exambro_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().build()
    private val configListAdapter = moshi.adapter<List<ExamConfig>>(
        Types.newParameterizedType(List::class.java, ExamConfig::class.java)
    )

    companion object {
        private const val KEY_SPREADSHEET_URL = "spreadsheet_url"
        private const val KEY_ADMIN_PIN = "admin_pin"
        private const val KEY_SUPERVISOR_PIN = "supervisor_pin"
        private const val KEY_ACTIVE_EXAM_TOKEN = "active_exam_token"
        private const val KEY_IS_CHEAT_LOCKED = "is_cheat_locked"
        private const val KEY_CHEAT_COUNT = "cheat_count"
        private const val KEY_CACHED_EXAMS = "cached_exams"

        // GANTI INI dengan tautan Google Spreadsheet Anda yang sesungguhnya sebelum membuat APK
        const val DEFAULT_SPREADSHEET_URL = "https://docs.google.com/spreadsheets/d/1_YOUR_SPREADSHEET_ID_HERE/edit?usp=sharing"
    }

    var spreadsheetUrl: String
        get() = sharedPrefs.getString(KEY_SPREADSHEET_URL, DEFAULT_SPREADSHEET_URL) ?: DEFAULT_SPREADSHEET_URL
        set(value) = sharedPrefs.edit().putString(KEY_SPREADSHEET_URL, value).apply()

    var adminPin: String
        get() = sharedPrefs.getString(KEY_ADMIN_PIN, "123456") ?: "123456"
        set(value) = sharedPrefs.edit().putString(KEY_ADMIN_PIN, value).apply()

    var supervisorPin: String
        get() = sharedPrefs.getString(KEY_SUPERVISOR_PIN, "1234") ?: "1234"
        set(value) = sharedPrefs.edit().putString(KEY_SUPERVISOR_PIN, value).apply()

    var activeExamToken: String
        get() = sharedPrefs.getString(KEY_ACTIVE_EXAM_TOKEN, "") ?: ""
        set(value) = sharedPrefs.edit().putString(KEY_ACTIVE_EXAM_TOKEN, value).apply()

    var isCheatLocked: Boolean
        get() = sharedPrefs.getBoolean(KEY_IS_CHEAT_LOCKED, false)
        set(value) = sharedPrefs.edit().putBoolean(KEY_IS_CHEAT_LOCKED, value).apply()

    var cheatCount: Int
        get() = sharedPrefs.getInt(KEY_CHEAT_COUNT, 0)
        set(value) = sharedPrefs.edit().putInt(KEY_CHEAT_COUNT, value).apply()

    var cachedExams: List<ExamConfig>
        get() {
            val json = sharedPrefs.getString(KEY_CACHED_EXAMS, null) ?: return emptyList()
            return try {
                configListAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                Log.e("PreferencesManager", "Failed to parse cached exams", e)
                emptyList()
            }
        }
        set(value) {
            try {
                val json = configListAdapter.toJson(value)
                sharedPrefs.edit().putString(KEY_CACHED_EXAMS, json).apply()
            } catch (e: Exception) {
                Log.e("PreferencesManager", "Failed to cache exams", e)
            }
        }

    fun clearActiveExam() {
        sharedPrefs.edit().remove(KEY_ACTIVE_EXAM_TOKEN).apply()
        sharedPrefs.edit().remove(KEY_CHEAT_COUNT).apply()
        sharedPrefs.edit().remove(KEY_IS_CHEAT_LOCKED).apply()
    }
}
