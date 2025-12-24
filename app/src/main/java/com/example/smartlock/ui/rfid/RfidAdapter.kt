package com.example.smartlock.ui.rfid

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlock.data.model.RfidUser
import com.example.smartlock.data.repository.LockRepository
import com.example.smartlock.databinding.ItemRfidBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RfidAdapter(
    private val list: MutableList<RfidUser>,
    private val repo: LockRepository<Any?>,
    private val onEdit: (RfidUser) -> Unit
) : RecyclerView.Adapter<RfidAdapter.VH>() {

    inner class VH(val binding: ItemRfidBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRfidBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = list[position]

        holder.binding.txtName.text = user.name ?: "Chưa đặt tên"
        holder.binding.txtUid.text = user.uid

        holder.binding.btnDelete.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                repo.deleteUser(user.uid)
            }
        }

        holder.binding.btnEdit.setOnClickListener {
            onEdit(user)
        }
    }

    fun updateData(newList: Unit) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}

private fun <E> MutableList<E>.addAll(elements: Unit) {
    TODO("Not yet implemented")
}
