package com.example.smartlock.ui.logs

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartlock.R
import com.example.smartlock.data.model.DoorLog
import com.example.smartlock.data.repository.LockRepository
import com.example.smartlock.databinding.FragmentUserLogBinding
import com.example.smartlock.mqtt.MqttManager
import kotlinx.coroutines.launch

class UserLogFragment : Fragment(R.layout.fragment_user_log) {

    private var _binding: FragmentUserLogBinding? = null
    private val binding get() = _binding!!

    private val repo = LockRepository<DoorLog>() // Repository chuẩn, trả về List<DoorLog>
    private val adapter = LogAdapter(mutableListOf())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentUserLogBinding.bind(view)
        binding.btnUnlock.setOnClickListener {
            MqttManager.openDoor()
            Toast.makeText(requireContext(), "Đang gửi lệnh mở khoá...", Toast.LENGTH_SHORT).show()
        }

        // Setup RecyclerView
        binding.logRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.logRecycler.adapter = adapter

        // Load tất cả log từ database
        loadLogs()
    }

    private fun loadLogs() {
        lifecycleScope.launch {
            try {
                // "" để lấy tất cả log
                val logs: List<DoorLog> = repo.getLogs("")

                if (logs.isNotEmpty()) {
                    adapter.submit(logs)
                } else {
                    Log.d("UserLogFragment", "Dữ liệu log rỗng")
                }
            } catch (e: Exception) {
                Log.e("UserLogFragment", "Lỗi khi lấy log: ${e.message}", e)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
