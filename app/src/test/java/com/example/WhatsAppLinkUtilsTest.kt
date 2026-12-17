package com.example

import com.example.data.ChannelConfig
import com.example.data.WhatsAppLinkType
import com.example.data.WhatsAppLinkUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsAppLinkUtilsTest {

    @Test
    fun `default channel link normalizes and detects as channel`() {
        val result = WhatsAppLinkUtils.normalizeWhatsAppInput(ChannelConfig.DEFAULT_WHATSAPP_LINK)
        assertTrue(result.isSuccess)
        assertEquals(ChannelConfig.DEFAULT_WHATSAPP_LINK, result.getOrThrow())
        assertEquals(
            WhatsAppLinkType.CHANNEL,
            WhatsAppLinkUtils.detectLinkType(result.getOrThrow()),
        )
    }

    @Test
    fun `link without https scheme gets normalized`() {
        val result = WhatsAppLinkUtils.normalizeWhatsAppInput("whatsapp.com/channel/0029VbDuegC2Jl8ENNafqq03")
        assertTrue(result.isSuccess)
        assertEquals("https://whatsapp.com/channel/0029VbDuegC2Jl8ENNafqq03", result.getOrThrow())
    }

    @Test
    fun `tanzanian phone number formats to wa me link with greeting`() {
        val result = WhatsAppLinkUtils.normalizeWhatsAppInput(
            rawInput = "0712345678",
            prefilledMessage = "Habari Taivina",
        )
        assertTrue(result.isSuccess)
        assertEquals("https://wa.me/255712345678?text=Habari%20Taivina", result.getOrThrow())
        assertEquals(WhatsAppLinkType.DIRECT_CHAT, WhatsAppLinkUtils.detectLinkType(result.getOrThrow()))
    }

    @Test
    fun `group invite link detects as group`() {
        val result = WhatsAppLinkUtils.normalizeWhatsAppInput("https://chat.whatsapp.com/AbCdEf123")
        assertTrue(result.isSuccess)
        assertEquals(WhatsAppLinkType.GROUP, WhatsAppLinkUtils.detectLinkType(result.getOrThrow()))
    }

    @Test
    fun `non whatsapp domain is rejected`() {
        val result = WhatsAppLinkUtils.normalizeWhatsAppInput("https://tiktok.com/@user")
        assertTrue(result.isFailure)
    }

    @Test
    fun `standalone landing html contains channel title and whatsapp link`() {
        val html = WhatsAppLinkUtils.buildStandaloneLandingHtml(ChannelConfig())
        assertTrue(html.contains(ChannelConfig.DEFAULT_CHANNEL_NAME))
        assertTrue(html.contains(ChannelConfig.DEFAULT_WHATSAPP_LINK))
        assertTrue(html.contains(ChannelConfig.DEFAULT_BUTTON_LABEL))
    }

    @Test
    fun `tiktok bio text includes channel name and url`() {
        val bio = WhatsAppLinkUtils.buildTikTokBioText(ChannelConfig())
        assertTrue(bio.contains(ChannelConfig.DEFAULT_CHANNEL_NAME))
        assertTrue(bio.contains(ChannelConfig.DEFAULT_WHATSAPP_LINK))
    }
}
