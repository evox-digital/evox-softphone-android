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
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import androidx.activity.OnBackPressedCallback
import androidx.annotation.UiThread
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import org.linphone.LinphoneApplication.Companion.coreContext
import org.linphone.R
import org.linphone.core.tools.Log
import org.linphone.databinding.EvoxCallControlBinding
import org.linphone.databinding.FragmentEvoxActiveCallBinding
import org.linphone.ui.call.CallActivity
import org.linphone.ui.call.fragment.GenericCallFragment
import org.linphone.ui.call.viewmodel.CurrentCallViewModel
import org.linphone.utils.AudioUtils
import org.linphone.utils.LinphoneUtils
import org.linphone.utils.addCharacterAtPosition
import org.linphone.utils.removeCharacterAtPosition

@UiThread
class EvoxActiveCallFragment : GenericCallFragment() {
    companion object {
        private const val TAG = "[EVOX Active Call]"
        private const val CONTROL_MUTE = 0
        private const val CONTROL_SPEAKER = 2
        private const val CONTROL_HOLD = 3
    }

    private lateinit var binding: FragmentEvoxActiveCallBinding
    private lateinit var callViewModel: CurrentCallViewModel

    private val controls = ArrayList<EvoxCallControlBinding>()

    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            val numpadBehavior = BottomSheetBehavior.from(binding.callNumpad.root)
            if (numpadBehavior.state != BottomSheetBehavior.STATE_HIDDEN) {
                numpadBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                return
            }

