package org.diiage.evald3avril

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.diiage.evald3avril.audio.AudioManager
import org.koin.dsl.module

fun main() {
    initKoin {
        modules(module { single { AudioManager() } })
    }

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Rick and Morty — Locations",
        ) {
            App()
        }
    }
}
