package com.example.template

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.window.ComposeUIViewController
import com.example.template.app.App
import com.example.template.app.initializations.KoinInit
import platform.UIKit.UIViewController

fun MainViewController(uiViewController: UIViewController) = ComposeUIViewController(
    configure = { KoinInit.execute() }
) {
    CompositionLocalProvider(LocalUIViewController provides uiViewController) {

        App()
    }
}

/*
 * Cria um CompositionLocal que pode prover um UIViewController.
 * É o equivalente do 'LocalContext' para nossa necessidade no iOS.
 */
val LocalUIViewController = staticCompositionLocalOf<UIViewController?> {
    // Valor padrão é nulo, para garantir que sempre provemos um valor.
    null
}
