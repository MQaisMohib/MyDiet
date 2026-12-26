package com.example.mydiet.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson

object SupabaseConfig {
    // Replace these with your actual Supabase project URL and Anon API key
    const val SUPABASE_URL = "https://your-project-id.supabase.co"
    const val SUPABASE_ANON_KEY = "your-supabase-anon-key"
}

class SupabaseApiClient {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            gson()
        }
    }

    suspend fun getTable(tableName: String, accessToken: String? = null): String {
        val response = client.get("${SupabaseConfig.SUPABASE_URL}/rest/v1/$tableName") {
            header("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
            header("Authorization", "Bearer ${accessToken ?: SupabaseConfig.SUPABASE_ANON_KEY}")
            header("Prefer", "return=representation")
        }
        return response.bodyAsText()
    }

    suspend fun insertRow(tableName: String, jsonBody: Any, accessToken: String? = null): String {
        val response = client.post("${SupabaseConfig.SUPABASE_URL}/rest/v1/$tableName") {
            header("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
            header("Authorization", "Bearer ${accessToken ?: SupabaseConfig.SUPABASE_ANON_KEY}")
            header("Prefer", "return=representation")
            contentType(ContentType.Application.Json)
            setBody(jsonBody)
        }
        return response.bodyAsText()
    }
}
