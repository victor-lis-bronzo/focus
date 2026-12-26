package dev.focus.app.capture

import dev.focus.core.TargetApp
import dev.focus.core.UiNode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant

/** Screens the owner has to show once, so the names in ElementNames can be checked. */
enum class CaptureTarget(val label: String, val app: TargetApp) {
    INSTAGRAM_FEED("Feed do Instagram", TargetApp.INSTAGRAM),
    INSTAGRAM_REELS("Aba Reels", TargetApp.INSTAGRAM),
    INSTAGRAM_EXPLORE("Explorar", TargetApp.INSTAGRAM),
    INSTAGRAM_DIRECT("Lista do direct", TargetApp.INSTAGRAM),
    INSTAGRAM_THREAD("Conversa do direct", TargetApp.INSTAGRAM),
    INSTAGRAM_PROFILE("Perfil", TargetApp.INSTAGRAM),
    INSTAGRAM_STORY("Story", TargetApp.INSTAGRAM),
    INSTAGRAM_FRIEND_REEL("Reel vindo do direct", TargetApp.INSTAGRAM),
    YOUTUBE_SHORTS("Shorts", TargetApp.YOUTUBE),
    YOUTUBE_HOME("Início do YouTube", TargetApp.YOUTUBE),
    YOUTUBE_SEARCH("Busca do YouTube", TargetApp.YOUTUBE),
    YOUTUBE_VIDEO("Vídeo longo", TargetApp.YOUTUBE),
}

/**
 * Saves the structure of one screen, chosen by the user, a few seconds later. Blocking stops only during that
 * countdown, otherwise the blocked screens could not be shown. Focus thread only.
 */
class CaptureMode(private val dir: File) {
    class Armed(val target: CaptureTarget, val at: Instant)

    var armed: Armed? = null
        private set

    fun arm(target: CaptureTarget, now: Instant) { armed = Armed(target, now.plusSeconds(COUNTDOWN_SECONDS)) }
    fun disarm() { armed = null }

    fun save(target: CaptureTarget, version: String, recognisedAs: String, root: UiNode): File {
        dir.mkdirs()
        val file = File(dir, "${target.name.lowercase()}.json")
        val json = JSONObject()
            .put("format", 4)
            .put("screen", target.name)
            .put("app_version", version)
            .put("recognised_as", recognisedAs)
            .put("tree", encode(root))
        file.writeText(json.toString(1))
        return file
    }

    fun saved(): Set<CaptureTarget> =
        CaptureTarget.entries.filterTo(HashSet()) { File(dir, "${it.name.lowercase()}.json").exists() }

    private fun encode(node: UiNode): JSONObject = JSONObject().apply {
        node.id?.let { put("id", it) }
        node.className?.let { put("class", it) }
        put("width", node.width).put("height", node.height).put("top", node.top).put("left", node.left)
        if (node.selected) put("selected", true)
        if (node.scrollable) put("scrollable", true)
        if (node.children.isNotEmpty()) put("children", JSONArray(node.children.map(::encode)))
    }

    companion object {
        const val COUNTDOWN_SECONDS = 20L
    }
}
