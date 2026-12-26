package com.reelapse.app.domain

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ReelapseAccessibilityService(
    val state: ReelapseState
) : AccessibilityService() {
    val TAG = "ReelapseService"
    private var lastInspectionTime = 0L
    private var lastOnShorts = false
    private var lastSwipeTime = 0L
    private var shortsCount = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "CONNECTED, eventTypes = ${serviceInfo?.eventTypes}")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.packageName?.toString() != "com.google.android.youtube") return

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != "com.google.android.youtube") return

        val onShorts = root
            .findAccessibilityNodeInfosByViewId("com.google.android.youtube:id/reel_recycler")
            .any { it.isVisibleToUser }

        val enteredShorts = onShorts && !lastOnShorts
        lastOnShorts = onShorts
        if (!onShorts) return

        // The first Short counts as soon as the player opens
        if (enteredShorts) {
            lastSwipeTime = event.eventTime
            addShort()
            return
        }

        if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        val sourceId = event.source?.viewIdResourceName
        if (sourceId != "com.google.android.youtube:id/reel_recycler" &&
            sourceId != "com.google.android.youtube:id/reel_player_underlay"
        ) return

        // Events less than 500 ms apart belong to the same swipe
        val isNewSwipe = event.eventTime - lastSwipeTime > 500
        lastSwipeTime = event.eventTime
        if (isNewSwipe) addShort()
    }

    private fun addShort() {
        ReelapseState.incrementCount()
        Log.d(TAG, "SHORTS COUNT UPDATED")
    }

    private fun printNodeTree(
        node: AccessibilityNodeInfo,
        depth: Int
    ) {
        if (depth > 15) return

        Log.d(
            TAG,
            "${"  ".repeat(depth)}" +
                    "Class: ${node.className}, " +
                    "Text: ${node.text}, " +
                    "Description: ${node.contentDescription}, " +
                    "ViewId: ${node.viewIdResourceName}"
        )

        for (i in 0 until node.childCount) {
            node.getChild(i)?.let {
                printNodeTree(it, depth + 1)
            }
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "Service Interrupted")
    }
}