            Log.i("$TAG Back gesture/click detected, going back to MainActivity")
            isEnabled = false
            try {
                (requireActivity() as CallActivity).goToMainActivity()
            } catch (ise: IllegalStateException) {
                Log.w("$TAG Can't go back: $ise")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEvoxActiveCallBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        callViewModel = requireActivity().run {
            ViewModelProvider(this)[CurrentCallViewModel::class.java]
        }
        observeToastEvents(callViewModel)
        binding.lifecycleOwner = viewLifecycleOwner

        binding.callNumpad.lifecycleOwner = viewLifecycleOwner
        binding.callNumpad.viewModel = callViewModel
        binding.callNumpad.model = callViewModel.numpadModel
        val numpadBehavior = BottomSheetBehavior.from(binding.callNumpad.root)
        numpadBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        numpadBehavior.skipCollapsed = true

        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        binding.rings.visibility = if (isNight) View.VISIBLE else View.GONE

        buildControls()
        binding.hangup.setOnClickListener { callViewModel.hangUp() }

        callViewModel.displayedName.observe(viewLifecycleOwner) { name ->
            binding.name.text = name
            updateLine()
        }
        callViewModel.displayedAddress.observe(viewLifecycleOwner) { address ->
            binding.number.text = address
        }
        callViewModel.callDuration.observe(viewLifecycleOwner) { duration ->
            binding.timer.base = SystemClock.elapsedRealtime() - (1000 * duration)
            updateHoldState()
        }
        callViewModel.isMicrophoneMuted.observe(viewLifecycleOwner) { muted ->
            val control = control(CONTROL_MUTE) ?: return@observe
            control.icon.setImageResource(
                if (muted) R.drawable.microphone_slash else R.drawable.microphone
            )
            setActive(CONTROL_MUTE, muted)
        }
        callViewModel.isSpeakerEnabled.observe(viewLifecycleOwner) { enabled ->
            val control = control(CONTROL_SPEAKER) ?: return@observe
            control.icon.setImageResource(
                if (enabled) R.drawable.speaker_high else R.drawable.speaker_slash
            )
            setActive(CONTROL_SPEAKER, enabled)
        }
        callViewModel.isPaused.observe(viewLifecycleOwner) { updateHoldState() }
        callViewModel.isPausedByRemote.observe(viewLifecycleOwner) { updateHoldState() }
        callViewModel.canBePaused.observe(viewLifecycleOwner) { canBePaused ->
            val control = control(CONTROL_HOLD) ?: return@observe
            control.root.isEnabled = canBePaused
            control.root.alpha = if (canBePaused) 1f else 0.5f
        }

        callViewModel.showNumpadBottomSheetEvent.observe(viewLifecycleOwner) {
            it.consume {
                numpadBehavior.state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        callViewModel.removedCharacterAtCurrentPositionEvent.observe(viewLifecycleOwner) {
            it.consume {
                binding.callNumpad.digitsHistory.removeCharacterAtPosition()
            }
        }
        callViewModel.clearPressedDtmfBarEvent.observe(viewLifecycleOwner) {
            it.consume {
                binding.callNumpad.digitsHistory.setText("")
            }
        }
        callViewModel.appendDigitToSearchBarEvent.observe(viewLifecycleOwner) {
            it.consume { digit ->
                binding.callNumpad.digitsHistory.addCharacterAtPosition(digit)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            backPressedCallback
        )
    }

    override fun onResume() {
        super.onResume()
        // Need to be done manually, as upstream does in ActiveCallFragment
        coreContext.postOnCoreThread { callViewModel.updateCallDuration() }
        updateLine()
    }

    private fun buildControls() {
        val margin = dp(4)
        binding.controls.removeAllViews()
        controls.clear()

        addControl(R.drawable.microphone, R.string.evox_call_mute) {
            callViewModel.toggleMuteMicrophone()
        }
        addControl(R.drawable.numpad, R.string.evox_call_keypad) {
            callViewModel.showNumpad()
        }
        addControl(R.drawable.speaker_high, R.string.evox_call_speaker) {
            toggleSpeaker()
        }
        addControl(R.drawable.pause, R.string.evox_call_hold) {
            callViewModel.togglePause()
        }
        addControl(R.drawable.phone_transfer, R.string.evox_call_transfer) {
            goToTransfer()
        }
        addControl(R.drawable.headset, R.string.evox_call_audio) {
            callViewModel.changeAudioOutputDevice()
        }

        for (item in controls) {
            val params = GridLayout.LayoutParams()
            params.width = 0
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            params.setMargins(margin, margin, margin, margin)
            binding.controls.addView(item.root, params)
        }
    }

    private fun addControl(icon: Int, label: Int, action: () -> Unit) {
        val control = EvoxCallControlBinding.inflate(layoutInflater, binding.controls, false)
        control.icon.setImageResource(icon)
        control.icon.setColorFilter(color(R.color.evox_call_control_icon))
        control.label.setText(label)
        control.root.contentDescription = getString(label)
        control.root.setOnClickListener { action() }
        controls.add(control)
    }

    private fun setActive(index: Int, active: Boolean) {
        val control = control(index) ?: return
        control.iconContainer.isSelected = active
        control.icon.setColorFilter(
            color(
                if (active) {
                    R.color.evox_call_control_active_icon
                } else {
                    R.color.evox_call_control_icon
                }
            )
        )
    }

    private fun updateHoldState() {
        val held = callViewModel.isPaused.value == true ||
            callViewModel.isPausedByRemote.value == true
        setActive(CONTROL_HOLD, held)
        if (held) {
            binding.timer.stop()
        } else if (binding.timer.base != 0L) {
            binding.timer.start()
        }
    }

    private fun control(index: Int): EvoxCallControlBinding? {
        return controls.getOrNull(index)
    }

    private fun toggleSpeaker() {
        coreContext.postOnCoreThread { core ->
            val call = core.currentCall ?: core.calls.firstOrNull()
            if (callViewModel.isSpeakerEnabled.value == true) {
                Log.i("$TAG Routing audio to earpiece")
                AudioUtils.routeAudioToEarpiece(call)
            } else {
                Log.i("$TAG Routing audio to speaker")
                AudioUtils.routeAudioToSpeaker(call)
            }
        }
    }

    private fun goToTransfer() {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.evoxActiveCallFragment) {
            navController.navigate(R.id.action_evoxActiveCallFragment_to_transferCallFragment)
        }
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

    private fun color(id: Int): Int = ContextCompat.getColor(requireContext(), id)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
