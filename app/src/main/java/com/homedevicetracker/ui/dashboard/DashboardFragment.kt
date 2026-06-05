package com.homedevicetracker.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.homedevicetracker.R
import com.homedevicetracker.databinding.FragmentDashboardBinding
import com.homedevicetracker.service.DeviceScanService
import com.homedevicetracker.ui.alerts.AlertAdapter

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var alertAdapter: AlertAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        alertAdapter = AlertAdapter()
        binding.recyclerRecentAlerts.adapter = alertAdapter

        viewModel.homeDeviceCount.observe(viewLifecycleOwner) { count ->
            binding.tvHomeCount.text = count.toString()
        }
        viewModel.trackedDeviceCount.observe(viewLifecycleOwner) { count ->
            binding.tvTrackedCount.text = "of $count tracked"
        }
        viewModel.activeSubscriberCount.observe(viewLifecycleOwner) { count ->
            binding.tvSubscriberCount.text = count.toString()
        }
        viewModel.totalAlertCount.observe(viewLifecycleOwner) { count ->
            binding.tvAlertCount.text = count.toString()
        }
        viewModel.recentAlerts.observe(viewLifecycleOwner) { alerts ->
            alertAdapter.submitList(alerts.take(5))
            binding.tvNoAlerts.visibility = if (alerts.isEmpty()) View.VISIBLE else View.GONE
        }

        updateScanStatus()

        binding.btnToggleScan.setOnClickListener {
            if (DeviceScanService.isRunning) {
                DeviceScanService.stop(requireContext())
            } else {
                DeviceScanService.start(requireContext())
            }
            view.postDelayed({ updateScanStatus() }, 500)
        }

        binding.cardDevices.setOnClickListener {
            findNavController().navigate(R.id.navigation_devices)
        }
        binding.cardSubscribers.setOnClickListener {
            findNavController().navigate(R.id.navigation_subscribers)
        }
        binding.cardAlerts.setOnClickListener {
            findNavController().navigate(R.id.navigation_alerts)
        }
    }

    override fun onResume() {
        super.onResume()
        updateScanStatus()
    }

    private fun updateScanStatus() {
        if (DeviceScanService.isRunning) {
            binding.tvScanStatus.text = "Scanning Active"
            binding.tvScanStatus.setTextColor(resources.getColor(R.color.status_home, null))
            binding.btnToggleScan.text = "Stop Scanning"
        } else {
            binding.tvScanStatus.text = "Scanning Stopped"
            binding.tvScanStatus.setTextColor(resources.getColor(R.color.status_away, null))
            binding.btnToggleScan.text = "Start Scanning"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
