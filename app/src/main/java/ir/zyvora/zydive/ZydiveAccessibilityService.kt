package ir.zyvora.zydive

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ZydiveAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { lastPackage = event?.packageName?.toString() ?: lastPackage }
    override fun onInterrupt() {}
    override fun onDestroy() { if (instance === this) instance = null; super.onDestroy() }

    private fun collect(n: AccessibilityNodeInfo?, out: MutableList<String>, depth: Int = 0) {
        if (n == null || depth > 30 || out.size >= 180) return
        val label = listOfNotNull(n.text?.toString(), n.contentDescription?.toString())
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(" — ")
        if (label.isNotBlank()) out.add(label)
        for (i in 0 until n.childCount) collect(n.getChild(i), out, depth + 1)
    }

    private fun find(n: AccessibilityNodeInfo?, target: String, depth: Int = 0): AccessibilityNodeInfo? {
        if (n == null || depth > 30) return null
        val match = n.text?.toString()?.contains(target, true) == true ||
            n.contentDescription?.toString()?.contains(target, true) == true ||
            n.viewIdResourceName?.contains(target, true) == true
        if (match) return n
        for (i in 0 until n.childCount) find(n.getChild(i), target, depth + 1)?.let { return it }
        return null
    }

    companion object {
        @Volatile private var instance: ZydiveAccessibilityService? = null
        @Volatile private var lastPackage: String? = null

        fun isEnabled() = instance != null
        fun activePackage() = lastPackage ?: "نامشخص"

        fun readText(): String {
            val s = instance ?: return ""
            val out = mutableListOf<String>()
            s.collect(s.rootInActiveWindow, out)
            return out.distinct().take(140).joinToString("\n")
        }

        fun click(target: String): Boolean {
            val s = instance ?: return false
            val node = s.find(s.rootInActiveWindow, target) ?: return false
            return if (node.isClickable) node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                else node.parent?.performAction(AccessibilityNodeInfo.ACTION_CLICK) ?: false
        }

        fun longClick(target: String): Boolean {
            val s = instance ?: return false
            val node = s.find(s.rootInActiveWindow, target) ?: return false
            return node.performAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
        }

        fun typeText(target: String, value: String): Boolean {
            val s = instance ?: return false
            val node = s.find(s.rootInActiveWindow, target) ?: return false
            if (!node.isEditable) return false
            node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
            })
        }

        fun scroll(forward: Boolean): Boolean {
            val s = instance ?: return false
            val root = s.rootInActiveWindow ?: return false
            fun visit(n: AccessibilityNodeInfo?, depth: Int): AccessibilityNodeInfo? {
                if (n == null || depth > 25) return null
                if (n.isScrollable) return n
                for (i in 0 until n.childCount) visit(n.getChild(i), depth + 1)?.let { return it }
                return null
            }
            val node = visit(root, 0) ?: root
            return node.performAction(if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
        }

        fun back() = instance?.performGlobalAction(GLOBAL_ACTION_BACK) ?: false
        fun home() = instance?.performGlobalAction(GLOBAL_ACTION_HOME) ?: false
        fun recents() = instance?.performGlobalAction(GLOBAL_ACTION_RECENTS) ?: false
        fun notifications() = instance?.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS) ?: false
        fun quickSettings() = instance?.performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS) ?: false

        fun tap(x: Float, y: Float): Boolean {
            val s = instance ?: return false
            val path = Path().apply { moveTo(x, y) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
            return s.dispatchGesture(gesture, null, null)
        }
    }
}