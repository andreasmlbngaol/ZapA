package id.andreasmlbngaol.zap_a.ui.components

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.NativeLong
import com.sun.jna.Platform
import com.sun.jna.Pointer
import java.awt.MouseInfo
import java.awt.Window

private interface X11Lib : Library {
    fun XOpenDisplay(displayName: String?): Pointer?
    fun XDefaultRootWindow(display: Pointer): NativeLong
    fun XInternAtom(display: Pointer, atomName: String, onlyIfExists: Boolean): NativeLong
    fun XUngrabPointer(display: Pointer, time: NativeLong): Int
    fun XSendEvent(
        display: Pointer,
        window: NativeLong,
        propagate: Boolean,
        eventMask: NativeLong,
        eventSend: Pointer,
    ): Int
    fun XFlush(display: Pointer): Int
    fun XCloseDisplay(display: Pointer): Int
}

private interface User32Lib : Library {
    fun ReleaseCapture(): Boolean
    fun SendMessageW(hWnd: Pointer, msg: Int, wParam: NativeLong, lParam: NativeLong): NativeLong
}

private val x11: X11Lib? by lazy {
    if (Platform.isLinux()) runCatching { Native.load("X11", X11Lib::class.java) }.getOrNull() else null
}

private val user32: User32Lib? by lazy {
    if (Platform.isWindows()) runCatching { Native.load("user32", User32Lib::class.java) }.getOrNull() else null
}

internal fun supportsNativeWindowMove(): Boolean = x11 != null || user32 != null

/**
 * Hands window dragging directly to the OS window manager so native edge-tiling,
 * split-screen snap, and maximize gestures work with our custom undecorated title bar.
 */
internal fun startNativeWindowMove(window: Window): Boolean {
    if (Platform.isWindows()) {
        val lib = user32 ?: return false
        return runCatching {
            val hwnd = Native.getComponentPointer(window) ?: return false
            lib.ReleaseCapture()
            lib.SendMessageW(hwnd, 0x00A1, NativeLong(2L), NativeLong(0L))
            true
        }.getOrDefault(false)
    }

    if (Platform.isLinux()) {
        val lib = x11 ?: return false
        return runCatching {
            val xid = Native.getWindowID(window)
            if (xid == 0L) return false
            val display = lib.XOpenDisplay(null) ?: return false
            try {
                val root = lib.XDefaultRootWindow(display)
                val atom = lib.XInternAtom(display, "_NET_WM_MOVERESIZE", false)
                if (atom.toLong() == 0L) return false
                val loc = MouseInfo.getPointerInfo()?.location ?: return false
                val tx = window.graphicsConfiguration?.defaultTransform
                val rootX = (loc.x * (tx?.scaleX ?: 1.0)).toLong()
                val rootY = (loc.y * (tx?.scaleY ?: 1.0)).toLong()

                lib.XUngrabPointer(display, NativeLong(0L))

                // 64-bit XClientMessageEvent padded to XEvent union size (192 bytes).
                val event = Memory(192L).apply { clear() }
                event.setInt(0L, 33) // ClientMessage
                event.setInt(16L, 1) // send_event = True
                event.setPointer(24L, display)
                event.setLong(32L, xid)
                event.setLong(40L, atom.toLong())
                event.setInt(48L, 32) // format = 32
                event.setLong(56L, rootX)
                event.setLong(64L, rootY)
                event.setLong(72L, 8L) // _NET_WM_MOVERESIZE_MOVE
                event.setLong(80L, 1L) // Button1
                event.setLong(88L, 1L) // source indication: normal app

                val mask = NativeLong((1L shl 20) or (1L shl 19)) // SubstructureRedirect | SubstructureNotify
                val sent = lib.XSendEvent(display, root, false, mask, event)
                lib.XFlush(display)
                sent != 0
            } finally {
                lib.XCloseDisplay(display)
            }
        }.getOrDefault(false)
    }

    return false
}
