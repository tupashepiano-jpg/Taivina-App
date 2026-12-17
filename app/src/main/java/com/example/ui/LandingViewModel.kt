package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChannelConfig
import com.example.data.ChannelPreferencesRepository
import com.example.data.WhatsAppLinkUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LandingUiState(
    val config: ChannelConfig = ChannelConfig(),
    val isSetupVisible: Boolean = false,
    val draftLink: String = ChannelConfig.DEFAULT_WHATSAPP_LINK,
    val draftChannelName: String = ChannelConfig.DEFAULT_CHANNEL_NAME,
    val draftCtaPrompt: String = ChannelConfig.DEFAULT_CTA_PROMPT,
    val draftButtonLabel: String = ChannelConfig.DEFAULT_BUTTON_LABEL,
    val draftWelcomeNote: String = ChannelConfig.DEFAULT_WELCOME_NOTE,
    val draftPrefilledMsg: String = "",
    val linkError: String? = null,
    val feedbackMessage: String? = null,
)

class LandingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChannelPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(LandingUiState())
    val uiState: StateFlow<LandingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.configFlow.collect { savedConfig ->
                _uiState.update { current ->
                    current.copy(
                        config = savedConfig,
                        draftLink = if (!current.isSetupVisible) savedConfig.whatsappLink else current.draftLink,
                        draftChannelName = if (!current.isSetupVisible) savedConfig.channelName else current.draftChannelName,
                        draftCtaPrompt = if (!current.isSetupVisible) savedConfig.ctaPrompt else current.draftCtaPrompt,
                        draftButtonLabel = if (!current.isSetupVisible) savedConfig.buttonLabel else current.draftButtonLabel,
                        draftWelcomeNote = if (!current.isSetupVisible) savedConfig.welcomeNote else current.draftWelcomeNote,
                    )
                }
            }
        }
    }

    fun onJoinWhatsAppClicked() {
        val currentConfig = _uiState.value.config
        val opened = WhatsAppLinkUtils.openWhatsAppLink(
            context = getApplication(),
            url = currentConfig.whatsappLink,
        )
        if (opened) {
            viewModelScope.launch {
                repository.incrementTapCount()
            }
        } else {
            _uiState.update {
                it.copy(
                    feedbackMessage = "Imeshindwa kufungua WhatsApp. Hakikisha una WhatsApp au kivinjari."
                )
            }
        }
    }

    fun onOpenSetup() {
        val cfg = _uiState.value.config
        _uiState.update {
            it.copy(
                isSetupVisible = true,
                draftLink = cfg.whatsappLink,
                draftChannelName = cfg.channelName,
                draftCtaPrompt = cfg.ctaPrompt,
                draftButtonLabel = cfg.buttonLabel,
                draftWelcomeNote = cfg.welcomeNote,
                linkError = null,
            )
        }
    }

    fun onCloseSetup() {
        _uiState.update { it.copy(isSetupVisible = false, linkError = null) }
    }

    fun onDraftLinkChanged(value: String) {
        _uiState.update { it.copy(draftLink = value, linkError = null) }
    }

    fun onDraftChannelNameChanged(value: String) {
        _uiState.update { it.copy(draftChannelName = value) }
    }

    fun onDraftCtaPromptChanged(value: String) {
        _uiState.update { it.copy(draftCtaPrompt = value) }
    }

    fun onDraftButtonLabelChanged(value: String) {
        _uiState.update { it.copy(draftButtonLabel = value) }
    }

    fun onDraftWelcomeNoteChanged(value: String) {
        _uiState.update { it.copy(draftWelcomeNote = value) }
    }

    fun onDraftPrefilledMsgChanged(value: String) {
        _uiState.update { it.copy(draftPrefilledMsg = value) }
    }

    fun onSaveSetup() {
        val state = _uiState.value
        val result = WhatsAppLinkUtils.normalizeWhatsAppInput(
            rawInput = state.draftLink,
            prefilledMessage = state.draftPrefilledMsg,
        )
        result.fold(
            onSuccess = { normalizedUrl ->
                viewModelScope.launch {
                    repository.saveConfig(
                        whatsappLink = normalizedUrl,
                        channelName = state.draftChannelName.trim(),
                        ctaPrompt = state.draftCtaPrompt.trim(),
                        buttonLabel = state.draftButtonLabel.trim(),
                        welcomeNote = state.draftWelcomeNote.trim(),
                    )
                    _uiState.update {
                        it.copy(
                            isSetupVisible = false,
                            linkError = null,
                            feedbackMessage = "Mipangilio ya Channel imehifadhiwa!",
                        )
                    }
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(linkError = error.message ?: "Link si sahihi.")
                }
            },
        )
    }

    fun onTestDraftLink() {
        val state = _uiState.value
        val result = WhatsAppLinkUtils.normalizeWhatsAppInput(
            rawInput = state.draftLink,
            prefilledMessage = state.draftPrefilledMsg,
        )
        result.fold(
            onSuccess = { normalizedUrl ->
                val opened = WhatsAppLinkUtils.openWhatsAppLink(getApplication(), normalizedUrl)
                if (!opened) {
                    _uiState.update {
                        it.copy(feedbackMessage = "Imeshindwa kufungua WhatsApp kwenye kifaa hiki.")
                    }
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(linkError = error.message ?: "Link si sahihi.")
                }
            },
        )
    }

    fun onResetDefaults() {
        viewModelScope.launch {
            repository.resetToDefaults()
            _uiState.update {
                it.copy(
                    draftLink = ChannelConfig.DEFAULT_WHATSAPP_LINK,
                    draftChannelName = ChannelConfig.DEFAULT_CHANNEL_NAME,
                    draftCtaPrompt = ChannelConfig.DEFAULT_CTA_PROMPT,
                    draftButtonLabel = ChannelConfig.DEFAULT_BUTTON_LABEL,
                    draftWelcomeNote = ChannelConfig.DEFAULT_WELCOME_NOTE,
                    draftPrefilledMsg = "",
                    linkError = null,
                    feedbackMessage = "Link na ujumbe vimerudishwa kama awali.",
                )
            }
        }
    }

    fun onCopyLink() {
        copyToClipboard("WhatsApp Channel Link", _uiState.value.config.whatsappLink)
        _uiState.update {
            it.copy(feedbackMessage = "Link imenakiliwa! Sasa unaweza kuibandika popote.")
        }
    }

    fun onCopyTikTokText() {
        val text = WhatsAppLinkUtils.buildTikTokBioText(_uiState.value.config)
        copyToClipboard("Ujumbe wa TikTok", text)
        _uiState.update {
            it.copy(feedbackMessage = "Ujumbe wa TikTok umenakiliwa!")
        }
    }

    fun onCopyStandaloneHtml() {
        val html = WhatsAppLinkUtils.buildStandaloneLandingHtml(_uiState.value.config)
        copyToClipboard("Landing Page HTML", html)
        _uiState.update {
            it.copy(feedbackMessage = "Kodi ya ukurasa wa wavuti (HTML) imenakiliwa!")
        }
    }

    fun onShareChannel() {
        val context = getApplication<Application>()
        val shareText = WhatsAppLinkUtils.buildTikTokBioText(_uiState.value.config)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Shiriki Channel ya WhatsApp").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun onShareStandaloneHtml() {
        val context = getApplication<Application>()
        val html = WhatsAppLinkUtils.buildStandaloneLandingHtml(_uiState.value.config)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "index.html - ${_uiState.value.config.channelName}")
            putExtra(Intent.EXTRA_TEXT, html)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Shiriki Ukurasa wa Wavuti (HTML)").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun onDismissFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard =
            getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
