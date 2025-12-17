package com.example.securepassgen

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.securepassgen.databinding.ItemPasswordBinding

class PasswordAdapter(
    private val onDeleteClick: (PasswordEntity) -> Unit
) : RecyclerView.Adapter<PasswordAdapter.PasswordViewHolder>() {

    private var passwords = emptyList<PasswordEntity>()

    fun updateList(newList: List<PasswordEntity>) {
        passwords = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PasswordViewHolder {
        val binding = ItemPasswordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PasswordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PasswordViewHolder, position: Int) {
        val currentItem = passwords[position]

        holder.binding.tvItemService.text = currentItem.serviceName
        holder.binding.tvItemUsername.text = currentItem.username

        try {
            val realPassword = SecurityUtils.decrypt(currentItem.password)
            holder.binding.tvItemPassword.text = realPassword
        } catch (e: Exception) {
            holder.binding.tvItemPassword.text = "Error"
        }

        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(currentItem)
        }
    }

    override fun getItemCount(): Int = passwords.size

    class PasswordViewHolder(val binding: ItemPasswordBinding) : RecyclerView.ViewHolder(binding.root)
}