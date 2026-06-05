package com.homedevicetracker.ui.devices

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.homedevicetracker.R
import com.homedevicetracker.data.model.Device
import com.homedevicetracker.data.model.DeviceStatus
import com.homedevicetracker.databinding.ItemDeviceBinding

class DeviceAdapter(
    private val onEdit: (Device) -> Unit,
    private val onDelete: (Device) -> Unit
) : ListAdapter<Device, DeviceAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(val binding: ItemDeviceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemDeviceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val device = getItem(position)
        with(holder.binding) {
            tvDeviceName.text = device.name
            tvDeviceMac.text = device.macAddress
            tvDeviceDescription.text = device.description.ifBlank { "No description" }
            tvOwnerName.text = if (device.ownerName.isNotBlank()) "Owner: ${device.ownerName}" else ""

            val (statusText, statusColor) = when (device.status) {
                DeviceStatus.HOME -> "HOME" to root.context.getColor(R.color.status_home)
                DeviceStatus.AWAY -> "AWAY" to root.context.getColor(R.color.status_away)
                DeviceStatus.UNKNOWN -> "UNKNOWN" to root.context.getColor(R.color.status_unknown)
            }
            tvStatus.text = statusText
            tvStatus.setTextColor(statusColor)
            statusIndicator.setColorFilter(statusColor)

            chipAlertEntry.isChecked = device.alertOnEntry
            chipAlertExit.isChecked = device.alertOnExit

            btnEdit.setOnClickListener { onEdit(device) }
            btnDelete.setOnClickListener { onDelete(device) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Device>() {
            override fun areItemsTheSame(a: Device, b: Device) = a.id == b.id
            override fun areContentsTheSame(a: Device, b: Device) = a == b
        }
    }
}
