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
package org.linphone.ui.call.evox

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.UiThread
import androidx.lifecycle.ViewModelProvider
import org.linphone.LinphoneApplication.Companion.coreContext
import org.linphone.R
import org.linphone.databinding.FragmentEvoxIncomingCallBinding
import org.linphone.ui.call.fragment.GenericCallFragment
import org.linphone.ui.call.viewmodel.CurrentCallViewModel
import org.linphone.utils.LinphoneUtils

@UiThread
class EvoxIncomingCallFragment : GenericCallFragment() {
    private lateinit var binding: FragmentEvoxIncomingCallBinding
    private lateinit var callViewModel: CurrentCallViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEvoxIncomingCallBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        callViewModel = requireActivity().run {
            ViewModelProvider(this)[CurrentCallViewModel::class.java]
        }
        observeToastEvents(callViewModel)

        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        binding.rings.visibility = if (isNight) View.VISIBLE else View.GONE

        binding.answer.setOnClickListener { callViewModel.answer() }
        binding.decline.setOnClickListener { callViewModel.hangUp() }

        callViewModel.displayedName.observe(viewLifecycleOwner) { name ->
            binding.name.text = name
            updateLine()
        }
        callViewModel.displayedAddress.observe(viewLifecycleOwner) { address ->
            binding.number.text = address
        }

        updateLine()
    }

    override fun onResume() {
        super.onResume()

        callViewModel.refreshKeyguardLockedStatus()
        coreContext.notificationsManager.setIncomingCallFragmentCurrentlyDisplayed(true)
    }

    override fun onPause() {
        coreContext.notificationsManager.setIncomingCallFragmentCurrentlyDisplayed(false)

        super.onPause()
    }

    private fun updateLine() {
        coreContext.postOnCoreThread { core ->
            val call = core.currentCall ?: core.calls.firstOrNull()
            val localAddress = call?.callLog?.localAddress
            val account = if (localAddress != null) {
                LinphoneUtils.getAccountForAddress(localAddress)
            } else {
                null
            }
            val identity = account?.params?.identityAddress ?: localAddress
            val displayName = identity?.displayName.orEmpty()
            val service = displayName.substringBefore(" - ", "")
            val user = displayName.substringAfter(" - ", "")
            val username = identity?.username.orEmpty()
            val domain = identity?.domain
            coreContext.postOnMainThread {
                if (!isAdded) return@postOnMainThread
                binding.lineLabel.text = getString(
                    R.string.evox_call_by,
                    service.ifBlank { serviceLabel(domain) },
                    user.ifBlank { username }
                )
            }
        }
    }

    private fun serviceLabel(domain: String?): String {
        return when (domain) {
            "sip.evox.net.br" -> getString(R.string.evox_home_service_line)
            "suite.evox.net.br" -> getString(R.string.evox_home_service_pabx)
            else -> domain ?: getString(R.string.evox_home_service_unknown)
        }
    }
}
