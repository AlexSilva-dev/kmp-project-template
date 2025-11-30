package com.example.template.network.di

import com.example.template.network.utils.urlLauncherAdapted

import io.github.jan.supabase.auth.Auth as supabaseAuth
import com.example.template.network.domain.entities.SupabaseAuthConfigPlatform
import com.example.template.settings.domain.entities.AppConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.compose.auth.ComposeAuth
import io.github.jan.supabase.compose.auth.appleNativeLogin
import io.github.jan.supabase.compose.auth.googleNativeLogin
import io.github.jan.supabase.createSupabaseClient
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

object HttpClients {
    val Authenticated = named("AuthenticatedHttpClient")
    val Public = named("RefreshTokenHttpClient")
}

@OptIn(SupabaseExperimental::class)
val networkModule: Module = module {

    // Http Clients
    factory<HttpClient>(HttpClients.Authenticated) {
        HttpClient {
            install(ContentNegotiation) {
                json(
                    Json {
                        prettyPrint = true // Formata o JSON para ser mais legível no log
                        ignoreUnknownKeys = true // Ignora campos JSON que não estão nas suas data classes
                    })
            }
            install(Auth) {
                bearer {
                    val supabaseClient: SupabaseClient by inject<SupabaseClient>()
                    loadTokens {

                        val accessToken: String = supabaseClient.auth.currentSessionOrNull()?.accessToken ?: ""
                        val refreshToken: String = supabaseClient.auth.currentSessionOrNull()?.refreshToken ?: ""
                        BearerTokens(
                            accessToken = accessToken,
                            refreshToken = refreshToken
                        )
                    }

                    refreshTokens {
                        val currentRefreshToken: String? = oldTokens?.refreshToken
                        if (currentRefreshToken.isNullOrEmpty()) {
                            return@refreshTokens null
                        }
                        supabaseClient.auth.refreshSession(
                            refreshToken = currentRefreshToken
                        )
                        return@refreshTokens BearerTokens(
                            accessToken = supabaseClient.auth.currentSessionOrNull()?.accessToken ?: "",
                            refreshToken = supabaseClient.auth.currentSessionOrNull()?.refreshToken ?: "",
                        )
                    }
                }
            }
        }
    }

    factory<HttpClient>(HttpClients.Public) {
        HttpClient {
            install(ContentNegotiation) {
                json(
                    Json {
                        prettyPrint = true // Formata o JSON para ser mais legível no log
                        ignoreUnknownKeys = true // Ignora campos JSON que não estão nas suas data classes
                    }
                )
            }
        }
    }

    single<SupabaseClient> {
        /*

         */
        val configPlatform by inject<SupabaseAuthConfigPlatform>()

        val appConfig by inject<AppConfig>()

        println("\n\nappConfig: $appConfig \n\n\n\n")
        createSupabaseClient(
            supabaseUrl = appConfig.supabaseUrl,
            supabaseKey = appConfig.supabaseKey
        ) {
            //...
            install(supabaseAuth) {
                configPlatform()
                urlLauncher = urlLauncherAdapted
            }

            install(ComposeAuth) {
                googleNativeLogin(
                    serverClientId = appConfig.googleAuthClientId
                )
                appleNativeLogin(

                )

            }
        }
    }
}
