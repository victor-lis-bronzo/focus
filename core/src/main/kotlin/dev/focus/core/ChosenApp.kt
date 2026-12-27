package dev.focus.core

import dev.focus.core.ElementNames.Packages

/** An app with rules: one Focus knows from inside, or one the user chose. */
sealed interface App

/** Any installed app the user chose to limit. The package is the app; [label] is only its name on screen. */
class ChosenApp(val packageName: String, val label: String = packageName) : App {
    override fun equals(other: Any?) = other is ChosenApp && other.packageName == packageName
    override fun hashCode() = packageName.hashCode()
    override fun toString() = "ChosenApp($packageName)"
}

/** A place the rules can tell apart. [key] is how it is stored and must never change. */
sealed interface Place {
    val app: App
    val access: Screen.Access
    val key: String
}

/** Focus does not look inside a chosen app: all of it is one place, with a limit. */
data class ChosenPlace(override val app: ChosenApp) : Place {
    override val access get() = Screen.Access.LIMITED
    override val key get() = StoredKeys.APP + app.packageName
}

/** What a stretch of use is counted as. */
sealed interface Usage {
    val key: String
}

data class ChosenUsage(val app: ChosenApp) : Usage {
    override val key get() = StoredKeys.APP + app.packageName
}

/** Minutes per day in a chosen app. Zero blocks it always; [NONE] means it is not limited at all. */
data class AppLimit(val app: ChosenApp) : Rule {
    override val key get() = StoredKeys.LIMIT + app.packageName
    override val default get() = NONE
    override val choices get() = CHOICES
    override fun looseness(value: Int) = if (value == NONE) Int.MAX_VALUE else value

    companion object {
        const val NONE = -1
        val MINUTES = listOf(15, 30, 45, 60, 90, 120)
        private val CHOICES = listOf(0) + MINUTES + NONE
    }
}

/** Whether a chosen app also closes during sleep and after waking. */
data class AppSleep(val app: ChosenApp) : Rule {
    override val key get() = StoredKeys.SLEEP + app.packageName
    override val default get() = 1
    override val choices get() = listOf(0, 1)
    override fun looseness(value: Int) = -value
}

/** The names under which things are stored. Unknown names give null, so an older Focus ignores newer records. */
object StoredKeys {
    internal const val APP = "APP:"
    internal const val LIMIT = "APP_LIMIT:"
    internal const val SLEEP = "APP_SLEEP:"

    fun place(key: String, app: (String) -> ChosenApp): Place? =
        chosen(key, APP, app)?.let(::ChosenPlace) ?: Screen.entries.firstOrNull { it.name == key }

    fun usage(key: String, app: (String) -> ChosenApp): Usage? =
        chosen(key, APP, app)?.let(::ChosenUsage) ?: UsageKind.entries.firstOrNull { it.name == key }

    fun rule(key: String, app: (String) -> ChosenApp): Rule? =
        chosen(key, LIMIT, app)?.let(::AppLimit)
            ?: chosen(key, SLEEP, app)?.let(::AppSleep)
            ?: RuleKey.entries.firstOrNull { it.name == key }

    private fun chosen(key: String, prefix: String, app: (String) -> ChosenApp) =
        if (key.startsWith(prefix) && key.length > prefix.length) app(key.removePrefix(prefix)) else null
}

private val OWN_RULES = setOf(Packages.INSTAGRAM, Packages.YOUTUBE)

/** The rule that blocks this app whole, when it is one of those and the rule is on. */
fun RuleSet.blockedBy(packageName: String): RuleKey? = when (packageName) {
    in Packages.TIKTOK -> RuleKey.BLOCK_TIKTOK
    Packages.THREADS -> RuleKey.BLOCK_THREADS
    else -> null
}?.takeIf { get(it) == 1 }

/**
 * Chosen apps by package, in alphabetical order. Apps with rules of their own keep them: a daily limit must not
 * replace the rules of Instagram and YouTube, nor open TikTok while it is always blocked.
 */
fun RuleSet.chosenApps(): Map<String, ChosenApp> = values.asSequence()
    .filter { it.value != AppLimit.NONE }
    .mapNotNull { (it.key as? AppLimit)?.app }
    .filter { it.packageName !in OWN_RULES && blockedBy(it.packageName) == null }
    .sortedBy { it.label.lowercase() }
    .associateBy { it.packageName }
