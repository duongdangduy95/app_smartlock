package com.example.smartlock.ui.logs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartlock.data.model.DoorLog
import com.example.smartlock.databinding.ItemLogBinding

class LogAdapter(
    private val list: MutableList<DoorLog>
) : RecyclerView.Adapter<LogAdapter.VH>() {

    inner class VH(val binding: ItemLogBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val log = list[position]

        holder.binding.txtMethod.text = "Phương thức: ${log.method}"
        holder.binding.txtTime.text = log.created_at

        holder.binding.txtUser.text =
            log.rfid_uid?.let { "RFID UID: $it" }
                ?: "Mở bằng APP / Mật khẩu"
    }

    fun submit(newList: List<DoorLog>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}
