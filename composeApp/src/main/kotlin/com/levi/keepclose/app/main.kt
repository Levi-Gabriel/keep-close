package com.levi.keepclose

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.levi.keepclose.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Keep Close") {
        App()
    }
}