package id.andreasmlbngaol.zap_a.data

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference
import java.io.File

internal interface ZapaCLib : Library {
    fun zapa_create(configJson: String, errOut: PointerByReference): Pointer?
    fun zapa_command(engine: Pointer, cmdJson: String): Pointer?
    fun zapa_snapshot(engine: Pointer): Pointer?
    fun zapa_wait_wake(engine: Pointer, timeoutMs: Int): Long
    fun zapa_copy_frame(
        engine: Pointer,
        kind: String,
        outWidth: IntByReference,
        outHeight: IntByReference,
        outBuf: Pointer,
        bufCap: Long,
    ): Long
    fun zapa_free_string(ptr: Pointer?)
    fun zapa_destroy(engine: Pointer?)
}

internal object ZapNativeLoader {
    private val isWindows = System.getProperty("os.name").lowercase().contains("win")
    private val libFileName = if (isWindows) "zapa_bridge.dll" else "libzapa_bridge.so"

    @Volatile
    private var cached: ZapaCLib? = null

    fun load(): ZapaCLib {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val resolved = resolveLibraryPath()
                ?: error(
                    "Native engine library ($libFileName) not found. " +
                        "Build it with `cargo build -p zapa-bridge --lib` in zap-m3, " +
                        "or pass `-Dzapa.native.path=/path/to/$libFileName`."
                )
            val lib = Native.load(resolved.absolutePath, ZapaCLib::class.java)
            cached = lib
            return lib
        }
    }

    private fun resolveLibraryPath(): File? {
        val candidates = buildList {
            System.getProperty("zapa.native.path")?.takeIf { it.isNotBlank() }?.let { add(File(it)) }
            System.getenv("ZAPA_NATIVE_PATH")?.takeIf { it.isNotBlank() }?.let { add(File(it)) }
            val cwd = File(System.getProperty("user.dir"))
            // Bundled app directories (jpackage / portable / local native folder)
            add(File(cwd, "native/$libFileName"))
            add(File(cwd, libFileName))
            val appDir = System.getProperty("jpackage.app-path")?.let { File(it).parentFile }
            if (appDir != null) {
                add(File(appDir, libFileName))
                add(File(appDir, "native/$libFileName"))
                add(File(appDir, "../lib/app/$libFileName"))
            }
            // Development sibling checkout (~/Code/rust/zap-m3/target/{release,debug})
            val home = File(System.getProperty("user.home"))
            add(File(home, "Code/rust/zap-m3/target/release/$libFileName"))
            add(File(home, "Code/rust/zap-m3/target/debug/$libFileName"))
        }
        return candidates.firstOrNull { it.isFile }
    }

    fun takeOwnedString(lib: ZapaCLib, ptr: Pointer?): String? {
        if (ptr == null) return null
        return try {
            ptr.getString(0, "UTF-8")
        } finally {
            lib.zapa_free_string(ptr)
        }
    }

    fun readFrameBuffer(
        lib: ZapaCLib,
        engine: Pointer,
        kind: String,
        scratch: Memory,
        capacity: Long,
    ): Triple<Int, Int, ByteArray>? {
        val w = IntByReference(0)
        val h = IntByReference(0)
        val copied = lib.zapa_copy_frame(engine, kind, w, h, scratch, capacity)
        if (copied <= 0L || w.value <= 0 || h.value <= 0) return null
        val bytes = ByteArray(copied.toInt())
        scratch.read(0, bytes, 0, bytes.size)
        return Triple(w.value, h.value, bytes)
    }
}
