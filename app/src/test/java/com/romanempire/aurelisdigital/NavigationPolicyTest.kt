package com.romanempire.aurelisdigital

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationPolicyTest {
    @Test
    fun onlyExactHttpsWebsiteHostIsTrusted() {
        assertTrue(
            NavigationPolicy.isTrustedWebsiteUrl(
                "https://aurelis-digital.romanempire4777.workers.dev/account"
            )
        )
        assertFalse(
            NavigationPolicy.isTrustedWebsiteUrl(
                "http://aurelis-digital.romanempire4777.workers.dev/"
            )
        )
        assertFalse(
            NavigationPolicy.isTrustedWebsiteUrl(
                "https://aurelis-digital.romanempire4777.workers.dev.attacker.example/"
            )
        )
        assertFalse(NavigationPolicy.isTrustedWebsiteUrl("javascript:alert(1)"))
    }
}
