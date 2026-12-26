package dev.focus.app.service

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import dev.focus.core.UiNode

/**
 * Copies the structure of a screen. Texts, descriptions, hints and images are never read here, and names are
 * accepted only in the form Android gives to layout resources, so text cannot come in disguised as a name.
 */
object NodeReader {
    private const val MAX_NODES = 2_000
    private const val MAX_DEPTH = 70
    private val resourceName = Regex("""[\w.]+:id/([A-Za-z][A-Za-z0-9_]{0,80})""")
    private val javaClass = Regex("""([a-z][a-z0-9_]*\.)+[A-Z][\w$]{0,80}""")

    fun read(root: AccessibilityNodeInfo): UiNode {
        var left = MAX_NODES
        fun copy(node: AccessibilityNodeInfo, depth: Int): UiNode {
            left--
            val children = ArrayList<UiNode>()
            if (depth < MAX_DEPTH) {
                for (index in 0 until node.childCount) {
                    if (left <= 0) break
                    val child = node.getChild(index) ?: continue
                    // Screens kept behind the current one stay in the tree but are not visible.
                    if (child.isVisibleToUser) children += copy(child, depth + 1)
                }
            }
            return readAlone(node).copy(children = children)
        }
        return copy(root, 0)
    }

    /** The node without what is inside it. */
    fun readAlone(node: AccessibilityNodeInfo): UiNode {
        val bounds = Rect().also(node::getBoundsInScreen)
        return UiNode(
            id = elementName(node.viewIdResourceName),
            className = node.className?.toString()?.takeIf(javaClass::matches),
            selected = node.isSelected,
            scrollable = node.isScrollable,
            width = bounds.width(),
            height = bounds.height(),
            top = bounds.top,
            left = bounds.left,
        )
    }

    fun elementName(viewId: String?): String? = viewId?.let(resourceName::matchEntire)?.groupValues?.get(1)
}
