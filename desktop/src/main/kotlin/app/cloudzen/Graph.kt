package app.cloudzen

import app.cloudzen.api.EventHub
import app.cloudzen.api.OpenCodeApi
import app.cloudzen.data.Hub
import app.cloudzen.data.Prefs
import app.cloudzen.runtime.RuntimeController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.swing.Swing

/** The app's singletons, created once at start (like Graph on the phone). */
object Graph {
    // one failed background job shows as a toast instead of an error dumped on the console mid-way
    val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Swing + kotlinx.coroutines.CoroutineExceptionHandler { _, e ->
        System.err.println("CloudZen: background job failed: $e"); e.printStackTrace()
        runCatching { hub.toasts.tryEmit(e.message?.take(200) ?: "Something went wrong") }
    })
    val prefs = Prefs()
    val api = OpenCodeApi(prefs)
    val runtime = RuntimeController(prefs, scope)
    /** Address of another computer's server, or empty for our own: EventHub reconnects when it changes. */
    val remote = MutableStateFlow(prefs.remoteUrl)
    val events = EventHub(api, runtime)
    val hub: Hub = Hub(api, events, prefs, scope)
    val usage = app.cloudzen.data.UsageTracker(api, prefs, events)
    val ocUpdater = app.cloudzen.runtime.OcUpdater(prefs, runtime, scope)

    fun start() {
        app.cloudzen.data.Scheduler.start()
        app.cloudzen.data.ToolCallFix.start()
        if (prefs.remoteUrl.isBlank()) runtime.start()
        events.start(scope)
        hub.start()
        usage.start()
        ocUpdater.start()
        // the phone syncs its chats and memory with this computer while Remote Control is on
        scope.launch { androidx.compose.runtime.snapshotFlow { prefs.remoteControl }.collect { app.cloudzen.data.SyncServer.follow(it) } }
    }

    fun useRemote(url: String, password: String) {
        prefs.remoteUrl = url.trim().trimEnd('/'); prefs.remotePassword = password
        remote.value = prefs.remoteUrl
        if (prefs.remoteUrl.isBlank()) runtime.start() else runtime.stop()
    }
}
