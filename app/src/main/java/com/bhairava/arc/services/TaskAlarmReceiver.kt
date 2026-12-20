package com.bhairava.arc.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bhairava.arc.MainActivity

class TaskAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra("TASK_ID") ?: return
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Task"
        val durationMins = intent.getIntExtra("DURATION_MINS", 10)
        val xp = intent.getIntExtra("XP", 5)

        val launch = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("MODE", "TASK_COUNTDOWN")
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", taskTitle)
            putExtra("DURATION_MINS", durationMins)
            putExtra("XP", xp)
        }
        context.startActivity(launch)
    }
}
