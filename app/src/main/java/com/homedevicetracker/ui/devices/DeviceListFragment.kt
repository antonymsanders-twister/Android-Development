package com.homedevicetracker.ui.devices

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.homedevicetracker.R
import com.homedevicetracker.data.model.Device
import com.homedevicetracker.data.model.DeviceType
import com.homedevicetracker.databinding.FragmentDeviceListBinding

class DeviceListFragment : Fragment() {
    private var _binding: FragmentDeviceListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DeviceViewModel by viewModels()
    private lateinit var adapter: DeviceAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDeviceListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = DeviceAdapter(
            onEdit = { showDeviceDialog(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.recyclerDevices.adapter = adapter

        viewModel.allDevices.observe(viewLifecycleOwner) { devices ->
            adapter.submitList(devices)
            binding.tvEmpty.visibility = if (devices.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddDevice.setOnClickListener { showDeviceDialog(null) }
    }

    private fun showDeviceDialog(existing: Device?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_device, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.et_device_name)
        val etMac = dialogView.findViewById<TextInputEditText>(R.id.et_mac_address)
        val etDesc = dialogView.findViewById<TextInputEditText>(R.id.et_description)
        val etOwner = dialogView.findViewById<TextInputEditText>(R.id.et_owner_name)

        existing?.let {
            etName.setText(it.name)
            etMac.setText(it.macAddress)
            etDesc.setText(it.description)
            etOwner.setText(it.ownerName)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (existing == null) "Add Device" else "Edit Device")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString().trim()
                val mac = etMac.text.toString().trim().uppercase()
                val desc = etDesc.text.toString().trim()
                val owner = etOwner.text.toString().trim()
                if (name.isBlank() || mac.isBlank()) return@setPositiveButton
                val device = existing?.copy(name = name, macAddress = mac, description = desc, ownerName = owner)
                    ?: Device(name = name, macAddress = mac, description = desc, ownerName = owner, deviceType = DeviceType.BLUETOOTH)
                if (existing == null) viewModel.addDevice(device) else viewModel.updateDevice(device)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDelete(device: Device) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Device")
            .setMessage("Remove '${device.name}' from tracking?")
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteDevice(device) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
