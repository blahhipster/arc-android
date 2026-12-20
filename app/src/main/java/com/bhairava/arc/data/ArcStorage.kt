package com.bhairava.arc.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ArcStorage(context: Context) {
    private val prefs = context.getSharedPreferences("arc_prefs", Context.MODE_PRIVATE)

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    var totalXp: Int
        get() = prefs.getInt("total_xp", 0)
        set(value) = prefs.edit().putInt("total_xp", value).apply()

    var todayXp: Int
        get() = prefs.getInt("today_xp", 0)
        set(value) = prefs.edit().putInt("today_xp", value).apply()

    var streak: Int
        get() = prefs.getInt("streak", 0)
        set(value) = prefs.edit().putInt("streak", value).apply()

    var completedTaskIds: Set<String>
        get() = prefs.getStringSet("completed_tasks", emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet("completed_tasks", value).apply()

    fun saveBossImageUri(tier: ArcTier, uriString: String) {
        prefs.edit().putString("boss_uri_${tier.name}", uriString).apply()
    }

    fun getBossImageUri(tier: ArcTier): String? =
        prefs.getString("boss_uri_${tier.name}", null)

    // Automatically resets daily checkboxes & todayXp when a new day starts
    fun checkDailyReset() {
        val lastDate = prefs.getString("last_date", null)
        val today = todayKey()
        if (lastDate != today) {
            prefs.edit()
                .putString("last_date", today)
                .putInt("today_xp", 0)
                .putStringSet("completed_tasks", emptySet())
                .apply()
        }
    }
}
