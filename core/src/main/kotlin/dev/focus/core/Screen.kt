package dev.focus.core

enum class TargetApp { INSTAGRAM, YOUTUBE, TIKTOK, THREADS }

/** Every screen the rules can tell apart. */
enum class Screen(val app: TargetApp, val access: Access) {
    INSTAGRAM_FEED(TargetApp.INSTAGRAM, Access.NEVER),
    INSTAGRAM_REELS(TargetApp.INSTAGRAM, Access.NEVER),
    INSTAGRAM_EXPLORE(TargetApp.INSTAGRAM, Access.NEVER),
    INSTAGRAM_DIRECT(TargetApp.INSTAGRAM, Access.FREE),
    INSTAGRAM_PROFILE(TargetApp.INSTAGRAM, Access.FREE),
    INSTAGRAM_STORY(TargetApp.INSTAGRAM, Access.LIMITED),
    INSTAGRAM_FRIEND_REEL(TargetApp.INSTAGRAM, Access.LIMITED),
    INSTAGRAM_UNKNOWN(TargetApp.INSTAGRAM, Access.FREE),

    YOUTUBE_SHORTS(TargetApp.YOUTUBE, Access.NEVER),
    YOUTUBE_HOME(TargetApp.YOUTUBE, Access.NEVER),
    YOUTUBE_SEARCH(TargetApp.YOUTUBE, Access.FREE),
    YOUTUBE_VIDEO(TargetApp.YOUTUBE, Access.LIMITED),
    YOUTUBE_UNKNOWN(TargetApp.YOUTUBE, Access.FREE),

    TIKTOK(TargetApp.TIKTOK, Access.NEVER),
    THREADS(TargetApp.THREADS, Access.NEVER),

    WEB_INSTAGRAM(TargetApp.INSTAGRAM, Access.NEVER),
    WEB_YOUTUBE(TargetApp.YOUTUBE, Access.NEVER),
    WEB_TIKTOK(TargetApp.TIKTOK, Access.NEVER),
    WEB_THREADS(TargetApp.THREADS, Access.NEVER),
    ;

    enum class Access { NEVER, LIMITED, FREE }

    val isWeb get() = name.startsWith("WEB_")
    val isUnknown get() = name.endsWith("_UNKNOWN")

    /** Where the official app opens by itself. The user cannot choose it, so entering leads somewhere else. */
    val isLanding get() = this == INSTAGRAM_FEED || this == YOUTUBE_HOME
}
