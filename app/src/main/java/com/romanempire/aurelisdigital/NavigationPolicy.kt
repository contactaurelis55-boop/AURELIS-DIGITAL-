package com.romanempire.aurelisdigital

import java.net.URI

internal object NavigationPolicy {
    private const val TRUSTED_HOST = "aurelis-digital.romanempire4777.workers.dev"

    fun isTrustedWebsiteUrl(url: String): Boolean {
        val uri = parseUrl(url) ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals(TRUSTED_HOST, ignoreCase = true)
    }

    fun isWebUrl(url: String): Boolean {
        val uri = parseUrl(url) ?: return false
        return uri.scheme.equals("https", ignoreCase = true) ||
            uri.scheme.equals("http", ignoreCase = true)
    }

    private fun parseUrl(url: String): URI? = runCatching { URI(url) }.getOrNull()
}
