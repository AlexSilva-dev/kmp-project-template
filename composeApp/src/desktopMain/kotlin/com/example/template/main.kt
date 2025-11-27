package com.example.template

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.template.app.App
import com.example.template.app.initializations.KoinInit
import com.example.template.features.navigation.ExternalUriHandler
import java.awt.Desktop

fun main(vararg args: String) {
    // Configura o listener para URIs no macOS
    if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.APP_OPEN_URI)) {
        Desktop.getDesktop().setOpenURIHandler { event ->
            ExternalUriHandler.onNewUri(event.uri.toString())
        }
    }

    // Lógica para outros sistemas (como Windows/Linux via argumentos de linha de comando)
    // Se o app for aberto com um argumento, consideramos que é o deep link.
    if (args.isNotEmpty()) {
        ExternalUriHandler.onNewUri(args[0])
    }
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "template",
        ) {
            KoinInit.execute()
            App()
        }
    }
}