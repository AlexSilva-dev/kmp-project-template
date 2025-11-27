package com.example.template.authentication.domain.entities

import com.example.template.features.authentication.authentication.generated.resources.Res
import io.github.jan.supabase.auth.AuthConfig
import kotlinx.coroutines.runBlocking

actual fun AuthConfig.configurePlatform() {
    httpCallbackConfig {
        httpPort = 3000 // Optional: Fix the port so it's not random (easier for Supabase config)
        htmlTitle = "Login Successful"
        redirectHtml = """
            
<html lang="">
<head>
    <style>
        body { font-family: 'Segoe UI', sans-serif; display: flex; justify-content: center; align-items: center; height: 100vh; background-color: #f0f2f5; }
        .card { background: white; padding: 40px; border-radius: 8px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); text-align: center; }
        h1 { color: #3ECF8E; margin-bottom: 10px; }
        p { color: #666; }
    </style>
</head>
<body>
<div class="card">
    <h1>Authentication Complete</h1>
    <p>You have successfully logged in.</p>
    <p>You can close this tab and return to the app.</p>
</div>
<script>
    // Optional: Try to close the window automatically
    setTimeout(function() { window.close(); }, 2000);
</script>
</body>
</html>
        """.trimIndent()
    }
}
