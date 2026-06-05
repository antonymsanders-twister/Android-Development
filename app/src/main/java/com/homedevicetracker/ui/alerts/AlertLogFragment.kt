package com.homedevicetracker.ui.alerts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.homedevicetracker.databinding.FragmentAlertLogBinding

class AlertLogFragment : Fragment() {
    private var _binding: FragmentAlertLogBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AlertViewModel by viewModels()
    private lateinit var adapter: AlertAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAlertLogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AlertAdapter()
        binding.recyclerAlerts.adapter = adapter

        viewModel.allAlerts.observe(viewLifecycleOwner) { alerts ->
            adapter.submitList(alerts)
            binding.tvEmpty.visibility = if (alerts.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.btnClearOld.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Clear Old Alerts")
                .setMessage("Delete alerts older than 30 days?")
                .setPositiveButton("Clear") { _, _ -> viewModel.clearOldAlerts() }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
