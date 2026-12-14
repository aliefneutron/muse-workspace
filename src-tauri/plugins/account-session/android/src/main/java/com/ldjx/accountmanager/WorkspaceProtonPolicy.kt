// Copyright 2026 Alief Neutron. Apache-2.0.
package com.ldjx.accountmanager

import java.net.URI

internal object WorkspaceProtonPolicy {
    const val ORIGIN = "https://account.protonvpn.com"
    const val DOWNLOADS = "$ORIGIN/downloads"
    const val SIGNUP = "$ORIGIN/signup?plan=free"
    private fun trusted(raw: String, hosts: Set<String>): Boolean = try {
        val uri = URI(raw)
        uri.scheme.equals("https", true) && uri.host?.lowercase() in hosts &&
            uri.userInfo == null && (uri.port == -1 || uri.port == 443)
    } catch (_: Exception) { false }

    fun isAccountPage(raw: String) = trusted(raw, setOf("account.protonvpn.com", "account.proton.me"))
    fun isCapturePage(raw: String) = trusted(raw, setOf("account.protonvpn.com"))
    fun isCaptureOrigin(raw: String): Boolean = try {
        val uri = URI(raw)
        isCapturePage(raw) && uri.rawQuery == null && uri.rawFragment == null &&
            (uri.path.isNullOrEmpty() || uri.path == "/")
    } catch (_: Exception) { false }
}
