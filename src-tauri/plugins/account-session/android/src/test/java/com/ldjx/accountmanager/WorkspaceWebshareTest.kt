// Copyright 2026 Alief Neutron. Apache-2.0.
package com.ldjx.accountmanager

import org.junit.Assert.*
import org.junit.Test

class WorkspaceWebshareTest {
    @Test fun requiresExactDashboardOrigin() {
        assertTrue(WorkspaceWebsharePolicy.isOrigin("https://dashboard.webshare.io"))
        assertTrue(WorkspaceWebsharePolicy.isPage("https://dashboard.webshare.io/proxy/list"))
        listOf("http://dashboard.webshare.io", "https://dashboard.webshare.io.evil.test", "https://user@dashboard.webshare.io", "https://dashboard.webshare.io:444").forEach {
            assertFalse(WorkspaceWebsharePolicy.isPage(it))
        }
    }
    @Test fun importsCommonProxyListCopyFormats() {
        assertEquals(listOf("http://test-user:test-only@203.0.113.10:8080"), WorkspaceWebsharePolicy.proxies("http://test-user:test-only@203.0.113.10:8080"))
        assertEquals(listOf("http://test-user:test-only@203.0.113.10:8080"), WorkspaceWebsharePolicy.proxies("203.0.113.10:8080:test-user:test-only"))
        assertEquals(listOf("http://203.0.113.10:8080", "socks5://203.0.113.11:1080"), WorkspaceWebsharePolicy.proxies("203.0.113.10:8080\nsocks5://203.0.113.11:1080"))
    }
    @Test fun rejectsNonProxyClipboardContentsAndOversizedLists() {
        listOf("just-a-password", "https://dashboard.webshare.io/proxy/list", "http://203.0.113.10:0", "file:///etc/passwd", "http://203.0.113.10:80/path", "x".repeat(8193), (1..21).joinToString("\n") { "203.0.113.10:8080" }).forEach {
            assertThrows(Exception::class.java) { WorkspaceWebsharePolicy.proxies(it) }
        }
    }
}
