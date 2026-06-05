package com.homedevicetracker.ui.alerts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.homedevicetracker.R
import com.homedevicetracker.data.model.AlertEvent
import com.homedevicetracker.data.model.AlertType
import com.homedevicetracker.databinding.ItemAlertBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlertAdapter : ListAdapter<AlertEvent, AlertAdapter.ViewHolder>(DIFF) {
    private val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())

    inner class ViewHolder(val binding: ItemAlertBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemAlertBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val alert = getItem(position)
        with(holder.binding) {
            tvAlertDevice.text = alert.deviceName
            tvAlertMessage.text = alert.message
            tvAlertTime.text = dateFormat.format(Date(alert.timestamp))
            val (iconRes, colorRes) = when (alert.alertType) {
                AlertType.DEVICE_ENTERED -> R.drawable.ic_device_entered to R.color.status_home
                AlertType.DEVICE_LEFT -> R.drawable.ic_device_left to R.color.status_away
                else -> R.drawable.ic_home_tracker to R.color.status_unknown
            }
            ivAlertIcon.setImageResource(iconRes)
            ivAlertIcon.setColorFilter(root.context.getColor(colorRes))
            tvAlertType.text = when (alert.alertType) {
                AlertType.DEVICE_ENTERED -> "ARRIVED"
                AlertType.DEVICE_LEFT -> "LEFT"
                else -> alert.alertType.name
            }
            tvAlertType.setTextColor(root.context.getColor(colorRes))
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<AlertEvent>() {
            override fun areItemsTheSame(a: AlertEvent, b: AlertEvent) = a.id == b.id
            override fun areContentsTheSame(a: AlertEvent, b: AlertEvent) = a == b
        }
    }
}
