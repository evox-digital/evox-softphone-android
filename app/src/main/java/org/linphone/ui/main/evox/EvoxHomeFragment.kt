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
package org.linphone.ui.main.evox

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.format.DateFormat
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import androidx.annotation.UiThread
import androidx.annotation.WorkerThread
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import java.util.Date
import org.linphone.R
import org.linphone.core.Account
import org.linphone.core.Call
import org.linphone.core.CallLog
import org.linphone.core.Core
import org.linphone.core.CoreListenerStub
import org.linphone.core.RegistrationState
import org.linphone.databinding.EvoxLineCardBinding
import org.linphone.databinding.EvoxRecentCallRowBinding
import org.linphone.databinding.FragmentEvoxHomeBinding
import org.linphone.ui.GenericFragment
import org.linphone.ui.assistant.AssistantActivity
import org.linphone.utils.LinphoneUtils
import org.linphone.LinphoneApplication.Companion.coreContext

@UiThread
class EvoxHomeFragment : GenericFragment() {
    companion object {
        private const val TAG = "[EVOX Home]"
        private const val MAX_RECENTS = 4
        private const val GRID_MARGIN_DP = 6
    }

    private lateinit var binding: FragmentEvoxHomeBinding

    private val coreListener = object : CoreListenerStub() {
        @WorkerThread
        override fun onAccountRegistrationStateChanged(
            core: Core,
            account: Account,
            state: RegistrationState?,
            message: String
        ) {
            refresh()
        }

        @WorkerThread
        override fun onDefaultAccountChanged(core: Core, account: Account?) {
            refresh()
        }

        @WorkerThread
        override fun onAccountAdded(core: Core, account: Account) {
            refresh()
        }

        @WorkerThread
        override fun onAccountRemoved(core: Core, account: Account) {
            refresh()
        }

        @WorkerThread
        override fun onCallLogUpdated(core: Core, callLog: CallLog) {
            refresh()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEvoxHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        binding.rings.visibility = if (isNight) View.VISIBLE else View.GONE

        binding.menu.setOnClickListener {
            findNavController().navigate(R.id.evoxSettingsFragment)
        }

        binding.addLine.setOnClickListener {
            startActivity(Intent(requireContext(), AssistantActivity::class.java))
        }

        binding.seeAll.setOnClickListener {
            findNavController().navigate(R.id.historyListFragment)
        }

        binding.navContacts.setOnClickListener {
            findNavController().navigate(R.id.contactsListFragment)
        }

        binding.dial.setOnClickListener {
            EvoxDialerFragment.newInstance().show(parentFragmentManager, EvoxDialerFragment.TAG)
        }

        loadContent()
    }

    override fun onStart() {
        super.onStart()
        coreContext.postOnCoreThread { core -> core.addListener(coreListener) }
        // Refresh after returning from the assistant/settings (the listener may have missed events).
        loadContent()
    }

    override fun onStop() {
        coreContext.postOnCoreThread { core -> core.removeListener(coreListener) }
        super.onStop()
    }

    private fun refresh() {
        coreContext.postOnMainThread {
            if (isAdded && view != null) loadContent()
        }
    }

    private fun loadContent() {
        coreContext.postOnCoreThread { core ->
            val accounts = core.accountList.toList()
            val default = core.defaultAccount
            val logs = core.callLogs
                .sortedByDescending { it.startDate }
                .take(MAX_RECENTS)
            val rows = ArrayList<EvoxRecentRow>()
            for (log in logs) {
                val address = log.remoteAddress
                val name = LinphoneUtils.getDisplayName(address)
                val username = address.username.orEmpty()
                val displayName = name.ifBlank {
                    username.ifBlank { address.asStringUriOnly() }
                }
                val account = LinphoneUtils.getAccountForAddress(log.localAddress)
                rows.add(
                    EvoxRecentRow(
                        name = displayName,
                        address = username.ifBlank { address.asStringUriOnly() },
                        type = recentType(log),
                        service = serviceLabel(account),
                        startDate = log.startDate,
                        missed = LinphoneUtils.isCallLogMissed(log),
                        outgoing = log.dir == Call.Dir.Outgoing
                    )
                )
            }
            coreContext.postOnMainThread {
                if (!isAdded) return@postOnMainThread
                renderAccounts(accounts, default)
                renderRecents(rows)
            }
        }
    }

    private fun renderAccounts(accounts: List<Account>, default: Account?) {
        binding.linesContainer.removeAllViews()
        binding.emptyLines.visibility = if (accounts.isEmpty()) View.VISIBLE else View.GONE

        val margin = (GRID_MARGIN_DP * resources.displayMetrics.density).toInt()
        for (account in accounts) {
            val isDefault = account == default
            val card = EvoxLineCardBinding.inflate(layoutInflater, binding.linesContainer, false)
            card.serviceLabel.text = serviceLabel(account)
            card.accountUser.text = userLabel(account)
            card.defaultBadge.visibility = if (isDefault) View.VISIBLE else View.GONE

            if (isDefault) {
                card.root.setBackgroundResource(R.drawable.evox_line_card_default_bg)
                card.serviceLabel.setTextColor(color(R.color.evox_on_accent_secondary))
                card.accountUser.setTextColor(color(R.color.evox_on_accent))
                card.statusLabel.setTextColor(color(R.color.evox_on_accent_secondary))
                card.serviceIcon.imageTintList = ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.evox_on_accent
                )
            } else {
                card.root.setBackgroundResource(R.drawable.evox_line_card_bg)
                card.serviceLabel.setTextColor(color(R.color.evox_text_secondary))
                card.accountUser.setTextColor(color(R.color.evox_text))
                card.statusLabel.setTextColor(color(R.color.evox_text_tertiary))
            }

            val (statusText, statusColor) = status(account)
            card.statusLabel.text = statusText
            card.statusDot.backgroundTintList = ContextCompat.getColorStateList(
                requireContext(),
                statusColor
            )

            card.root.isClickable = true
            card.root.isFocusable = true
            card.root.setOnClickListener {
                EvoxDialerFragment.newInstance(
                    accountIdentity = account.params.identityAddress?.asStringUriOnly()
                ).show(parentFragmentManager, EvoxDialerFragment.TAG)
            }

            val params = GridLayout.LayoutParams()
            params.width = 0
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            params.setMargins(margin, margin, margin, margin)
            binding.linesContainer.addView(card.root, params)
        }
    }

