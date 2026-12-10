/*
 * Copyright (c) 2026 EVOX.
 *
 * This file is part of the EVOX Fone fork of linphone-android.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package org.linphone.ui.assistant.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.UiThread
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.linphone.R
import org.linphone.core.tools.Log
import org.linphone.databinding.AssistantEvoxLoginFragmentBinding
import org.linphone.ui.GenericActivity
import org.linphone.ui.GenericFragment
import org.linphone.ui.assistant.model.EvoxConfig
import org.linphone.ui.assistant.viewmodel.ThirdPartySipAccountLoginViewModel

@UiThread
class EvoxLoginFragment : GenericFragment() {
    companion object {
        private const val TAG = "[EVOX Login Fragment]"
    }

    private lateinit var binding: AssistantEvoxLoginFragmentBinding

    private val viewModel: ThirdPartySipAccountLoginViewModel by navGraphViewModels(
        R.id.assistant_nav_graph
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = AssistantEvoxLoginFragmentBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val serviceId = EvoxLoginFragmentArgs.fromBundle(requireArguments()).service
        val service = EvoxConfig.service(requireContext(), serviceId)

        // FORK: the EVOX flow only accepts username/password for a fixed service.
        viewModel.requirePassword = true
        viewModel.accountLabel.value = service.name
        viewModel.transport.value = service.transport.uppercase(Locale.getDefault())
        viewModel.domain.observe(viewLifecycleOwner) {
            if (it != service.server) {
                viewModel.domain.value = service.server
            }
        }
        viewModel.domain.value = service.server

        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel
        binding.backClickListener = View.OnClickListener {
            findNavController().popBackStack()
        }
        binding.serviceName.text = service.name
        binding.server.text = getString(R.string.evox_login_server_label) + ": " + service.server

        observeToastEvents(viewModel)

        viewModel.showPassword.observe(viewLifecycleOwner) {
            lifecycleScope.launch {
                delay(50)
                binding.password.setSelection(binding.password.text?.length ?: 0)
            }
        }

        viewModel.accountLoggedInEvent.observe(viewLifecycleOwner) {
            it.consume {
                Log.i("$TAG Account successfully logged-in, leaving assistant")
                requireActivity().finish()
            }
        }

        viewModel.accountLoginErrorEvent.observe(viewLifecycleOwner) {
            it.consume { message ->
                (requireActivity() as GenericActivity).showRedToast(
                    message,
                    R.drawable.warning_circle
                )
            }
        }
    }
}
