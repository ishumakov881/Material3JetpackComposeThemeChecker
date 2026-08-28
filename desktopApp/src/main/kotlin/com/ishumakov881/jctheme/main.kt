package com.ishumakov881.jctheme

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "JC Theme",
    ) {
        App()
    }
}