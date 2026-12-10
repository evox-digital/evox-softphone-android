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

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.UiThread
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import org.linphone.LinphoneApplication.Companion.coreContext
import org.linphone.R
import org.linphone.core.Account
import org.linphone.core.Factory
import org.linphone.databinding.DialogEvoxDialerBinding
import org.linphone.databinding.EvoxDialerKeyBinding

@UiThread
class EvoxDialerFragment : BottomSheetDialogFragment() {
    companion object {
        const val TAG = "EvoxDialerFragment"
        private const val ARG_NUMBER = "number"
        private const val ARG_ACCOUNT = "account"

        fun newInstance(number: String? = null, accountIdentity: String? = null): EvoxDialerFragment {
            val fragment = EvoxDialerFragment()
            fragment.arguments = Bundle().apply {
                putString(ARG_NUMBER, number)
                putString(ARG_ACCOUNT, accountIdentity)
            }
            return fragment
        }

        private val KEYS = listOf(
            "1" to "",
            "2" to "ABC",
            "3" to "DEF",
            "4" to "GHI",
            "5" to "JKL",
            "6" to "MNO",
            "7" to "PQRS",
            "8" to "TUV",
            "9" to "WXYZ",
            "*" to "",
            "0" to "+",
            "#" to ""
        )
    }

    private lateinit var binding: DialogEvoxDialerBinding
    private var accounts: List<Account> = emptyList()
    private var selectedAccount: Account? = null
    private val number = StringBuilder()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.setOnShowListener {
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                ?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogEvoxDialerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.getString(ARG_NUMBER)?.let { number.append(it) }
        binding.number.text = number

        binding.close.setOnClickListener { dismiss() }
        binding.delete.setOnClickListener {
            if (number.isNotEmpty()) {
                number.deleteCharAt(number.length - 1)
                updateNumber()
            }
        }
        binding.call.setOnClickListener { call() }

        buildKeypad()
        loadAccounts()
        updateNumber()
    }

    private fun buildKeypad() {
        val margin = (5 * resources.displayMetrics.density).toInt()
        binding.keypad.removeAllViews()
        for ((digit, letters) in KEYS) {
            val key = EvoxDialerKeyBinding.inflate(layoutInflater, binding.keypad, false)
            key.digit.text = digit
            key.letters.text = letters
            key.root.contentDescription = digit
            key.root.setOnClickListener { appendDigit(digit) }
            key.root.setOnLongClickListener {
                if (digit == "0") {
                    appendDigit("+")
                    true
                } else {
                    false
                }
            }
            val params = GridLayout.LayoutParams()
            params.width = 0
            params.height = (64 * resources.displayMetrics.density).toInt()
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            params.setMargins(margin, margin, margin, margin)
            binding.keypad.addView(key.root, params)
        }
    }

    private fun loadAccounts() {
        coreContext.postOnCoreThread { core ->
            val list = core.accountList.toList()
            val preset = arguments?.getString(ARG_ACCOUNT)
            val selected = list.firstOrNull {
                it.params.identityAddress?.asStringUriOnly() == preset
            } ?: core.defaultAccount ?: list.firstOrNull()
            coreContext.postOnMainThread {
                if (!isAdded) return@postOnMainThread
                accounts = list
                selectedAccount = selected
                renderAccounts()
            }
        }
    }

    private fun renderAccounts() {
        binding.accountsContainer.removeAllViews()
        if (accounts.isEmpty()) {
            binding.accountsContainer.visibility = View.GONE
            return
        }
        binding.accountsContainer.visibility = View.VISIBLE
        for (account in accounts) {
            val pill = TextView(requireContext())
            pill.setTextAppearance(R.style.EvoxBody)
            pill.setTextColor(
                ContextCompat.getColorStateList(requireContext(), R.color.evox_pill_text_color)
            )
            pill.text = serviceLabel(account)
            pill.gravity = android.view.Gravity.CENTER
            pill.isSelected = account == selectedAccount
            pill.isClickable = true
            pill.isFocusable = true
            pill.background = ContextCompat.getDrawable(requireContext(), R.drawable.evox_pill_bg)
            pill.contentDescription = serviceLabel(account)
            pill.setOnClickListener {
                selectedAccount = account
                for (i in 0 until binding.accountsContainer.childCount) {
                    val child = binding.accountsContainer.getChildAt(i)
                    child.isSelected = accounts[i] == account
                }
            }
            val params = LinearLayout.LayoutParams(0, dp(44), 1f)
            params.marginStart = dp(2)
            params.marginEnd = dp(2)
            binding.accountsContainer.addView(pill, params)
        }
    }

    private fun serviceLabel(account: Account): String {
        val identity = account.params.identityAddress
        val displayName = identity?.displayName.orEmpty()
        val service = displayName.substringBefore(" - ", "")
        if (service.isNotEmpty()) return service
        return when (identity?.domain) {
            "sip.evox.net.br" -> getString(R.string.evox_home_service_line)
            "suite.evox.net.br" -> getString(R.string.evox_home_service_pabx)
            else -> identity?.domain ?: getString(R.string.evox_home_service_unknown)
        }
    }

    private fun appendDigit(digit: String) {
        number.append(digit)
        updateNumber()
    }

    private fun updateNumber() {
        binding.number.text = number
        binding.number.post {
            val parent = binding.number.parent as? android.widget.HorizontalScrollView
            parent?.fullScroll(View.FOCUS_RIGHT)
        }
        binding.call.isEnabled = number.isNotEmpty()
    }

    private fun call() {
        val address = number.toString().trim()
        if (address.isEmpty()) return
        val addressObject = Factory.instance().createAddress(address) ?: return
        val account = selectedAccount
        coreContext.postOnCoreThread {
            coreContext.startAudioCall(
                addressObject,
                localAddress = account?.params?.identityAddress
            )
        }
        dismiss()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
