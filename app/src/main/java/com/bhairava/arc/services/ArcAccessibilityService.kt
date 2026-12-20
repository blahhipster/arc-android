package com.bhairava.arc.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.bhairava.arc.MainActivity
import com.bhairava.arc.data.ArcDefaults

class ArcAccessibilityService : AccessibilityService() {

    private var lastInterceptedPkg: String? = null
    private var sessionAllowedUntil: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        if (ArcDefaults.whitelistedPackages.contains(pkg)) return
        if (pkg == lastInterceptedPkg && System.currentTimeMillis() < sessionAllowedUntil) return

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("MODE", "INTERCEPT")
            putExtra("TARGET_PKG", pkg)
            putExtra("IS_TRACKED", ArcDefaults.trackedDistractionPackages.contains(pkg))
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
