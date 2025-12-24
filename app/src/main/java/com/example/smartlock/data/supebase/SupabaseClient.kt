package com.example.smartlock.data.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {

    val client = createSupabaseClient(
        supabaseUrl = "https://dyqjdmjpvwclvilfmabl.supabase.co",
        supabaseKey = "sb_publishable_9OcP5Vt5-KAZzUET1kGV9Q_e8j1DAsV"
    ) {
        install(Postgrest)
        install(Realtime)
    }
}
