package dev.focus.core

/**
 * Structure of a screen. There is deliberately no field for text, description or image, so nothing the user
 * reads or writes can travel through the detector or the capture mode.
 */
data class UiNode(
    /** Element name without the package prefix. */
    val id: String? = null,
    val className: String? = null,
    val selected: Boolean = false,
    val scrollable: Boolean = false,
    /** Visible size, in pixels. */
    val width: Int = 0,
    val height: Int = 0,
    /** Distance from the top of the screen, in pixels. */
    val top: Int = 0,
    /** Distance from the left of the screen, in pixels. */
    val left: Int = 0,
    val children: List<UiNode> = emptyList(),
) {
    fun walk(): Sequence<UiNode> = sequence {
        val pending = ArrayDeque(listOf(this@UiNode))
        while (pending.isNotEmpty()) {
            val node = pending.removeFirst()
            yield(node)
            pending.addAll(node.children)
        }
    }
}

/** Whether something is open, and not a preview of it among other things: it, or one page in it, takes up the window. */
private fun UiNode.fills(window: UiNode): Boolean =
    spans(window) && height * 100L >= window.height * FILLS_PERCENT && (children.isEmpty() || children.any { it.fills(window) })

private fun UiNode.spans(window: UiNode): Boolean = window.width > 0 && width * 100L >= window.width * SPANS_PERCENT

/** The player loses only the system and tab bars; a portrait video in the feed or a row of Shorts loses much more. */
private const val FILLS_PERCENT = 75
private const val SPANS_PERCENT = 90

/** Turns a structure into a known screen. It decides nothing and keeps nothing, except where a Reel was opened from. */
class Detector {
    private var origin: Screen? = null
    private var movedOn = false

    fun detect(app: TargetApp, root: UiNode): Screen = when (app) {
        TargetApp.INSTAGRAM -> instagram(root)
        TargetApp.YOUTUBE -> youtube(root)
        TargetApp.TIKTOK -> Screen.TIKTOK
        TargetApp.THREADS -> Screen.THREADS
    }

    /** Called when a list scrolls. Inside a Reel sent by a friend, a second page means moving on. */
    fun scrolled(elementId: String?, firstVisibleIndex: Int) {
        if (elementId in ElementNames.Instagram.REEL_PAGER && firstVisibleIndex > 0) movedOn = true
    }

    private fun instagram(root: UiNode): Screen {
        val names = ElementNames.Instagram
        val nodes = root.walk().toList()
        val ids = nodes.mapNotNullTo(HashSet()) { it.id }
        fun has(wanted: Set<String>) = wanted.any { it in ids }
        fun selected(tab: String) = nodes.any { it.id == tab && it.walk().any(UiNode::selected) }

        if (nodes.any { it.id in names.REEL_VIEWER && it.fills(root) } && !has(names.STORY)) {
            val fromFriend = !selected(names.REELS_TAB) && !movedOn && origin == Screen.INSTAGRAM_DIRECT
            return if (fromFriend) Screen.INSTAGRAM_FRIEND_REEL else Screen.INSTAGRAM_REELS
        }
        val screen = when {
            has(names.STORY) -> Screen.INSTAGRAM_STORY
            has(names.DIRECT) -> Screen.INSTAGRAM_DIRECT
            has(names.PROFILE) -> Screen.INSTAGRAM_PROFILE
            selected(names.REELS_TAB) -> Screen.INSTAGRAM_REELS
            selected(names.DIRECT_TAB) -> Screen.INSTAGRAM_DIRECT
            selected(names.EXPLORE_TAB) -> Screen.INSTAGRAM_EXPLORE
            selected(names.PROFILE_TAB) -> Screen.INSTAGRAM_PROFILE
            selected(names.FEED_TAB) -> Screen.INSTAGRAM_FEED
            else -> Screen.INSTAGRAM_UNKNOWN
        }
        // Half-loaded frames between direct and the Reel are unknown and must not erase where it came from.
        if (!screen.isUnknown) {
            origin = screen
            movedOn = false
        }
        return screen
    }

    private fun youtube(root: UiNode): Screen {
        val names = ElementNames.YouTube
        val nodes = root.walk().toList()
        val ids = nodes.mapNotNullTo(HashSet()) { it.id }
        fun has(wanted: Set<String>) = wanted.any { it in ids }
        val shortsOpen = nodes.any { it.id in names.SHORTS && it.fills(root) || it.id == names.SHORTS_PROGRESS && it.spans(root) }
        val selectedTab = nodes.firstOrNull { it.id == names.BOTTOM_BAR }?.let(::selectedItem)
        return when {
            shortsOpen || selectedTab == 1 -> Screen.YOUTUBE_SHORTS
            has(names.VIDEO) -> Screen.YOUTUBE_VIDEO
            has(names.SEARCH) -> Screen.YOUTUBE_SEARCH
            selectedTab == 0 -> Screen.YOUTUBE_HOME
            else -> Screen.YOUTUBE_UNKNOWN
        }
    }

    /** The bar may wrap its items in one or more containers. */
    private fun selectedItem(bar: UiNode): Int? {
        var row = bar
        while (row.children.size == 1) row = row.children.single()
        return row.children.indexOfFirst { item -> item.walk().any(UiNode::selected) }.takeIf { it >= 0 }
    }
}

/** Recognises the blocked sites from a browser address. The address itself is never kept. */
object SiteMatcher {
    private val sites = mapOf(
        "instagram.com" to Screen.WEB_INSTAGRAM,
        "instagr.am" to Screen.WEB_INSTAGRAM,
        "ig.me" to Screen.WEB_INSTAGRAM,
        "youtube.com" to Screen.WEB_YOUTUBE,
        "youtu.be" to Screen.WEB_YOUTUBE,
        "youtube-nocookie.com" to Screen.WEB_YOUTUBE,
        "tiktok.com" to Screen.WEB_TIKTOK,
        "threads.net" to Screen.WEB_THREADS,
        "threads.com" to Screen.WEB_THREADS,
    )

    fun match(address: String): Screen? {
        // Samsung Internet puts an invisible direction mark before the address.
        val typed = address.filterNot { it.category == CharCategory.FORMAT }.trim().lowercase()
        if (typed.any(Char::isWhitespace)) return null
        val host = typed.substringAfter("://")
            .substringBefore('/').substringBefore('?').substringBefore('#')
            .substringAfterLast('@').substringBefore(':').trimEnd('.')
        return sites.entries.firstOrNull { (site, _) -> host == site || host.endsWith(".$site") }?.value
    }
}

/** An address bar as found on screen. */
data class AddressBar(val text: String?, val focused: Boolean)

/** Browsers hide the address bar while the page scrolls, so the last page read in each one is remembered. */
class SiteWatch {
    private val seen = HashMap<String, Screen>()

    /** [bars] are the address bars in the window of [browser]. Gives the blocked site it shows, if any. */
    fun read(browser: String, bars: List<AddressBar>): Screen? {
        if (bars.isEmpty()) return seen[browser]
        // While the user types, the page behind is still the previous one.
        val bar = bars.firstOrNull { !it.focused } ?: return null
        val site = bar.text?.let(SiteMatcher::match)
        if (site == null) seen.remove(browser) else seen[browser] = site
        return site
    }
}
