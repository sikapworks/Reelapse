package com.reelapse.app.domain

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class ReelapseAccessibilityService: AccessibilityService() {
    val TAG = "ReelapseService"

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        Log.d(TAG, "Accessibility event received")
    }

    override fun onInterrupt() {
        Log.d(TAG, "Service Interrupted")
    }
}