package com.example.template.user.infrastructure.dataSource.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class UserDataSource(
    private val supabaseClient: SupabaseClient
) {

    suspend fun updateBasicInfo() {
        // TODO:
        this.supabaseClient.auth.updateUser {
            data = buildJsonObject {
                put("full_name", "John Doe")
            }
        }
    }
}