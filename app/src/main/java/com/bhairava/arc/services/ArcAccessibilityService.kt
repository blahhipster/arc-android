package com.bhairava.arc.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.bhairava.arc.MainActivity
import com.bhairava.arc.data.ArcDefaults

class ArcAccessibilityService : AccessibilityService() {

    private var lastInterceptedPkg: String? = null
    private var lastInterceptTime: Long = 0L
    private val cooldownMs = 60_000L // 1-minute cooldown so keyboard/overlays never loop

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        // Safety net: ONLY intercept tracked distraction apps.
        // Never block launchers, keyboards, Settings, or Arc itself.
        if (!ArcDefaults.trackedDistractionPackages.contains(pkg)) return

        val now = System.currentTimeMillis()
        if (pkg == lastInterceptedPkg && (now - lastInterceptTime) < cooldownMs) return

        lastInterceptedPkg = pkg
        lastInterceptTime = now

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("MODE", "INTERCEPT")
            putExtra("TARGET_PKG", pkg)
            putExtra("IS_TRACKED", true)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
