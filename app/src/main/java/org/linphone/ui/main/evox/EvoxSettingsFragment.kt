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

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.UiThread
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController
import org.linphone.LinphoneApplication.Companion.corePreferences
import org.linphone.R
import org.linphone.compatibility.Compatibility
import org.linphone.databinding.EvoxSettingsRowBinding
import org.linphone.databinding.FragmentEvoxSettingsBinding
import org.linphone.ui.GenericFragment
import org.linphone.ui.main.MainActivity

@UiThread
class EvoxSettingsFragment : GenericFragment() {
    private lateinit var binding: FragmentEvoxSettingsBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEvoxSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.back.setOnClickListener { findNavController().navigateUp() }
        binding.darkCard.setOnClickListener { applyAppearance(dark = true) }
        binding.lightCard.setOnClickListener { applyAppearance(dark = false) }
        updateSelection()

        addRow(
            R.drawable.phone_fill,
            R.string.evox_settings_lines,
            R.string.evox_settings_lines_summary
        ) {
            (requireActivity() as MainActivity).toggleDrawerMenu()
        }
        addRow(
            R.drawable.bell,
            R.string.evox_settings_notifications,
            R.string.evox_settings_notifications_summary
        ) {
            findNavController().navigate(R.id.action_global_settingsFragment)
        }
        addRow(
            R.drawable.speaker_high,
            R.string.evox_settings_audio,
            R.string.evox_settings_audio_summary
        ) {
            findNavController().navigate(R.id.action_global_settingsFragment)
        }
        addRow(
            R.drawable.gear,
            R.string.evox_settings_upstream,
            R.string.evox_settings_upstream_summary
        ) {
            findNavController().navigate(R.id.action_global_settingsFragment)
        }
        addRow(
            R.drawable.info,
            R.string.evox_settings_about,
            R.string.evox_settings_about_summary
        ) {
            showAbout()
        }
    }

    private fun applyAppearance(dark: Boolean) {
        corePreferences.darkMode = if (dark) 1 else 0
        if (dark) {
            Compatibility.forceDarkMode(requireContext())
        } else {
            Compatibility.forceLightMode(requireContext())
        }
        updateSelection()
    }

    private fun updateSelection() {
        val dark = corePreferences.darkMode != 0
        binding.darkCard.isSelected = dark
        binding.lightCard.isSelected = !dark
        binding.darkCheck.visibility = if (dark) View.VISIBLE else View.GONE
        binding.lightCheck.visibility = if (!dark) View.VISIBLE else View.GONE
        binding.lightCheckEmpty.visibility = if (dark) View.VISIBLE else View.GONE
    }

    private fun addRow(icon: Int, title: Int, summary: Int, onClick: () -> Unit) {
        val row = EvoxSettingsRowBinding.inflate(layoutInflater, binding.settingsRows, false)
        row.icon.setImageResource(icon)
        row.title.setText(title)
        if (summary == 0) {
            row.summary.visibility = View.GONE
        } else {
            row.summary.setText(summary)
        }
        if (title == R.string.evox_settings_about) {
            row.summary.text = getString(
                R.string.evox_settings_about_summary,
                appVersion()
            )
        }
        row.divider.visibility = if (binding.settingsRows.childCount == 0) {
            View.GONE
        } else {
            View.VISIBLE
        }
        row.root.setOnClickListener { onClick() }
        binding.settingsRows.addView(row.root)
    }

    private fun showAbout() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.evox_settings_about)
            .setMessage(
                getString(R.string.evox_about_version, appVersion()) + "\n" +
                    getString(R.string.evox_about_basis)
            )
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(R.string.evox_settings_licenses) { _, _ ->
                findNavController().navigate(R.id.helpFragment)
            }
            .show()
    }

    private fun appVersion(): String {
        return try {
            requireContext().packageManager
                .getPackageInfo(requireContext().packageName, 0).versionName.orEmpty()
        } catch (e: PackageManager.NameNotFoundException) {
            ""
        }
    }
}
