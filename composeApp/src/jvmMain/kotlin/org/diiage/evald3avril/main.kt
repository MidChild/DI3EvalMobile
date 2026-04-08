package org.diiage.evald3avril

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "EvalD3Avril",
    ) {
        App()
    }
}