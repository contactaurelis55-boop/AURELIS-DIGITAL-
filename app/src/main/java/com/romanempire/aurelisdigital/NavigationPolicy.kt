package com.romanempire.aurelisdigital

import android.net.Uri

internal object NavigationPolicy {
    private const val TRUSTED_HOST = "aurelis-digital.romanempire4777.workers.dev"

    fun isTrustedWebsiteUrl(url: String): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals(TRUSTED_HOST, ignoreCase = true)
    }

    fun isWebUrl(url: String): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) ||
            uri.scheme.equals("http", ignoreCase = true)
    }
}
