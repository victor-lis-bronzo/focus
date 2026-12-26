package dev.focus.core

/** Keeps the Instagram feed at the stories: what comes below them is covered, and scrolling down is undone. */
object FeedStop {
    sealed interface Step {
        /** Cover from [top] to [bottom], in pixels of the screen. */
        data class Cover(val top: Int, val bottom: Int) : Step

        /** The stories were scrolled away: bring them back. */
        data object ScrollBack : Step
    }

    /** What to do on the feed, or null when its parts are not recognised. Nothing is covered then. */
    fun step(root: UiNode): Step? {
        val nodes = root.walk().toList()
        val end = nodes.firstOrNull { it.id == ElementNames.Instagram.FEED_TAB }?.top ?: return null
        val stories = nodes.firstOrNull { it.id in ElementNames.Instagram.STORIES } ?: nodes.firstOrNull { looksLikeStories(it, root) }
        if (stories != null) {
            val start = stories.top + stories.height
            return if (start < end) Step.Cover(start, end) else null
        }
        return if (nodes.any { isList(it, root) }) Step.ScrollBack else null
    }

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
