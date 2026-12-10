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
package org.linphone.ui.assistant.model

import android.content.Context
import org.linphone.R

/**
 * FORK: EVOX services. All values live in res/values/evox_config.xml.
 */
data class EvoxService(
    val id: String,
    val name: String,
    val description: String,
    val domain: String,
    val port: String,
    val transport: String
) {
    val server: String
        get() = if (port.isEmpty()) domain else "$domain:$port"
}

object EvoxConfig {
    fun services(context: Context): List<EvoxService> = listOf(
        EvoxService(
            context.getString(R.string.evox_service_line_id),
            context.getString(R.string.evox_service_line_name),
            context.getString(R.string.evox_service_line_description),
            context.getString(R.string.evox_service_line_domain),
            context.getString(R.string.evox_service_line_port),
            context.getString(R.string.evox_service_line_transport)
        ),
        EvoxService(
            context.getString(R.string.evox_service_pabx_id),
            context.getString(R.string.evox_service_pabx_name),
            context.getString(R.string.evox_service_pabx_description),
            context.getString(R.string.evox_service_pabx_domain),
            context.getString(R.string.evox_service_pabx_port),
            context.getString(R.string.evox_service_pabx_transport)
        )
    )

    fun service(context: Context, id: String?): EvoxService {
        val services = services(context)
        return services.firstOrNull { it.id == id } ?: services.first()
    }

    // FORK: hide Help/About while the EVOX URLs are pending.
    fun hasHelp(context: Context): Boolean = listOf(
        R.string.evox_help_url,
        R.string.evox_terms_url,
        R.string.evox_privacy_url,
        R.string.evox_contact_url
    ).any { context.getString(it).isNotEmpty() }
}
