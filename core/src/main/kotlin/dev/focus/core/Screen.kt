package dev.focus.core

/** The apps Focus knows from inside. */
enum class TargetApp : App { INSTAGRAM, YOUTUBE, TIKTOK, THREADS }

/** Every screen the rules can tell apart. */
enum class Screen(override val app: TargetApp, override val access: Access) : Place {
    INSTAGRAM_FEED(TargetApp.INSTAGRAM, Access.FREE),
    INSTAGRAM_REELS(TargetApp.INSTAGRAM, Access.NEVER),
    INSTAGRAM_EXPLORE(TargetApp.INSTAGRAM, Access.NEVER),
    INSTAGRAM_DIRECT(TargetApp.INSTAGRAM, Access.FREE),
    INSTAGRAM_PROFILE(TargetApp.INSTAGRAM, Access.FREE),
    INSTAGRAM_STORY(TargetApp.INSTAGRAM, Access.LIMITED),
    INSTAGRAM_FRIEND_REEL(TargetApp.INSTAGRAM, Access.LIMITED),
    INSTAGRAM_UNKNOWN(TargetApp.INSTAGRAM, Access.FREE),

    YOUTUBE_SHORTS(TargetApp.YOUTUBE, Access.NEVER),
    YOUTUBE_HOME(TargetApp.YOUTUBE, Access.FREE),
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

    override val key get() = name
    val isWeb get() = name.startsWith("WEB_")
    val isUnknown get() = name.endsWith("_UNKNOWN")
}
