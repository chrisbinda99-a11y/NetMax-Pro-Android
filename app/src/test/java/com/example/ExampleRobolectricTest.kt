// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.core.SecureProfileStorage
import com.example.core.WireGuardProfile
import com.example.core.ZeroPhoneHomeGuard
import com.example.ui.theme.NetMaxProTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name resource matches NetMax Pro branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("NetMax Pro", context.getString(R.string.app_name))
    }

    @Test
    fun `secure encrypted vault persists profiles and backups locally`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = SecureProfileStorage(context)
        val raw = """
            [Interface]
            PrivateKey = yAnz5TF+lXXJte14tji3zlMNq+hd2rYUIgJBgB3fBmk=
            Address = 10.66.66.2/32
            MTU = 1340
            [Peer]
            PublicKey = xTIBA5rboUvnH4htodjb6e697QjLERt1NAB4mZqp8Dg=
            AllowedIPs = 0.0.0.0/0
            Endpoint = vpn.example.org:51820
            PersistentKeepalive = 25
        """.trimIndent()

        val profile = WireGuardProfile(
            name = "FRITZBox-Test",
            rawConfig = raw,
            backupConfig = raw.replace("MTU = 1340", "MTU = 1420"),
            lastAuditScore = 92
        )
        storage.saveProfiles(listOf(profile))
        val loaded = storage.loadProfiles()

        assertEquals(1, loaded.size)
        assertEquals("FRITZBox-Test", loaded.first().name)
        assertEquals(raw, loaded.first().rawConfig)
        assertTrue(loaded.first().backupConfig?.contains("MTU = 1420") == true)
        assertEquals(92, loaded.first().lastAuditScore)
    }

    @Test
    fun `compose app renders dashboard navigates all 4 tabs and keeps zero phone home`() {
        ZeroPhoneHomeGuard.resetCountersForTest()

        composeTestRule.setContent {
            NetMaxProTheme {
                NetMaxProApp()
            }
        }
        composeTestRule.waitForIdle()

        // Top status card & Dashboard visible on boot with 0 outbound calls
        composeTestRule.onNodeWithTag("top_status_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
        assertEquals(0, ZeroPhoneHomeGuard.automaticCallsCount.value)

        // Switch to Optimizer tab
        composeTestRule.onNodeWithTag("nav_tab_optimizer").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("optimizer_screen").assertIsDisplayed()

        // Switch to Event Horizon Blackhole tab & verify interactive UI
        composeTestRule.onNodeWithTag("nav_tab_blackhole").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("event_horizon_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("event_horizon_screen")
            .performScrollToNode(hasTestTag("blackhole_preset_tracker"))
        composeTestRule.onNodeWithTag("blackhole_preset_tracker").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("event_horizon_screen")
            .performScrollToNode(hasTestTag("blackhole_clear_feed_button"))
        composeTestRule.onNodeWithTag("blackhole_clear_feed_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("blackhole_clear_feed_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, ZeroPhoneHomeGuard.automaticCallsCount.value)

        // Switch to System & Console tab
        composeTestRule.onNodeWithTag("nav_tab_system").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("system_console_screen").assertIsDisplayed()

        // Open Handshake FAQ help sheet
        composeTestRule.onNodeWithTag("help_faq_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("help_faq_sheet").assertIsDisplayed()
    }
}
