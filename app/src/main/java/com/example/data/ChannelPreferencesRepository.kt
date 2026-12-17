package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.channelDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "taivina_channel_prefs"
)

class ChannelPreferencesRepository(private val context: Context) {

    private object Keys {
        val WHATSAPP_LINK = stringPreferencesKey("whatsapp_link")
        val CHANNEL_NAME = stringPreferencesKey("channel_name")
        val CTA_PROMPT = stringPreferencesKey("cta_prompt")
        val BUTTON_LABEL = stringPreferencesKey("button_label")
        val WELCOME_NOTE = stringPreferencesKey("welcome_note")
        val TAP_COUNT = intPreferencesKey("tap_count")
    }

    val configFlow: Flow<ChannelConfig> = context.channelDataStore.data.map { prefs ->
        ChannelConfig(
            whatsappLink = prefs[Keys.WHATSAPP_LINK] ?: ChannelConfig.DEFAULT_WHATSAPP_LINK,
            channelName = prefs[Keys.CHANNEL_NAME] ?: ChannelConfig.DEFAULT_CHANNEL_NAME,
            ctaPrompt = prefs[Keys.CTA_PROMPT] ?: ChannelConfig.DEFAULT_CTA_PROMPT,
            buttonLabel = prefs[Keys.BUTTON_LABEL] ?: ChannelConfig.DEFAULT_BUTTON_LABEL,
            welcomeNote = prefs[Keys.WELCOME_NOTE] ?: ChannelConfig.DEFAULT_WELCOME_NOTE,
            tapCount = prefs[Keys.TAP_COUNT] ?: 0,
        )
    }

    suspend fun saveConfig(
        whatsappLink: String,
        channelName: String,
        ctaPrompt: String,
        buttonLabel: String,
        welcomeNote: String,
    ) {
        context.channelDataStore.edit { prefs ->
            prefs[Keys.WHATSAPP_LINK] = whatsappLink
            prefs[Keys.CHANNEL_NAME] = channelName.ifBlank { ChannelConfig.DEFAULT_CHANNEL_NAME }
            prefs[Keys.CTA_PROMPT] = ctaPrompt.ifBlank { ChannelConfig.DEFAULT_CTA_PROMPT }
            prefs[Keys.BUTTON_LABEL] = buttonLabel.ifBlank { ChannelConfig.DEFAULT_BUTTON_LABEL }
            prefs[Keys.WELCOME_NOTE] = welcomeNote.ifBlank { ChannelConfig.DEFAULT_WELCOME_NOTE }
        }
    }

    suspend fun incrementTapCount() {
        context.channelDataStore.edit { prefs ->
            val current = prefs[Keys.TAP_COUNT] ?: 0
            prefs[Keys.TAP_COUNT] = current + 1
        }
    }

    suspend fun resetToDefaults() {
        context.channelDataStore.edit { prefs ->
            prefs.remove(Keys.WHATSAPP_LINK)
            prefs.remove(Keys.CHANNEL_NAME)
            prefs.remove(Keys.CTA_PROMPT)
            prefs.remove(Keys.BUTTON_LABEL)
            prefs.remove(Keys.WELCOME_NOTE)
        }
    }
}
