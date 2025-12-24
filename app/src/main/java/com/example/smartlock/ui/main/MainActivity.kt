package com.example.smartlock.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.smartlock.R
import com.example.smartlock.mqtt.MqttManager
import com.example.smartlock.ui.logs.UserLogFragment
import com.example.smartlock.ui.rfid.RfidFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // 👉 Trang mặc định khi mở app
        if (savedInstanceState == null) {
            replaceFragment(UserLogFragment())
            bottomNav.selectedItemId = R.id.nav_log
        }

        // 👉 Lắng nghe click menu
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_log -> {
                    replaceFragment(UserLogFragment())
                    true
                }
                R.id.nav_rfid -> {
                    replaceFragment(RfidFragment())
                    true
                }
                else -> false
            }
        }

        // 👉 Kết nối MQTT (1 lần)
        MqttManager.connect(this)
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }
}
