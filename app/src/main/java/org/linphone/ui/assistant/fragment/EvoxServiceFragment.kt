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
import androidx.navigation.fragment.findNavController
import org.linphone.R
import org.linphone.databinding.AssistantEvoxServiceFragmentBinding
import org.linphone.ui.GenericFragment

@UiThread
class EvoxServiceFragment : GenericFragment() {
    private lateinit var binding: AssistantEvoxServiceFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = AssistantEvoxServiceFragmentBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backClickListener = View.OnClickListener {
            requireActivity().finish()
        }

        binding.lineService.setOnClickListener {
            navigateToLogin(getString(R.string.evox_service_line_id))
        }
        binding.pabxService.setOnClickListener {
            navigateToLogin(getString(R.string.evox_service_pabx_id))
        }
    }

    private fun navigateToLogin(serviceId: String) {
        if (findNavController().currentDestination?.id == R.id.evoxServiceFragment) {
            val action =
                EvoxServiceFragmentDirections.actionEvoxServiceFragmentToEvoxLoginFragment(serviceId)
            findNavController().navigate(action)
        }
    }
}
