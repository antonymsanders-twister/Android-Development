package com.homedevicetracker.ui.subscribers

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.homedevicetracker.data.model.Subscriber
import com.homedevicetracker.databinding.ItemSubscriberBinding

class SubscriberAdapter(
    private val onEdit: (Subscriber) -> Unit,
    private val onDelete: (Subscriber) -> Unit
) : ListAdapter<Subscriber, SubscriberAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemSubscriberBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemSubscriberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val sub = getItem(position)
        with(holder.binding) {
            tvSubscriberName.text = sub.name
            tvSubscriberEmail.text = sub.email
            tvSubscriberPhone.text = if (sub.phone.isNotBlank()) sub.phone else "No phone"
            chipEmail.isChecked = sub.receiveEmailAlerts
            chipSms.isChecked = sub.receiveSmsAlerts
            switchActive.isChecked = sub.isActive
            switchActive.setOnCheckedChangeListener { _, checked ->
                onEdit(sub.copy(isActive = checked))
            }
            btnEdit.setOnClickListener { onEdit(sub) }
            btnDelete.setOnClickListener { onDelete(sub) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Subscriber>() {
            override fun areItemsTheSame(a: Subscriber, b: Subscriber) = a.id == b.id
            override fun areContentsTheSame(a: Subscriber, b: Subscriber) = a == b
        }
    }
}
