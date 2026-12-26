package dev.focus.core

/** Keeps the Instagram feed at the stories: what comes below them is covered, and scrolling down is undone. */
object FeedStop {
    sealed interface Step {
        /** Cover from [top] to [bottom], except a [bar] that floats over the posts. In pixels of the screen. */
        data class Cover(val top: Int, val bottom: Int, val bar: Box? = null) : Step

        /** The stories were scrolled away: bring them back. */
        data object ScrollBack : Step
    }

    data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val width get() = right - left
    }

    /** What to do on the feed, or null when its parts are not recognised. Nothing is covered then. */
    fun step(root: UiNode): Step? {
        val nodes = root.walk().toList()
        val end = nodes.firstOrNull { it.id == ElementNames.Instagram.FEED_TAB }?.top ?: return null
        val stories = nodes.firstOrNull { it.id in ElementNames.Instagram.STORIES } ?: nodes.firstOrNull { looksLikeStories(it, root) }
        if (stories != null) {
            val start = stories.top + stories.height
            if (start >= end) return null
            // Posts show, and can be dragged, at the sides of a floating bar and below it.
            val bar = floatingBar(root) ?: return Step.Cover(start, end)
            return Step.Cover(start, root.top + root.height, bar)
        }
        return if (nodes.any { isList(it, root) }) Step.ScrollBack else null
    }

    /** The bar of tabs, whatever the names of its tabs, when it does not reach the sides of the window. */
    private fun floatingBar(root: UiNode): Box? {
        // From the window down to the tab: the last one wide enough is the bar, or something that only holds it.
        val holder = pathTo(root).lastOrNull { it.width * 100L >= root.width * 60L && it.height * 100L <= root.height * 15L } ?: return null
        fun floats(width: Int) = width * 100L < root.width * 95L
        val box = if (!floats(holder.width)) {
            val tabs = holder.walk().filter { it.width > 0 && it.height > 0 && it.width * 100L <= root.width * 35L }.map(::box).toList()
            Box(tabs.minOf { it.left }, tabs.minOf { it.top }, tabs.maxOf { it.right }, tabs.maxOf { it.bottom })
        } else {
            box(holder)
        }
        return box.takeIf { floats(it.width) }
    }

    private fun pathTo(node: UiNode): List<UiNode> {
        if (node.id == ElementNames.Instagram.FEED_TAB) return listOf(node)
        return node.children.firstNotNullOfOrNull { child -> pathTo(child).takeIf { it.isNotEmpty() } }?.let { listOf(node) + it }.orEmpty()
    }

    private fun box(node: UiNode) = Box(node.left, node.top, node.left + node.width, node.top + node.height)

    /** The list that holds the feed. Pagers move sideways, to the camera or to direct, and must never be scrolled. */
    fun isList(node: UiNode, root: UiNode) = node.scrollable && spans(node, root) &&
        node.height * 100L >= root.height * LIST_PERCENT &&
        SIDEWAYS.none { node.className.orEmpty().contains(it) }

    /** In case the name changes: a row near the top that scrolls sideways, taller than a row of filters. */
    private fun looksLikeStories(node: UiNode, root: UiNode) = node.scrollable && spans(node, root) &&
        node.height * 100L in root.height * 8L..root.height * 20L &&
        (node.top - root.top) * 100L <= root.height * 30L

    private fun spans(node: UiNode, root: UiNode) = root.width > 0 && node.width * 100L >= root.width * 90L

    private const val LIST_PERCENT = 50
    private val SIDEWAYS = listOf("ViewPager", "HorizontalScrollView")
}
