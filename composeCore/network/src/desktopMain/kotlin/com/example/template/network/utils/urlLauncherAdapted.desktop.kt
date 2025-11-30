package com.example.template.network.utils

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.auth.UrlLauncher
import java.awt.Desktop
import java.net.URI
import java.util.Locale

@OptIn(SupabaseExperimental::class)
actual val urlLauncherAdapted = object : UrlLauncher {

    // Assinatura corrigida para incluir 'supabase: SupabaseClient'
    override suspend fun openUrl(supabase: SupabaseClient, url: String) {
        val uri = URI(url)
        try {
            // 1. Tenta usar a API nativa do Java Desktop (AWT)
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri)
            } else {
                // 2. Se falhar ou não for suportado, usa o fallback manual
                openSystemSpecific(url)
            }
        } catch (e: UnsupportedOperationException) {
            // Captura o erro específico que você teve e força o fallback
            openSystemSpecific(url)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun openSystemSpecific(url: String) {
        val os = System.getProperty("os.name", "generic").lowercase(Locale.ENGLISH)
        val runtime = Runtime.getRuntime()

        when {
            "mac" in os || "darwin" in os -> runtime.exec(arrayOf("open", url))
            "win" in os -> runtime.exec(arrayOf("rundll32", "url.dll,FileProtocolHandler", url))
            "nux" in os || "nix" in os -> {
                // Solução específica para seu Linux/Arch
                runtime.exec(arrayOf("xdg-open", url))
            }
            else -> println("Sistema não suportado para abrir URL automaticamente: $url")
        }
    }
}