    private fun renderRecents(rows: List<EvoxRecentRow>) {
        binding.recentsContainer.removeAllViews()
        binding.emptyRecents.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
        binding.recentsCard.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE

        for (row in rows) {
            val item = EvoxRecentCallRowBinding.inflate(
                layoutInflater,
                binding.recentsContainer,
                false
            )
            item.name.text = row.name.ifBlank { row.address }
            item.name.setTextColor(
                color(if (row.missed) R.color.evox_call_red_text else R.color.evox_text)
            )
            item.time.text = DateFormat.getTimeFormat(requireContext()).format(Date(row.startDate))
            item.avatar.text = initials(row.name.ifBlank { row.address })
            val avatarBg = when {
                row.missed -> R.color.evox_avatar_missed_bg
                row.outgoing -> R.color.evox_avatar_neutral_bg
                else -> R.color.evox_avatar_success_bg
            }
            val avatarText = when {
                row.missed -> R.color.evox_avatar_missed_text
                row.outgoing -> R.color.evox_avatar_neutral_text
                else -> R.color.evox_avatar_success_text
            }
            item.avatar.backgroundTintList = ContextCompat.getColorStateList(
                requireContext(),
                avatarBg
            )
            item.avatar.setTextColor(color(avatarText))

            val detail = SpannableStringBuilder()
            detail.append(getString(row.type))
            if (row.service.isNotEmpty()) {
                detail.append(" · ")
                val start = detail.length
                detail.append(row.service)
                detail.setSpan(
                    ForegroundColorSpan(
                        color(
                            if (row.service.startsWith(
                                    getString(R.string.evox_home_service_pabx)
                                )
                            ) {
                                R.color.evox_service_pabx_text
                            } else {
                                R.color.evox_accent_text
                            }
                        )
                    ),
                    start,
                    detail.length,
                    SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            item.detail.text = detail

            item.root.setOnClickListener {
                if (row.address.isNotBlank()) {
                    EvoxDialerFragment.newInstance(number = row.address)
                        .show(parentFragmentManager, EvoxDialerFragment.TAG)
                }
            }
            binding.recentsContainer.addView(item.root)
        }
    }

    private fun recentType(log: CallLog): Int {
        return when {
            LinphoneUtils.isCallLogMissed(log) -> R.string.evox_recent_missed
            log.dir == Call.Dir.Outgoing -> R.string.evox_recent_made
            else -> R.string.evox_recent_received
        }
    }

    private fun serviceLabel(account: Account?): String {
        if (account == null) return ""
        val domain = account.params.identityAddress?.domain.orEmpty()
        val displayName = account.params.identityAddress?.displayName.orEmpty()
        val service = displayName.substringBefore(" - ", "")
        if (service.isNotEmpty()) return service
        return when (domain) {
            "sip.evox.net.br" -> getString(R.string.evox_home_service_line)
            "suite.evox.net.br" -> getString(R.string.evox_home_service_pabx)
            else -> domain.ifEmpty { getString(R.string.evox_home_service_unknown) }
        }
    }

    private fun userLabel(account: Account): String {
        val address = account.params.identityAddress
        val displayName = address?.displayName.orEmpty()
        val user = displayName.substringAfter(" - ", "")
        if (user.isNotEmpty()) return user
        if (displayName.isNotEmpty()) return displayName
        return address?.username ?: address?.asStringUriOnly().orEmpty()
    }

    private fun status(account: Account): Pair<String, Int> {
        return when (account.state) {
            RegistrationState.Ok ->
                getString(R.string.evox_home_status_connected) to R.color.evox_call_green
            RegistrationState.Failed ->
                getString(R.string.evox_home_status_failed) to R.color.evox_call_red
            else ->
                getString(R.string.evox_home_status_connecting) to R.color.evox_text_tertiary
        }
    }

    private fun initials(value: String): String {
        val digits = value.filter { it.isDigit() }
        if (digits.isNotEmpty() && value.none { it.isLetter() }) {
            return digits.takeLast(2)
        }
        val words = value.trim().split(" ").filter { word -> word.any { it.isLetterOrDigit() } }
        return when {
            words.isEmpty() -> "?"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> (words[0].take(1) + words[1].take(1)).uppercase()
        }
    }

    private fun color(id: Int): Int = ContextCompat.getColor(requireContext(), id)

    private data class EvoxRecentRow(
        val name: String,
        val address: String,
        val type: Int,
        val service: String,
        val startDate: Long,
        val missed: Boolean,
        val outgoing: Boolean
    )
}
