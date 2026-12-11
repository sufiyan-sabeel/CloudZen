package com.sabeel.cloudzen

import com.sabeel.cloudzen.data.Sync
import com.sabeel.cloudzen.data.BugReport
import com.sabeel.cloudzen.runtime.OcUpdater
import com.sabeel.cloudzen.data.I18n
import android.app.Application
import com.sabeel.cloudzen.api.EventHub
import com.sabeel.cloudzen.api.OpenCodeApi
import com.sabeel.cloudzen.data.Brain
import com.sabeel.cloudzen.data.Catalog
import com.sabeel.cloudzen.data.LiveNotify
import com.sabeel.cloudzen.data.PhoneBridge
import com.sabeel.cloudzen.data.Devices
import com.sabeel.cloudzen.data.ChatHub
import com.sabeel.cloudzen.data.Memory
import com.sabeel.cloudzen.data.Prefs
import com.sabeel.cloudzen.data.Scheduler
import com.sabeel.cloudzen.data.UsageTracker
import com.sabeel.cloudzen.runtime.RuntimeController
import com.sabeel.cloudzen.runtime.RuntimePaths
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.sabeel.cloudzen.data.Vault

class OcApp : Application() {
    @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
    override fun onCreate() {
        // our own toolbar over selected text (Copy / Select all / Reply / Read aloud), via LocalTextToolbar
        androidx.compose.foundation.ComposeFoundationFlags.isNewContextMenuEnabled = false
        super.onCreate()
        Graph.init(this)
    }
}

/** Single place where dependencies are wired up: the app is small, no DI framework needed. */
object Graph {
    lateinit var app: Application
    // one failed background job (a dropped connection, a file gone) shows as a toast instead of closing the app
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + kotlinx.coroutines.CoroutineExceptionHandler { _, e ->
        android.util.Log.e("CloudZen", "background job failed", e)
        if (::chats.isInitialized) chats.toasts.tryEmit(e.message?.take(200) ?: "Something went wrong")
    })
    lateinit var prefs: Prefs
    /** False in UI previews, where the app never started. */
    fun isPrefsReady() = ::prefs.isInitialized
    lateinit var paths: RuntimePaths
    lateinit var runtime: RuntimeController
    lateinit var devices: Devices
    lateinit var api: OpenCodeApi
    lateinit var events: EventHub
    lateinit var chats: ChatHub
    lateinit var usage: UsageTracker
    lateinit var catalog: Catalog
    lateinit var ocUpdater: OcUpdater

    fun init(a: Application) {
        app = a
        BugReport.recordCrashes(a)
        prefs = Prefs(a)
        I18n.lang = prefs.language
        paths = RuntimePaths(a)
        devices = Devices(prefs)
        api = OpenCodeApi(prefs)
        runtime = RuntimeController(a, paths, prefs, api)
        // people who used the app before the welcome screen existed don't see it again
        if (!prefs.onboarded && paths.rootfsReady && prefs.loginSeen) prefs.onboarded = true
        // no local server on this phone: the tour waits for it, so go straight to the app and connect a computer
        if (!paths.localSupported) { prefs.onboarded = true; prefs.loginSeen = true }
        events = EventHub(api, runtime)
        chats = ChatHub(api, events, prefs)
        usage = UsageTracker(a, api, prefs, events)
        catalog = Catalog(api, prefs, events)
        events.start(scope)
        chats.start()
        catalog.start()
        usage.start()
        ocUpdater = OcUpdater(runtime, scope).also { it.start() }
        Sync.start(a)
        Scheduler.load(a)
        PhoneBridge.start()
        LiveNotify.start()
        // the server is up: connect the "phone" MCP to it (the config entry changes only when needed)
        scope.launch { runtime.state.collect { if (it is com.sabeel.cloudzen.runtime.RuntimeState.Running) PhoneBridge.register() } }
        Memory.sync()
        Brain.install()
        Vault.restore()
        Vault.reconcileAccount()
        scope.launch(Dispatchers.IO) { while (true) { Vault.save(); Vault.reconcileAccount(); delay(30_000) } }
    }
}
