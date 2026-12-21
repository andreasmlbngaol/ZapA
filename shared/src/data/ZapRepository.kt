package id.andreasmlbngaol.zap_a.data

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo
import java.io.Closeable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class ZapRepository(
    private val config: EngineConfig = EngineConfig(),
) : Closeable {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = true
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val engineExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "zapa-engine-worker").apply { isDaemon = true }
    }
    private val closed = AtomicBoolean(false)
    private val refreshQueued = AtomicBoolean(false)

    private var lib: ZapaCLib? = null
    private var handle: Pointer? = null
    private var wakeJob: Job? = null

    private val _state = MutableStateFlow(ZapSnapshot())
    val state: StateFlow<ZapSnapshot> = _state.asStateFlow()

    private val _startupError = MutableStateFlow<String?>(null)
    val startupError: StateFlow<String?> = _startupError.asStateFlow()

    private val _alreadyRunning = MutableStateFlow(false)
    val alreadyRunning: StateFlow<Boolean> = _alreadyRunning.asStateFlow()

    private val _videoFrame = MutableStateFlow<ImageBitmap?>(null)
    val videoFrame: StateFlow<ImageBitmap?> = _videoFrame.asStateFlow()

    private val _callLocalFrame = MutableStateFlow<ImageBitmap?>(null)
    val callLocalFrame: StateFlow<ImageBitmap?> = _callLocalFrame.asStateFlow()

    private val _callRemoteFrame = MutableStateFlow<ImageBitmap?>(null)
    val callRemoteFrame: StateFlow<ImageBitmap?> = _callRemoteFrame.asStateFlow()

    private var lastVideoSeq = 0L
    private var lastCallLocalSeq = 0L
    private var lastCallRemoteSeq = 0L
    private val frameScratch by lazy { Memory(1280L * 720L * 4L) }

    fun start() {
        if (handle != null || closed.get()) return
        engineExecutor.execute {
            try {
                val nativeLib = ZapNativeLoader.load()
                val errOut = PointerByReference()
                val cfgJson = json.encodeToString(config)
                val ptr = nativeLib.zapa_create(cfgJson, errOut)
                if (ptr == null) {
                    val errMsg = ZapNativeLoader.takeOwnedString(nativeLib, errOut.value)
                        ?: "Failed to create ZapA native engine"
                    if (errMsg.startsWith("ALREADY_RUNNING_")) {
                        _alreadyRunning.value = true
                    } else {
                        _startupError.value = errMsg
                    }
                    return@execute
                }
                lib = nativeLib
                handle = ptr
                refreshSnapshotLocked(nativeLib, ptr)
                startWakeLoop(nativeLib, ptr)
            } catch (t: Throwable) {
                _startupError.value = t.message ?: t.toString()
            }
        }
    }

    private fun startWakeLoop(nativeLib: ZapaCLib, ptr: Pointer) {
        wakeJob = scope.launch {
            while (isActive && !closed.get()) {
                nativeLib.zapa_wait_wake(ptr, 250)
                if (closed.get()) break
                if (refreshQueued.compareAndSet(false, true)) {
                    engineExecutor.execute {
                        refreshQueued.set(false)
                        if (!closed.get()) {
                            refreshSnapshotLocked(nativeLib, ptr)
                        }
                    }
                }
            }
        }
    }

    private fun refreshSnapshotLocked(nativeLib: ZapaCLib, ptr: Pointer) {
        val raw = ZapNativeLoader.takeOwnedString(nativeLib, nativeLib.zapa_snapshot(ptr)) ?: return
        val snap = runCatching { json.decodeFromString<ZapSnapshot>(raw) }.getOrElse { err ->
            System.err.println("ZapA snapshot decode error: ${err.message}")
            return
        }
        _state.value = snap

        snap.videoPlayer?.let { vp ->
            if (vp.frameSeq != lastVideoSeq && vp.width > 0 && vp.height > 0) {
                lastVideoSeq = vp.frameSeq
                copyFrameAsBitmap(nativeLib, ptr, "video")?.let { _videoFrame.value = it }
            }
        } ?: run {
            if (_videoFrame.value != null) {
                _videoFrame.value = null
                lastVideoSeq = 0L
            }
        }

        snap.activeCall?.let { call ->
            if (call.hasLocalFrame && call.localFrameSeq != lastCallLocalSeq) {
                lastCallLocalSeq = call.localFrameSeq
                copyFrameAsBitmap(nativeLib, ptr, "callLocal")?.let { _callLocalFrame.value = it }
            } else if (!call.hasLocalFrame && _callLocalFrame.value != null) {
                _callLocalFrame.value = null
                lastCallLocalSeq = 0L
            }
            if (call.hasRemoteFrame && call.remoteFrameSeq != lastCallRemoteSeq) {
                lastCallRemoteSeq = call.remoteFrameSeq
                copyFrameAsBitmap(nativeLib, ptr, "callRemote")?.let { _callRemoteFrame.value = it }
            } else if (!call.hasRemoteFrame && _callRemoteFrame.value != null) {
                _callRemoteFrame.value = null
                lastCallRemoteSeq = 0L
            }
        } ?: run {
            if (_callLocalFrame.value != null || _callRemoteFrame.value != null) {
                _callLocalFrame.value = null
                _callRemoteFrame.value = null
                lastCallLocalSeq = 0L
                lastCallRemoteSeq = 0L
            }
        }
    }

    private fun copyFrameAsBitmap(nativeLib: ZapaCLib, ptr: Pointer, kind: String): ImageBitmap? {
        val (w, h, rgba) = ZapNativeLoader.readFrameBuffer(
            nativeLib, ptr, kind, frameScratch, frameScratch.size(),
        ) ?: return null
        return runCatching {
            val bitmap = Bitmap()
            val info = ImageInfo(w, h, ColorType.RGBA_8888, ColorAlphaType.PREMUL)
            bitmap.allocPixels(info)
            bitmap.installPixels(info, rgba, w * 4)
            bitmap.setImmutable()
            bitmap.asComposeImageBitmap()
        }.getOrNull()
    }

    fun send(payload: JsonObject) {
        if (closed.get()) return
        engineExecutor.execute {
            val nativeLib = lib ?: return@execute
            val ptr = handle ?: return@execute
            if (closed.get()) return@execute
            val cmdJson = json.encodeToString(JsonObject.serializer(), payload)
            val resRaw = ZapNativeLoader.takeOwnedString(nativeLib, nativeLib.zapa_command(ptr, cmdJson))
            if (resRaw != null) {
                val res = runCatching { json.decodeFromString<CommandResult>(resRaw) }.getOrNull()
                if (res != null && !res.ok) {
                    System.err.println("ZapA command error (${payload["type"]}): ${res.error}")
                }
            }
            refreshSnapshotLocked(nativeLib, ptr)
        }
    }

    fun cmd(type: String, block: kotlinx.serialization.json.JsonObjectBuilder.() -> Unit = {}) {
        send(buildJsonObject {
            put("type", type)
            block()
        })
    }

    // Convenience typed helpers for frequent UI interactions.
    fun setWindowState(focused: Boolean, hidden: Boolean) = cmd("setWindowState") {
        put("focused", focused); put("hidden", hidden)
    }
    fun setComposer(text: String) = cmd("setComposer") { put("text", text) }
    fun sendComposer() = cmd("sendComposer")
    fun sendText(chat: String, text: String, quotingId: String? = null, quotingChat: String? = null) =
        cmd("sendText") {
            put("chat", chat)
            put("text", text)
            put("quotingId", quotingId)
            put("quotingChat", quotingChat)
        }
    fun openChat(id: String) = cmd("openChat") { put("id", id) }
    fun closeChat() = cmd("closeChat")
    fun setPage(page: String) = cmd("setPage") { put("page", page) }
    fun toggleSettings() = cmd("toggleSettings")
    fun toggleSidebar() = cmd("toggleSidebar")
    fun search(query: String) = cmd("search") { put("query", query) }
    fun setChatFilter(filter: String) = cmd("setChatFilter") { put("filter", filter) }
    fun selectLabel(id: String?) = cmd("selectLabel") { put("id", id) }
    fun showArchived(show: Boolean) = cmd("showArchived") { put("show", show) }
    fun toggleStarred() = cmd("toggleStarred")
    fun showAllUnread(show: Boolean) = cmd("showAllUnread") { put("show", show) }
    fun sendFiles(paths: List<String>) = cmd("sendFiles") {
        putJsonArray("paths") { paths.forEach { add(JsonPrimitive(it)) } }
    }
    fun dismissToast(index: Int) = cmd("dismissToast") { put("index", index) }
    fun setTheme(theme: String) = cmd("setTheme") { put("theme", theme) }
    fun requestCloseWindow() = cmd("requestCloseWindow")
    fun quit() = cmd("quit")
    fun showWindow() = cmd("showWindow")

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        wakeJob?.cancel()
        scope.cancel()
        val future = engineExecutor.submit {
            val nativeLib = lib
            val ptr = handle
            handle = null
            lib = null
            if (nativeLib != null && ptr != null) {
                nativeLib.zapa_destroy(ptr)
            }
        }
        try {
            future.get(3, java.util.concurrent.TimeUnit.SECONDS)
        } catch (_: Throwable) {
            // Best-effort bounded wait on shutdown.
        }
        engineExecutor.shutdownNow()
    }
}
