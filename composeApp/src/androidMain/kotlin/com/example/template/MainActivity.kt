package com.example.template

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.template.app.App
import com.example.template.features.navigation.ExternalUriHandler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        handleIntent(intent)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Lida com o deep link se o app já estiver aberto em segundo plano
        handleIntent(intent)
    }

    /**
     * Função auxiliar para processar o Intent e enviar a URI para o código comum.
     */
    private fun handleIntent(intent: Intent?) {
        // A URL do deep link vem no campo 'data' do Intent
        intent?.data?.toString()?.let { uri ->
            ExternalUriHandler.onNewUri(uri)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}