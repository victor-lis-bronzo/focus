package dev.focus.app

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import dev.focus.app.ui.darkEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import dev.focus.app.backup.BackupException
import dev.focus.app.backup.BackupFile
import dev.focus.app.capture.CaptureTarget
import dev.focus.app.service.FocusService
import dev.focus.app.ui.BackupScreen
import dev.focus.app.ui.BrasaTheme
import dev.focus.app.ui.CaptureScreen
import dev.focus.app.ui.ChooseAppScreen
import dev.focus.app.ui.NewLimitScreen
import dev.focus.app.ui.HistoryScreen
import dev.focus.app.ui.Presenters
import dev.focus.app.ui.RequestScreen
import dev.focus.app.ui.RuleEditorScreen
import dev.focus.app.ui.RuleEditorUi
import dev.focus.app.ui.RulesScreen
import dev.focus.app.ui.RulesUi
import dev.focus.app.ui.SettingsScreen
import dev.focus.app.ui.SettingsUi
import dev.focus.app.ui.Tab
import dev.focus.app.ui.Texts
import dev.focus.app.ui.TodayScreen
import dev.focus.app.ui.TodayUi
import dev.focus.core.AppLimit
import dev.focus.core.AppSleep
import dev.focus.core.BackupRules
import dev.focus.core.ChangeRequest
import dev.focus.core.ChosenApp
import dev.focus.core.ClockState
import dev.focus.core.DayStats
import dev.focus.core.RuleKey
import dev.focus.core.RuleSet
import dev.focus.core.Statistics
import dev.focus.core.TargetApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    /** Grows each time the screen comes back, so everything is read again. */
    private val visits = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        darkEdgeToEdge()
        setContent { BrasaTheme { FocusPages(focus, visits.intValue) } }
    }

    override fun onStart() {
        super.onStart()
        started++
    }

    override fun onStop() {
        started--
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        visits.intValue++
    }

    companion object {
        @Volatile private var started = 0
        val showing get() = started > 0
    }
}

private sealed interface Page {
    data object Today : Page
    data object Rules : Page
    data class Request(val id: Long) : Page
    data class Rule(val keys: List<dev.focus.core.Rule>, val title: String? = null) : Page
    data object ChooseApp : Page
    data class NewLimit(val app: ChosenApp) : Page
    data object Settings : Page
    data object History : Page
    data object Backup : Page
    data object Capture : Page
}

/** Reads on the Focus thread whenever [keys] change and once a minute, so times on screen do not go stale. */
@Composable
private fun <T> loaded(focus: Focus, vararg keys: Any?, read: Focus.(ClockState) -> T): T? {
    var value by remember { mutableStateOf<T?>(null) }
    LaunchedEffect(*keys) {
        while (true) {
            value = focus.withStore(read)
            delay(60_000)
        }
    }
    return value
}

