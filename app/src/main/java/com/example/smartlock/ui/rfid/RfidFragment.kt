package com.example.smartlock.ui.rfid

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartlock.R
import com.example.smartlock.data.model.RfidUser
import com.example.smartlock.data.repository.LockRepository
import com.example.smartlock.databinding.FragmentRfidBinding
import kotlinx.coroutines.launch

class RfidFragment : Fragment(R.layout.fragment_rfid) {

    private val repo = LockRepository<Any?>()

    private var _binding: FragmentRfidBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RfidAdapter
    private val rfidList = mutableListOf<RfidUser>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentRfidBinding.bind(view)

        adapter = RfidAdapter(
            list = rfidList,
            repo = repo,
            onEdit = { user ->
                showEditNameDialog(user)
            }
        )

        binding.rfidRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.rfidRecycler.adapter = adapter

        lifecycleScope.launch {
            val users = repo.getUsers()
            adapter.updateData(users)
        }
    }

    private fun showEditNameDialog(user: RfidUser) {
        EditNameDialog(user.uid, repo)
            .show(parentFragmentManager, "edit_name")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
