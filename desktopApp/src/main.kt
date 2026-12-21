package id.andreasmlbngaol.zap_a

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "ZapA") {
        App()
    }
}
