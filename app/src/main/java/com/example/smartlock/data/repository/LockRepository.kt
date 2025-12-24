package com.example.smartlock.data.repository

import com.example.smartlock.data.model.DoorLog
import com.example.smartlock.data.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class LockRepository<RfidUser> {

    private val client = SupabaseClient.client

    suspend fun getLogs(s: String): List<DoorLog> {
        return client
            .from("door_logs") // tên bảng trong Supabase
            .select() {
                order(column = "created_at", order = Order.DESCENDING)
            }
            .decodeList<DoorLog>()
    }

    fun updateName(uid: String, newName: String) {

    }

    fun deleteUser(uid: String) {

    }

    fun getUsers() {

    }
}
