package id.andreasmlbngaol.zap_a

import androidx.compose.runtime.*
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import id.andreasmlbngaol.zap_a.data.EngineConfig
import id.andreasmlbngaol.zap_a.data.ZapRepository
import id.andreasmlbngaol.zap_a.resources.Res
import id.andreasmlbngaol.zap_a.resources.zapa_app_icon
import org.jetbrains.compose.resources.painterResource
import java.awt.Component
import java.awt.Container
import java.awt.Dimension
import java.awt.Frame
import java.awt.Window as AwtWindow
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.dnd.DnDConstants
import java.awt.dnd.DropTarget
import java.awt.dnd.DropTargetDragEvent
import java.awt.dnd.DropTargetDropEvent
import java.awt.dnd.DropTargetEvent
import java.awt.dnd.DropTargetListener
import java.awt.event.ContainerEvent
import java.awt.event.ContainerListener
import java.awt.event.WindowEvent
import java.awt.event.WindowFocusListener
import java.awt.event.WindowStateListener
import java.io.File
import java.io.Reader
import java.net.URI
import javax.swing.SwingUtilities

private val URI_LIST_STRING_FLAVOR = runCatching {
    DataFlavor("text/uri-list;class=java.lang.String")
}.getOrNull()

private val URI_LIST_READER_FLAVOR = runCatching {
    DataFlavor("text/uri-list;class=java.io.Reader")
}.getOrNull()

private fun supportsDroppedFiles(transferable: Transferable): Boolean {
    if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) return true
    if (URI_LIST_STRING_FLAVOR != null && transferable.isDataFlavorSupported(URI_LIST_STRING_FLAVOR)) return true
    if (URI_LIST_READER_FLAVOR != null && transferable.isDataFlavorSupported(URI_LIST_READER_FLAVOR)) return true
    if (transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) return true
    return false
}

@Suppress("UNCHECKED_CAST")
private fun extractDroppedFiles(transferable: Transferable): List<String> {
    if (transferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
        val list = runCatching {
            transferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<File>
        }.getOrNull().orEmpty()
        val paths = list.filter { it.isFile }.map { it.absolutePath }
        if (paths.isNotEmpty()) return paths
    }

    val rawUriList = when {
        URI_LIST_STRING_FLAVOR != null && transferable.isDataFlavorSupported(URI_LIST_STRING_FLAVOR) ->
            runCatching { transferable.getTransferData(URI_LIST_STRING_FLAVOR) as? String }.getOrNull()
        URI_LIST_READER_FLAVOR != null && transferable.isDataFlavorSupported(URI_LIST_READER_FLAVOR) ->
            runCatching { (transferable.getTransferData(URI_LIST_READER_FLAVOR) as? Reader)?.readText() }.getOrNull()
        transferable.isDataFlavorSupported(DataFlavor.stringFlavor) ->
            runCatching { transferable.getTransferData(DataFlavor.stringFlavor) as? String }.getOrNull()
        else -> null
    }.orEmpty()

    return rawUriList.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") && it.startsWith("file:") }
        .mapNotNull { uriStr ->
            runCatching { File(URI(uriStr)) }.getOrNull()?.takeIf { it.isFile }?.absolutePath
        }
        .toList()
}

