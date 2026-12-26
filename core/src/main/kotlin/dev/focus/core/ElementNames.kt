package dev.focus.core

/**
 * Internal element names of the official apps. This is the only file to fix when an app update breaks
 * recognition.
 *
 * NOT CONFIRMED ON THE REAL PHONE: every name here is a hypothesis until the owner captures the screens
 * (issue #1). `feed_tab`, `clips_tab` and `reel_progress_bar` come from the detectors of
 * https://github.com/atick-faisal/Shorts-Blocker (Apache-2.0), tested by its author with Instagram 300-320
 * and YouTube 18-19; no code was copied. The others are guesses from known resource names.
 *
 * Names are compared without the package prefix (`com.instagram.android:id/feed_tab` is `feed_tab`).
 */
object ElementNames {
    object Packages {
        const val INSTAGRAM = "com.instagram.android"
        const val YOUTUBE = "com.google.android.youtube"
        const val THREADS = "com.instagram.barcelona"
        val TIKTOK = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.zhiliaoapp.musically.go")
        const val CHROME = "com.android.chrome"
        const val SAMSUNG_INTERNET = "com.sec.android.app.sbrowser"
        val BROWSERS = setOf(CHROME, SAMSUNG_INTERNET)
    }

    object Instagram {
        const val FEED_TAB = "feed_tab"
        const val REELS_TAB = "clips_tab"
        const val EXPLORE_TAB = "search_tab"
        const val PROFILE_TAB = "profile_tab"
        const val DIRECT_TAB = "direct_tab"

        /** Stories are called "reel" inside the app; Reels are called "clips". */
        val STORY = setOf("reel_viewer_root", "reel_viewer_media_layout", "reel_viewer_header", "reel_viewer_progress_bar")

        /** Row of stories at the top of the feed. */
        val STORIES = setOf("reels_tray_container")

        /** The feed and direct may show a Reel in place with these names, so they count only when they take up the window. */
        val REEL_VIEWER = setOf("clips_viewer_view_pager", "clips_viewer_video_layout", "clips_video_container", "clips_viewer_container")
        val REEL_PAGER = setOf("clips_viewer_view_pager")
        val DIRECT = setOf(
            "inbox_refreshable_thread_list_recyclerview",
            "direct_inbox_container",
            "direct_thread_header",
            "message_list",
            "thread_message_list",
            "row_thread_composer_edittext",
        )
        val PROFILE = setOf("profile_header_container", "row_profile_header", "profile_viewpager", "profile_tab_layout")

        /** Clicked to leave a blocked screen for direct. */
        val OPEN_DIRECT = listOf(DIRECT_TAB, "action_bar_inbox_button")
    }

    object YouTube {
        /** Also used for rows of Shorts on other pages, so they count only when they take up the window. */
        val SHORTS = setOf("reel_recycler", "reel_player_page_container", "reel_watch_player")

        /** Too thin to take up the window; in the player it goes from side to side. */
        const val SHORTS_PROGRESS = "reel_progress_bar"
        val VIDEO = setOf("watch_player", "watch_panel", "player_fragment_container", "watch_while_time_bar_view")
        val SEARCH = setOf("search_edit_text", "search_query", "search_results_container")

        /** Bottom bar; its first item is the home feed and the second is Shorts. */
        const val BOTTOM_BAR = "pivot_bar"

        /** Clicked to leave a blocked screen for search. */
        val OPEN_SEARCH = listOf("menu_item_search", "search_button")
    }

    object Browser {
        val ADDRESS_BAR = setOf("url_bar", "location_bar_edit_text", "custom_tab_toolbar_url")
    }
}
