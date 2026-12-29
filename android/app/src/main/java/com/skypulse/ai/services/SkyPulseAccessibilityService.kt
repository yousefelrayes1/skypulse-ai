package com.skypulse.ai.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.skypulse.ai.SkyPulseApp

class SkyPulseAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Passive listener — active screen reading happens only when user triggers a command
        // and respects the Privacy Shield blocklist.
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    /**
     * Dumps a compact XML-like summary of clickable/text nodes on screen.
     * Immediately refuses to read any package on the Privacy Shield blocklist.
     */
    fun dumpSafeScreenSummary(maxNodes: Int = 25): String {
        val root = rootInActiveWindow ?: return ""
        val pkg = root.packageName?.toString()
        val safety = SkyPulseApp.instance.safetyGate
        if (safety.isPackageBlocked(pkg)) {
            return "[BLOCKED_BY_PRIVACY_SHIELD]"
        }
        val lines = mutableListOf<String>()
        collectNodes(root, lines, maxNodes)
        return lines.joinToString("\n")
    }

    private fun collectNodes(node: AccessibilityNodeInfo?, out: MutableList<String>, limit: Int) {
        if (node == null || out.size >= limit) return
        val label = node.text?.toString()?.takeIf { it.isNotBlank() }
            ?: node.contentDescription?.toString()?.takeIf { it.isNotBlank() }
        if (label != null && (node.isClickable || node.isEditable || label.length <= 40)) {
            val rect = Rect()
            node.getBoundsInScreen(rect)
            val tag = if (node.isClickable) "btn" else if (node.isEditable) "input" else "txt"
            out.add("<$tag t=\"${label.take(36)}\" b=\"${rect.centerX()},${rect.centerY()}\" />")
        }
        for (i in 0 until node.childCount) {
            collectNodes(node.getChild(i), out, limit)
            if (out.size >= limit) break
        }
    }

    fun performTap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        dispatchGesture(gesture, null, null)
    }

    companion object {
        @Volatile
        var instance: SkyPulseAccessibilityService? = null
            private set
    }
}
