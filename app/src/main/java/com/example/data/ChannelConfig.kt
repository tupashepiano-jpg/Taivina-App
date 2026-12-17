package com.example.data

data class ChannelConfig(
    val whatsappLink: String = DEFAULT_WHATSAPP_LINK,
    val channelName: String = DEFAULT_CHANNEL_NAME,
    val ctaPrompt: String = DEFAULT_CTA_PROMPT,
    val buttonLabel: String = DEFAULT_BUTTON_LABEL,
    val welcomeNote: String = DEFAULT_WELCOME_NOTE,
    val tapCount: Int = 0,
) {
    companion object {
        const val DEFAULT_WHATSAPP_LINK =
            "https://whatsapp.com/channel/0029VbDuegC2Jl8ENNafqq03"
        const val DEFAULT_CHANNEL_NAME = "TAIVINA YA MIKEKE BURE"
        const val DEFAULT_CTA_PROMPT =
            "Bonyeza hapa ujiunge na Channel ya TAIVINA YA MIKEKE BURE"
        const val DEFAULT_BUTTON_LABEL = "JIUNGE WHATSAPP SASA"
        const val DEFAULT_WELCOME_NOTE =
            "Uchambuzi wa mechi za kila siku, mikeka ya bure, na taarifa za haraka moja kwa moja kwenye WhatsApp yako bila usumbufu."
    }
}