fun main(args: Array<String>) {
    // Set desktop app/window class name before AWT creates any window so GNOME/Zorin
    // shows "ZapA" instead of "id-andreasmlbngaol-zap_a-MainKt".
    System.setProperty("apple.awt.application.name", "ZapA")
    runCatching {
        val toolkit = java.awt.Toolkit.getDefaultToolkit()
        if (toolkit.javaClass.name == "sun.awt.X11.XToolkit") {
            val field = toolkit.javaClass.getDeclaredField("awtAppClassName")
            field.isAccessible = true
            field.set(toolkit, "ZapA")
        }
    }

    val demo = args.contains("--demo") || System.getProperty("zapa.demo") == "true"
    val startHidden = args.contains("--start-hidden")
    val verbose = args.contains("--verbose") || args.contains("-v")
    val demoPage = args.firstOrNull { it.startsWith("--demo-page=") }?.removePrefix("--demo-page=")
    val target = args.firstOrNull { !it.startsWith("-") && (it.startsWith("whatsapp://") || it.contains("wa.me/") || it.all { ch -> ch.isDigit() || ch == '+' }) }
    val invite = args.firstOrNull { it.contains("chat.whatsapp.com/") }

    val repository = ZapRepository(
        EngineConfig(
            demo = demo,
            startHidden = startHidden,
            target = target,
            invite = invite,
            verbose = verbose,
            demoPage = demoPage,
        ),
    )
    repository.start()

    application {
        val state by repository.state.collectAsState()
        val alreadyRunning by repository.alreadyRunning.collectAsState()
        val windowState = rememberWindowState(size = DpSize(1200.dp, 780.dp))
        var windowVisible by remember { mutableStateOf(!startHidden) }
        var awtWindow by remember { mutableStateOf<AwtWindow?>(null) }

        val exitCleanly: () -> Unit = {
            repository.close()
            exitApplication()
            kotlin.system.exitProcess(0)
        }

        val showAndFocus: () -> Unit = {
            windowVisible = true
            windowState.isMinimized = false
            SwingUtilities.invokeLater {
                awtWindow?.apply {
                    isVisible = true
                    if (this is Frame) {
                        extendedState = extendedState and Frame.ICONIFIED.inv()
                    }
                    toFront()
                    requestFocus()
                }
            }
        }

        val handleClose: () -> Unit = {
            if (state.settings.keepRunningInBackground && !state.demo) {
                windowVisible = false
                repository.setWindowState(focused = false, hidden = true)
            } else {
                exitCleanly()
            }
        }

        // Handle tray Show / Focus / Hide / Quit and single-instance wake at the application root
        // so they work reliably even while Window(visible = false) is hidden in the tray.
        LaunchedEffect(alreadyRunning) {
            if (alreadyRunning) exitCleanly()
        }
        LaunchedEffect(state.revision) {
            if (state.wantsQuit) {
                exitCleanly()
                return@LaunchedEffect
            }
            if (state.wantsShow || state.wantsFocus) {
                showAndFocus()
                return@LaunchedEffect
            }
            if (state.windowHidden && windowVisible && !state.demo) {
                windowVisible = false
            }
        }

        Window(
            onCloseRequest = handleClose,
            visible = windowVisible,
            state = windowState,
            title = if (demo) "ZapA Demo" else "ZapA",
            icon = painterResource(Res.drawable.zapa_app_icon),
            undecorated = true,
            resizable = true,
        ) {
            LaunchedEffect(window) {
                awtWindow = window
            }
            window.minimumSize = Dimension(520, 420)
            var isDraggingFiles by remember { mutableStateOf(false) }

            DisposableEffect(window) {
                val attached = mutableSetOf<Component>()
                val listener = object : DropTargetListener {
                    override fun dragEnter(dtde: DropTargetDragEvent) {
                        if (supportsDroppedFiles(dtde.transferable)) {
                            SwingUtilities.invokeLater { isDraggingFiles = true }
                            dtde.acceptDrag(DnDConstants.ACTION_COPY)
                        } else {
                            dtde.rejectDrag()
                        }
                    }

                    override fun dragOver(dtde: DropTargetDragEvent) {
                        if (supportsDroppedFiles(dtde.transferable)) {
                            dtde.acceptDrag(DnDConstants.ACTION_COPY)
                        } else {
                            dtde.rejectDrag()
                        }
                    }

                    override fun dropActionChanged(dtde: DropTargetDragEvent) = Unit

                    override fun dragExit(dte: DropTargetEvent) {
                        SwingUtilities.invokeLater { isDraggingFiles = false }
                    }

                    override fun drop(dtde: DropTargetDropEvent) {
                        SwingUtilities.invokeLater { isDraggingFiles = false }
                        if (!supportsDroppedFiles(dtde.transferable)) {
                            dtde.rejectDrop()
                            return
                        }
                        dtde.acceptDrop(DnDConstants.ACTION_COPY)
                        val dropped = extractDroppedFiles(dtde.transferable)
                        if (dropped.isNotEmpty() && repository.state.value.openChat != null) {
                            repository.sendFiles(dropped)
                        }
                        dtde.dropComplete(dropped.isNotEmpty())
                    }
                }

                lateinit var attachRecursively: (Component) -> Unit
                val containerListener = object : ContainerListener {
                    override fun componentAdded(e: ContainerEvent) {
                        attachRecursively(e.child)
                    }

                    override fun componentRemoved(e: ContainerEvent) {
                        attached.remove(e.child)
                    }
                }

                attachRecursively = { comp ->
                    if (attached.add(comp)) {
                        runCatching {
                            comp.dropTarget = DropTarget(comp, DnDConstants.ACTION_COPY_OR_MOVE, listener, true)
                        }
                        if (comp is Container) {
                            comp.addContainerListener(containerListener)
                            comp.components.forEach { child -> attachRecursively(child) }
                        }
                    }
                }

                attachRecursively(window)
                SwingUtilities.invokeLater { attachRecursively(window) }

                onDispose {
                    attached.toList().forEach { comp ->
                        runCatching { comp.dropTarget = null }
                        if (comp is Container) {
                            comp.removeContainerListener(containerListener)
                        }
                    }
                    attached.clear()
                }
            }

            DisposableEffect(window, windowVisible) {
                val syncWindowState: (Boolean) -> Unit = { focused ->
                    val minimized = (window.extendedState and Frame.ICONIFIED) != 0
                    repository.setWindowState(
                        focused = windowVisible && !minimized && focused,
                        hidden = !windowVisible,
                    )
                }
                val focusListener = object : WindowFocusListener {
                    override fun windowGainedFocus(e: WindowEvent?) = syncWindowState(true)
                    override fun windowLostFocus(e: WindowEvent?) = syncWindowState(false)
                }
                val stateListener = WindowStateListener { e ->
                    val minimized = (e.newState and Frame.ICONIFIED) != 0
                    repository.setWindowState(
                        focused = windowVisible && !minimized && window.isFocused,
                        hidden = !windowVisible,
                    )
                }
                window.addWindowFocusListener(focusListener)
                window.addWindowStateListener(stateListener)
                syncWindowState(window.isFocused)
                onDispose {
                    window.removeWindowFocusListener(focusListener)
                    window.removeWindowStateListener(stateListener)
                }
            }
            ZapDesktopApp(
                repository = repository,
                isMaximized = windowState.placement == WindowPlacement.Maximized,
                isDraggingFiles = isDraggingFiles,
                onMinimize = { windowState.isMinimized = true },
                onToggleMaximize = {
                    windowState.placement = if (windowState.placement == WindowPlacement.Maximized) {
                        WindowPlacement.Floating
                    } else {
                        WindowPlacement.Maximized
                    }
                },
                onCloseRequest = handleClose,
                onWantsShow = showAndFocus,
                onWantsQuit = exitCleanly,
            )
        }
    }
}