@Composable
private fun FocusPages(focus: Focus, visit: Int) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val stack = remember { mutableStateListOf<Page>(Page.Today) }
    var changes by remember { mutableIntStateOf(0) }
    val running by focus.serviceRunning.collectAsState()
    val settings = remember(visit, running) { settingsNow(context, running) }

    fun open(page: Page) { stack += page }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun tab(tab: Tab) { stack.clear(); stack += if (tab == Tab.TODAY) Page.Today else Page.Rules }
    fun changeApp(app: ChosenApp) = open(Page.Rule(listOf(AppLimit(app), AppSleep(app)), app.label))
    fun change(block: Focus.(ClockState) -> Unit) { scope.launch { focus.withStore(block); changes++ } }

    BackHandler(enabled = stack.size > 1 || stack.last() != Page.Today) { if (stack.size > 1) back() else tab(Tab.TODAY) }
    LaunchedEffect(Unit) { if (!settings.serviceOn) open(Page.Settings) }

    when (val page = stack.last()) {
        Page.Today -> loaded<TodayUi>(focus, visit, changes, settings) { time ->
            Presenters.today(
                Statistics(store, time.zone).today(time.now), store.incompleteDays(), time.now, time.zone,
                warning = if (settings.ready) null else "O Focus não está pronto. Toque para ver o que falta.",
            )
        }?.let { TodayScreen(it, ::tab, onWarning = { open(Page.Settings) }, onHistory = { open(Page.History) }) }

        Page.Rules -> loaded<RulesUi>(focus, visit, changes) { time ->
            Presenters.rules(store.rules(), ruleBook.waiting(time.now), time.now, time.zone)
        }?.let { RulesScreen(it, ::tab, { id -> open(Page.Request(id)) }, { keys -> open(Page.Rule(keys)) }, { open(Page.Settings) }, ::changeApp, { open(Page.ChooseApp) }) }

        is Page.Request -> {
            val request = loaded<Pair<ChangeRequest?, ClockState>>(focus, page, visit, changes) { time ->
                ruleBook.waiting(time.now).firstOrNull { it.id == page.id } to time
            }
            request?.let { (found, time) ->
                if (found == null) {
                    LaunchedEffect(page) { back() }
                } else {
                    RequestScreen(
                        summary = Texts.requestSummary(found),
                        day = Texts.requestDay(found, time.now, time.zone),
                        time = Texts.hour(found.confirmableAt, time.zone),
                        ready = found.canConfirm(time.now),
                        unchanged = Texts.unchanged(found),
                        onCancel = { change { ruleBook.cancel(page.id) } },
                        onConfirm = { change { ruleBook.confirm(page.id, it.now, it.now.atZone(it.zone).toLocalDate()) } },
                        onBack = ::back,
                    )
                }
            }
        }

        is Page.Rule -> loaded<RuleEditorUi>(focus, page, visit, changes) { time ->
            val rules = store.rules()
            val items = page.keys.map { RuleEditorUi.Item(it, rules.effective(it, time.now.atZone(time.zone).toLocalDate())) }
            if (page.title == null) RuleEditorUi(items) else RuleEditorUi(items, page.title)
        }?.let { ui ->
            RuleEditorScreen(ui, onChange = { key, value ->
                change { ruleBook.change(key, value, it.now, it.now.atZone(it.zone).toLocalDate()) }
                back()
            }, onBack = ::back)
        }

        Page.ChooseApp -> {
            val installed by produceState<List<ChosenApp>?>(null, visit) { value = withContext(Dispatchers.IO) { InstalledApps.list(context) } }
            val rules = loaded<RuleSet>(focus, visit, changes) { store.rules() }
            ChooseAppScreen(
                rules?.let { installed?.let { apps -> Presenters.choices(apps, it) } },
                onAdd = { open(Page.NewLimit(it)) },
                onChange = ::changeApp,
                onBlocked = { open(Page.Rule(listOf(it))) },
                onBack = ::back,
            )
        }

        is Page.NewLimit -> loaded<RuleSet>(focus, visit) { store.rules() }?.let { rules ->
            NewLimitScreen(
                page.app.label,
                Texts.sleepTimes(rules[RuleKey.SLEEP_START], rules[RuleKey.SLEEP_END], rules[RuleKey.WAKE_BLOCK]),
                onLimit = { minutes, sleeps ->
                    change { ruleBook.limit(page.app, minutes, sleeps, it.now, it.now.atZone(it.zone).toLocalDate()) }
                    tab(Tab.RULES)
                },
                onBack = ::back,
            )
        }

        Page.Settings -> {
            val unknown = loaded<List<String>>(focus, visit) {
                store.unknownScreens().map { "${Texts.name(TargetApp.valueOf(it.app))} ${it.version}" }
            }
            SettingsScreen(
                settings.copy(unknown = unknown.orEmpty()),
                onAccessibility = { context.openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS) },
                onAppInfo = { context.openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)) },
                onBattery = { context.openSettings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) },
                onHistory = { open(Page.History) },
                onBackup = { open(Page.Backup) },
                onCapture = { open(Page.Capture) },
                onBack = ::back,
            )
        }

        Page.History -> loaded<Pair<List<DayStats>, Set<LocalDate>>>(focus, visit) { time ->
            Statistics(store, time.zone).days(30, time.now) to store.incompleteDays()
        }?.let { (days, incomplete) -> HistoryScreen(days, incomplete, ::back) }

        Page.Backup -> BackupPage(focus, ::back) { changes++ }

        Page.Capture -> loaded<Pair<Boolean, Set<CaptureTarget>>>(focus, visit, changes) { store.captureEnabled to capture.saved() }
            ?.let { (enabled, saved) ->
                CaptureScreen(
                    enabled, saved,
                    onEnabled = { on -> change { store.captureEnabled = on; if (!on) capture.disarm() } },
                    onCapture = { target ->
                        change { if (store.captureEnabled) capture.arm(target, it.now) }
                        (context as? android.app.Activity)?.moveTaskToBack(true)
                    },
                    onBack = ::back,
                )
            }
    }
}

@Composable
private fun BackupPage(focus: Focus, onBack: () -> Unit, onRestored: () -> Unit) {
    val resolver = androidx.compose.ui.platform.LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            message = try {
                val text = focus.withStore { BackupFile.write(BackupRules.export(store, it.now), it.now) }
                withContext(Dispatchers.IO) {
                    (resolver.openOutputStream(uri, "wt") ?: throw IOException("no stream")).use { it.write(text.toByteArray()) }
                }
                "Backup salvo."
            } catch (_: IOException) {
                "Não deu para salvar o arquivo."
            }
        }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            message = try {
                val text = withContext(Dispatchers.IO) {
                    (resolver.openInputStream(uri) ?: throw IOException("no stream")).use { it.readBytes().decodeToString() }
                }
                val backup = BackupFile.read(text)
                focus.withStore { BackupRules.restore(store, backup, it.now, it.now.atZone(it.zone).toLocalDate()) }
                onRestored()
                "Backup trazido."
            } catch (e: BackupException) {
                e.message
            } catch (_: IOException) {
                "Não deu para ler o arquivo."
            }
        }
    }
    BackupScreen(message, { export.launch("focus-backup.json") }, { restore.launch(arrayOf("application/json", "application/octet-stream")) }, onBack)
}

private fun settingsNow(context: Context, running: Boolean): SettingsUi {
    val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
    val ours = ComponentName(context, FocusService::class.java)
    return SettingsUi(
        serviceOn = enabled.split(':').any { ComponentName.unflattenFromString(it) == ours },
        serviceRunning = running,
        batteryFree = context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName),
        unknown = emptyList(),
        captureAvailable = BuildConfig.CAPTURE_MODE,
        version = Texts.version(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
    )
}

private fun Context.openSettings(action: String, data: Uri? = null) {
    try {
        startActivity(Intent(action, data))
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
