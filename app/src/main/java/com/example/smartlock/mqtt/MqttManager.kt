package com.example.smartlock.mqtt

import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.example.smartlock.data.model.DoorLog
import com.example.smartlock.data.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.eclipse.paho.client.mqttv3.*
import java.time.Instant
import java.util.*

object MqttManager {

    private const val TAG = "MQTT"

    private const val SERVER_URI =
        "ssl://1c96de2709a740a68e5b6d81365811b2.s1.eu.hivemq.cloud:8883"
    private const val USER = "duyduong"
    private const val PASS = "Duy10012004/"

    private lateinit var client: MqttClient

    fun connect(context: Context) {
        try {
            client = MqttClient(
                SERVER_URI,
                MqttClient.generateClientId(),
                null
            )

            val options = MqttConnectOptions().apply {
                userName = USER
                password = PASS.toCharArray()
                isAutomaticReconnect = true
                isCleanSession = true
            }

            client.setCallback(object : MqttCallback {

                override fun connectionLost(cause: Throwable?) {
                    Log.e(TAG, "❌ MQTT mất kết nối", cause)
                }

                @RequiresApi(Build.VERSION_CODES.O)
                override fun messageArrived(topic: String?, message: MqttMessage?) {
                    val payload = message.toString()
                    Log.d(TAG, "📩 MQTT [$topic]: $payload")

                    CoroutineScope(Dispatchers.Main).launch {
                        Toast.makeText(
                            context,
                            "🔔 Có log mở cửa mới",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    handleMqttLog(payload)
                }

                override fun deliveryComplete(token: IMqttDeliveryToken?) {}
            })

            client.connect(options)
            client.subscribe("lock/log", 1)

            Toast.makeText(context, "✅ Đã kết nối HiveMQ", Toast.LENGTH_SHORT).show()
            Log.d(TAG, "✅ MQTT connected & subscribed lock/log")

        } catch (e: Exception) {
            Log.e(TAG, "❌ Lỗi kết nối MQTT", e)
            Toast.makeText(context, "❌ Không kết nối được HiveMQ", Toast.LENGTH_LONG).show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun handleMqttLog(json: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val obj = Json.parseToJsonElement(json).jsonObject

                val action = obj["event"]?.jsonPrimitive?.content ?: "UNKNOWN"
                val method = obj["method"]?.jsonPrimitive?.content ?: "UNKNOWN"
                val uid = obj["uid"]?.jsonPrimitive?.content

                val log = DoorLog(
                    id = UUID.randomUUID().toString(),
                    action = action,
                    method = method,
                    rfid_uid = uid,
                    created_at = Instant.now().toString()
                )

                SupabaseClient.client
                    .from("door_logs")
                    .insert(log)

                Log.d(TAG, "✅ Đã lưu log vào Supabase")

            } catch (e: Exception) {
                Log.e(TAG, "❌ Lỗi xử lý MQTT log", e)
            }
        }
    }

    /** Gửi lệnh mở cửa từ app */
    fun openDoor() {
        if (::client.isInitialized && client.isConnected) {
            val message = MqttMessage("""{"command":"UNLOCK","method":"APP"}""".toByteArray())
            client.publish("lock/cmd", message)
            Log.d(TAG, "🚪 Đã gửi lệnh mở khoá từ app")
        } else {
            Log.e(TAG, "❌ MQTT chưa kết nối")
        }
    }
}
