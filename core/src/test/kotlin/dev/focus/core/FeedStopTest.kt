package dev.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/** Invented structures, in pixels of a 1080 x 2340 screen. */
class FeedStopTest {
    private fun node(
        id: String? = null, top: Int = 0, height: Int = 0, width: Int = 1080,
        scrollable: Boolean = false, className: String? = null, left: Int = 0, vararg children: UiNode,
    ) = UiNode(id, className, false, scrollable, width, height, top, left, children.toList())

    private val tabs = node("tab_bar", 2150, 190, children = Array(5) { node(if (it == 0) "feed_tab" else "tab$it", 2150, 190, 216, left = it * 216) })
    private val post = node("post", 700, 1400)
    private fun window(vararg children: UiNode) = node(height = 2340, children = children)
    private fun list(vararg children: UiNode) = node("list", 300, 1850, scrollable = true, className = "RecyclerView", children = children)

    // Expected test: blocking-rules/T8
    @Test fun `covers from the stories to the bottom bar`() {
        val stories = node("reels_tray_container", 300, 330)
        assertEquals(FeedStop.Step.Cover(630, 2150), FeedStop.step(window(list(stories, post), tabs)))
    }

    /** The bar seen on the real phone, and only one of its names is known. */
    private fun floating(holder: String, left: Int, width: Int) = node(holder, 2158, 140, width, left = left, children = Array(5) {
        node(if (it == 0) "feed_tab" else "tab$it", 2158, 140, 200, left = 45 + it * 198)
    })

    @Test fun `around a floating bar the posts are covered down to the end`() {
        val content = list(node("reels_tray_container", 300, 330), post)
        assertEquals(
            FeedStop.Step.Cover(630, 2340, FeedStop.Box(45, 2158, 1035, 2298)),
            FeedStop.step(window(content, floating("bar", 45, 990))),
        )
        assertEquals(
            "a holder from side to side, with the tabs floating inside",
            FeedStop.Step.Cover(630, 2340, FeedStop.Box(45, 2158, 1037, 2298)),
            FeedStop.step(window(content, floating("holder", 0, 1080))),
        )
    }

    @Test fun `a bar from side to side is left alone`() {
        val bar = node("bar", 2150, 190, children = Array(5) { node(if (it == 0) "feed_tab" else "tab$it", 2150, 190, 216, left = it * 216) })
        assertEquals(FeedStop.Step.Cover(630, 2150), FeedStop.step(window(list(node("reels_tray_container", 300, 330), post), bar)))
    }

    @Test fun `the cover follows stories partly scrolled away`() {
        val stories = node("reels_tray_container", 300, 90)
        assertEquals(FeedStop.Step.Cover(390, 2150), FeedStop.step(window(list(stories, post), tabs)))
    }

    @Test fun `stories with another name are found by their shape`() {
        val stories = node("renamed", 300, 330, scrollable = true)
        assertEquals(FeedStop.Step.Cover(630, 2150), FeedStop.step(window(list(stories, post), tabs)))
    }

    @Test fun `filters, carousels and photos are not stories`() {
        val filters = node("filters", 200, 100, scrollable = true)
        val carousel = node("suggested", 1400, 400, scrollable = true)
        val photos = node("photos", 400, 1350, scrollable = true)
        assertEquals(FeedStop.Step.ScrollBack, FeedStop.step(window(filters, list(photos, carousel), tabs)))
    }

    // Expected test: blocking-rules/T9
    @Test fun `a feed scrolled past the stories goes back`() {
        assertEquals(FeedStop.Step.ScrollBack, FeedStop.step(window(list(post), tabs)))
    }

    @Test fun `pages that move sideways are never scrolled`() {
        val pager = node("pager", 0, 2150, scrollable = true, className = "androidx.viewpager.widget.ViewPager", children = arrayOf(post))
        val window = window(pager, tabs)
        assertFalse(FeedStop.isList(pager, window))
        assertNull(FeedStop.step(window))
    }

    @Test fun `nothing happens when the parts are unknown`() {
        assertNull(FeedStop.step(window(post, tabs)))
        assertNull("no bottom bar", FeedStop.step(window(list(node("reels_tray_container", 300, 330), post))))
    }
}
