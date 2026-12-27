package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Invented structures: they prove the logic, not that the real apps look like this. */
class DetectorTest {
    private val detector = Detector()

    /** Sizes in percent of the window. */
    private fun node(id: String?, vararg children: UiNode, selected: Boolean = false, width: Int = 100, height: Int = 100) =
        UiNode(id = id, selected = selected, width = width, height = height, children = children.toList())

    private fun tabs(selected: String) = node(
        "tab_bar",
        *listOf("feed_tab", "clips_tab", "search_tab", "direct_tab", "profile_tab")
            .map { node(it, node("tab_icon", selected = it == selected)) }.toTypedArray(),
    )

    private fun instagram(vararg nodes: UiNode) = detector.detect(TargetApp.INSTAGRAM, node("root", *nodes))
    private fun youtube(vararg nodes: UiNode) = detector.detect(TargetApp.YOUTUBE, node("root", *nodes))
    private fun bar(selected: Int) = node("pivot_bar", node(null, *Array(5) { node(null, selected = it == selected) }))

    @Test fun `tells the Instagram tabs apart`() {
        assertEquals(Screen.INSTAGRAM_FEED, instagram(tabs("feed_tab")))
        assertEquals(Screen.INSTAGRAM_REELS, instagram(tabs("clips_tab")))
        assertEquals(Screen.INSTAGRAM_EXPLORE, instagram(tabs("search_tab")))
        assertEquals(Screen.INSTAGRAM_DIRECT, instagram(tabs("direct_tab")))
        assertEquals(Screen.INSTAGRAM_PROFILE, instagram(tabs("profile_tab")))
    }

    @Test fun `a profile or direct opened over the feed is not the feed`() {
        assertEquals(Screen.INSTAGRAM_PROFILE, instagram(node("profile_header_container"), tabs("feed_tab")))
        assertEquals(Screen.INSTAGRAM_DIRECT, instagram(node("message_list"), tabs("feed_tab")))
        assertEquals(Screen.INSTAGRAM_STORY, instagram(node("reel_viewer_root")))
    }

    @Test fun `a Reel opened from direct is from a friend until the user moves on`() {
        instagram(node("message_list"))
        assertEquals("a half-loaded frame keeps the origin", Screen.INSTAGRAM_UNKNOWN, instagram(node("loading")))
        val reel = node("clips_viewer_view_pager")
        assertEquals(Screen.INSTAGRAM_FRIEND_REEL, instagram(reel))
        detector.scrolled("clips_viewer_view_pager", 0)
        assertEquals(Screen.INSTAGRAM_FRIEND_REEL, instagram(reel))
        detector.scrolled("clips_viewer_view_pager", 1)
        assertEquals(Screen.INSTAGRAM_REELS, instagram(reel))
        instagram(node("message_list"))
        assertEquals("going back to direct allows the next one", Screen.INSTAGRAM_FRIEND_REEL, instagram(reel))
    }

    @Test fun `a Reel from anywhere else is Reels`() {
        val reel = node("clips_viewer_view_pager")
        assertEquals(Screen.INSTAGRAM_REELS, instagram(reel))
        instagram(tabs("profile_tab"))
        assertEquals(Screen.INSTAGRAM_REELS, instagram(reel))
        instagram(node("message_list"))
        assertEquals(Screen.INSTAGRAM_REELS, instagram(reel, tabs("clips_tab")))
    }

    @Test fun `tells the YouTube screens apart`() {
        assertEquals(Screen.YOUTUBE_HOME, youtube(bar(0)))
        assertEquals(Screen.YOUTUBE_SHORTS, youtube(bar(1)))
        assertEquals(Screen.YOUTUBE_SHORTS, youtube(node("reel_progress_bar", height = 1), bar(0)))
        assertEquals(Screen.YOUTUBE_SHORTS, youtube(node("reel_recycler", node("reel_player_page_container", height = 90), height = 90), bar(0)))
        assertEquals(Screen.YOUTUBE_SEARCH, youtube(node("search_query"), bar(0)))
        assertEquals(Screen.YOUTUBE_VIDEO, youtube(node("watch_player"), bar(0)))
    }

    @Test fun `a row of Shorts on another page is not Shorts`() {
        val card = node("reel_player_page_container", node("reel_progress_bar", width = 45, height = 1), width = 45, height = 35)
        val row = node("reel_recycler", card, card, height = 35)
        assertEquals(Screen.YOUTUBE_VIDEO, youtube(node("watch_player", height = 25), row))
        assertEquals(Screen.YOUTUBE_HOME, youtube(row, bar(0)))
        assertEquals(Screen.YOUTUBE_SEARCH, youtube(node("search_query", height = 5), row, bar(0)))
        val grid = node("reel_recycler", card, card, card, card, height = 80)
        assertEquals("tall, but made of small ones", Screen.YOUTUBE_HOME, youtube(grid, bar(0)))
    }

    @Test fun `a Reel playing inside the feed or a conversation is not Reels`() {
        val reel = node("clips_video_container", height = 62)
        assertEquals(Screen.INSTAGRAM_FEED, instagram(reel, tabs("feed_tab")))
        assertEquals("opened from the feed", Screen.INSTAGRAM_REELS, instagram(node("clips_viewer_view_pager", height = 88), tabs("feed_tab")))
        assertEquals(Screen.INSTAGRAM_DIRECT, instagram(node("message_list", node("clips_video_container", width = 60, height = 45))))
    }

    @Test fun `what it does not know is unknown`() {
        assertEquals(Screen.INSTAGRAM_UNKNOWN, instagram(node("something_new")))
        assertEquals(Screen.YOUTUBE_UNKNOWN, youtube(node("something_new")))
    }

    @Test fun `recognises blocked sites in any address form`() {
        assertEquals(Screen.WEB_YOUTUBE, SiteMatcher.match("m.youtube.com/watch?v=x"))
        assertEquals(Screen.WEB_YOUTUBE, SiteMatcher.match("https://youtu.be/abc"))
        assertEquals(Screen.WEB_INSTAGRAM, SiteMatcher.match("HTTPS://WWW.Instagram.com:443/reels/"))
        assertEquals(Screen.WEB_TIKTOK, SiteMatcher.match("vm.tiktok.com"))
        assertEquals(Screen.WEB_THREADS, SiteMatcher.match("threads.com/@someone"))
    }

    @Test fun `leaves other sites alone`() {
        listOf("example.com", "notyoutube.com", "youtube.com.example.org", "example.com/youtube.com", "como sair do instagram.com", "")
            .forEach { assertNull(it, SiteMatcher.match(it)) }
    }

    @Test fun `an invisible mark before the address does not hide the site`() {
        assertEquals(Screen.WEB_INSTAGRAM, SiteMatcher.match("\u200Einstagram.com"))
        assertEquals(Screen.WEB_YOUTUBE, SiteMatcher.match("\u200Eyoutube.com\u200F"))
    }

    @Test fun `a page stays known while the browser hides its address`() {
        val watch = SiteWatch()
        fun bar(text: String, focused: Boolean = false) = listOf(AddressBar(text, focused))
        assertNull(watch.read("browser", emptyList()))
        assertEquals(Screen.WEB_INSTAGRAM, watch.read("browser", bar("instagram.com")))
        assertEquals(Screen.WEB_INSTAGRAM, watch.read("browser", emptyList()))
        assertNull("another browser", watch.read("other", emptyList()))
        assertNull("typing a new address", watch.read("browser", bar("instagram.com", focused = true)))
        assertNull(watch.read("browser", bar("example.com")))
        assertNull(watch.read("browser", emptyList()))
    }
}
