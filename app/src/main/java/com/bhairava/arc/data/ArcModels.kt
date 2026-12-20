package com.bhairava.arc.data

import androidx.compose.ui.graphics.Color

data class ArcTask(
    val id: String,
    val title: String,
    val xp: Int,
    val durationMinutes: Int,
    val isOptional: Boolean = false,
    val scheduledHour: Int? = null,   // 0..23
    val scheduledMinute: Int? = null, // 0..59
    val isCompleted: Boolean = false,
    val snoozeCount: Int = 0
) {
    val hasAnnouncement: Boolean get() = scheduledHour != null && scheduledMinute != null
    val cancelPenaltyXp: Int get() = if (isOptional) 0 else xp * 2
}

enum class ArcTier(
    val title: String,
    val minXp: Int,
    val maxXp: Int,
    val bossName: String,
    val accentHex: Long
) {
    IRON("Iron", 0, 5000, "Yashas", 0xFF8B9BB4),
    BRONZE("Bronze", 5001, 10000, "Daksh", 0xFFCD7F32),
    SILVER("Silver", 10001, 15000, "Ayyappa", 0xFFCBD5E1),
    GOLD("Gold", 15001, 20000, "Guru", 0xFFF5B700),
    PLATINUM("Platinum", 20001, 30000, "Chinmay", 0xFF22D3EE),
    DIAMOND("Diamond", 30001, 35000, "Kohli", 0xFFA855F7),
    IMMORTAL("Immortal", 35001, 45000, "Goggins", 0xFFEF4444),
    RADIANT("Radiant", 45001, 50000, "Ronaldo", 0xFFFFF4C2);

    val accentColor: Color get() = Color(accentHex)

    fun getSubRank(totalXp: Int): String {
        val span = (maxXp - minXp).coerceAtLeast(1)
        val progress = (totalXp - minXp).coerceIn(0, span)
        return when {
            progress < span / 3 -> "$title I"
            progress < (span * 2) / 3 -> "$title II"
            else -> "$title III"
        }
    }

    companion object {
        fun forXp(totalXp: Int): ArcTier =
            entries.lastOrNull { totalXp >= it.minXp } ?: IRON
    }
}

object ArcDefaults {
    // Package names never intercepted by Arc
    val whitelistedPackages = setOf(
        "com.bhairava.arc",
        "com.android.dialer", "com.google.android.dialer",
        "com.google.android.apps.messaging",
        "com.google.android.apps.maps",
        "com.android.camera", "com.google.android.GoogleCamera",
        "com.android.settings",
        "com.google.android.calculator",
        "com.google.android.calendar",
        "com.google.android.deskclock",
        "com.google.android.contacts",
        "com.google.android.apps.nbu.files",
        "com.adobe.scan.android",
        "com.google.android.apps.bard",        // Gemini
        "com.openai.chatgpt",                  // ChatGPT
        "com.okta.android.auth",               // Okta Verify
        "com.microsoft.office.outlook",        // Outlook
        "com.Slack",                           // Slack
        "com.spotify.music",                   // Spotify
        "com.microsoft.teams",                 // Teams
        "com.vignanam",                        // Vignanam
        // Common Indian UPI / Banking packages
        "com.google.android.apps.nbu.paisa.user", // GPay
        "com.phonepe.app",
        "net.one97.paytm"
    )

    // Specific Tracked / Distraction apps (+5 XP if <5 min/day, -15 XP per 5 min after)
    val trackedDistractionPackages = setOf(
        "com.android.chrome",
        "com.google.android.youtube",
        "com.instagram.android",
        "com.reddit.frontpage",
        "com.google.android.apps.photos",
        "com.pinterest",
        "com.whatsapp"
    )

    fun initialTasks(): List<ArcTask> = listOf(
        ArcTask("1", "Brush and Shower", xp = 5, durationMinutes = 15, scheduledHour = 11, scheduledMinute = 0),
        ArcTask("2", "Facecare and Pooja", xp = 5, durationMinutes = 5, scheduledHour = 11, scheduledMinute = 20),
        ArcTask("3", "Gym", xp = 40, durationMinutes = 60, scheduledHour = 11, scheduledMinute = 30),
        ArcTask("4", "Mobility", xp = 20, durationMinutes = 15),
        ArcTask("5", "Secondary Muscles", xp = 20, durationMinutes = 20),
        ArcTask("6", "Meal 1", xp = 5, durationMinutes = 10, scheduledHour = 13, scheduledMinute = 30),
        ArcTask("7", "Meal 2", xp = 5, durationMinutes = 10, scheduledHour = 15, scheduledMinute = 30),
        ArcTask("8", "Meal 3", xp = 5, durationMinutes = 10, scheduledHour = 18, scheduledMinute = 30),
        ArcTask("9", "Meal 4", xp = 5, durationMinutes = 10, scheduledHour = 21, scheduledMinute = 0),
        ArcTask("10", "Meal 5", xp = 5, durationMinutes = 10, scheduledHour = 0, scheduledMinute = 0),
        ArcTask("11", "Meal Prep", xp = 5, durationMinutes = 5, scheduledHour = 1, scheduledMinute = 0),
        ArcTask("12", "House Chores", xp = 5, durationMinutes = 10, isOptional = true),
        ArcTask("13", "Art", xp = 10, durationMinutes = 10, isOptional = true),
        ArcTask("14", "Walk", xp = 5, durationMinutes = 15),
        ArcTask("15", "Meditate", xp = 15, durationMinutes = 10),
        ArcTask("16", "Office Work", xp = 5, durationMinutes = 30, isOptional = true),
        ArcTask("17", "Russian", xp = 15, durationMinutes = 15, isOptional = true),
        ArcTask("18", "Face Care 2nd Time", xp = 5, durationMinutes = 5, scheduledHour = 0, scheduledMinute = 30),
        ArcTask("19", "Brush 2nd Time", xp = 5, durationMinutes = 5, scheduledHour = 0, scheduledMinute = 35),
        ArcTask("20", "Custom Task 1", xp = 5, durationMinutes = 10, isOptional = true),
        ArcTask("21", "Custom Task 2", xp = 5, durationMinutes = 10, isOptional = true)
    )
}
