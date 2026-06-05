package com.homedevicetracker.ui.subscribers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.homedevicetracker.R
import com.homedevicetracker.data.model.Subscriber
import com.homedevicetracker.databinding.FragmentSubscriberListBinding

class SubscriberListFragment : Fragment() {
    private var _binding: FragmentSubscriberListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SubscriberViewModel by viewModels()
    private lateinit var adapter: SubscriberAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSubscriberListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SubscriberAdapter(
            onEdit = { showSubscriberDialog(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.recyclerSubscribers.adapter = adapter

        viewModel.allSubscribers.observe(viewLifecycleOwner) { subscribers ->
            adapter.submitList(subscribers)
            binding.tvEmpty.visibility = if (subscribers.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddSubscriber.setOnClickListener { showSubscriberDialog(null) }
        binding.btnSmtpSettings.setOnClickListener {
            findNavController().navigate(R.id.navigation_settings)
        }
    }

    private fun showSubscriberDialog(existing: Subscriber?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_subscriber, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.et_subscriber_name)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.et_subscriber_email)
        val etPhone = dialogView.findViewById<TextInputEditText>(R.id.et_subscriber_phone)
        val cbEmail = dialogView.findViewById<CheckBox>(R.id.cb_receive_email)
        val cbSms = dialogView.findViewById<CheckBox>(R.id.cb_receive_sms)

        existing?.let {
            etName.setText(it.name)
            etEmail.setText(it.email)
            etPhone.setText(it.phone)
            cbEmail.isChecked = it.receiveEmailAlerts
            cbSms.isChecked = it.receiveSmsAlerts
        } ?: run {
            cbEmail.isChecked = true
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (existing == null) "Add Subscriber" else "Edit Subscriber")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                if (name.isBlank() || email.isBlank()) return@setPositiveButton
                val sub = existing?.copy(name = name, email = email, phone = phone,
                    receiveEmailAlerts = cbEmail.isChecked, receiveSmsAlerts = cbSms.isChecked)
                    ?: Subscriber(name = name, email = email, phone = phone,
                        receiveEmailAlerts = cbEmail.isChecked, receiveSmsAlerts = cbSms.isChecked)
                if (existing == null) viewModel.addSubscriber(sub) else viewModel.updateSubscriber(sub)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDelete(subscriber: Subscriber) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Remove Subscriber")
            .setMessage("Remove ${subscriber.name} from alerts?")
            .setPositiveButton("Remove") { _, _ -> viewModel.deleteSubscriber(subscriber) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
