package com.example.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

enum class WhatsAppLinkType(val labelSwahili: String) {
    CHANNEL("Channel Rasmi ya WhatsApp"),
    GROUP("Kundi la WhatsApp"),
    DIRECT_CHAT("Chat Moja kwa Moja WhatsApp"),
}

object WhatsAppLinkUtils {

    private val phoneRegex = Regex("^[+]?[0-9\\s\\-()]{9,16}$")

    fun normalizeWhatsAppInput(
        rawInput: String,
        prefilledMessage: String? = null,
    ): Result<String> {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(
                IllegalArgumentException("Weka link ya WhatsApp au namba yako ya simu.")
            )
        }

        // Check if user pasted a phone number directly (e.g. 0712345678 or +255712345678)
        if (phoneRegex.matches(trimmed) && !trimmed.contains(".")) {
            val digitsOnly = trimmed.filter { it.isDigit() }
            val normalizedDigits = when {
                digitsOnly.startsWith("0") && digitsOnly.length == 10 -> "255${digitsOnly.drop(1)}"
                digitsOnly.length >= 9 -> digitsOnly
                else -> return Result.failure(
                    IllegalArgumentException("Namba ya simu si sahihi. Tumia mfano: +255712345678")
                )
            }
            val base = "https://wa.me/$normalizedDigits"
            val msg = prefilledMessage?.trim().orEmpty()
            val fullUrl = if (msg.isNotEmpty()) {
                val encoded = URLEncoder.encode(msg, "UTF-8").replace("+", "%20")
                "$base?text=$encoded"
            } else {
                base
            }
            return Result.success(fullUrl)
        }

        val withScheme = when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) ->
                "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
            trimmed.startsWith("whatsapp://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }

        val parsed = runCatching { java.net.URI(withScheme) }.getOrNull()
        val host = parsed?.host?.lowercase().orEmpty()
        val scheme = parsed?.scheme?.lowercase().orEmpty()

        val isWhatsAppDomain =
            scheme == "whatsapp" ||
                host == "whatsapp.com" ||
                host.endsWith(".whatsapp.com") ||
                host == "wa.me" ||
                host.endsWith(".wa.me") ||
                host == "api.whatsapp.com" ||
                host == "chat.whatsapp.com"

        if (!isWhatsAppDomain) {
            return Result.failure(
                IllegalArgumentException(
                    "Link inapaswa kuwa ya WhatsApp (mfano: https://whatsapp.com/channel/..., chat.whatsapp.com/... au wa.me/...)."
                )
            )
        }

        return Result.success(withScheme)
    }

    fun detectLinkType(url: String): WhatsAppLinkType {
        val lower = url.lowercase()
        return when {
            lower.contains("/channel/") -> WhatsAppLinkType.CHANNEL
            lower.contains("chat.whatsapp.com") -> WhatsAppLinkType.GROUP
            else -> WhatsAppLinkType.DIRECT_CHAT
        }
    }

    fun shortDisplayHost(url: String): String {
        val clean = url
            .removePrefix("https://")
            .removePrefix("http://")
            .trimEnd('/')
        return if (clean.length > 40) "${clean.take(37)}..." else clean
    }

    fun openWhatsAppLink(context: Context, url: String): Boolean {
        val uri = Uri.parse(url)
        val whatsAppPackages = listOf("com.whatsapp", "com.whatsapp.w4b")

        for (pkg in whatsAppPackages) {
            val targetedIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (targetedIntent.resolveActivity(context.packageManager) != null) {
                return try {
                    context.startActivity(targetedIntent)
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                }
            }
        }

        val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(fallbackIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun buildTikTokBioText(config: ChannelConfig): String {
        return buildString {
            appendLine("⚽ ${config.channelName}")
            appendLine(config.ctaPrompt)
            append("👇 Jiunge hapa: ${config.whatsappLink}")
        }
    }

    fun buildStandaloneLandingHtml(config: ChannelConfig): String {
        val safeTitle = escapeHtml(config.channelName)
        val safePrompt = escapeHtml(config.ctaPrompt)
        val safeNote = escapeHtml(config.welcomeNote)
        val safeButton = escapeHtml(config.buttonLabel)
        val safeUrl = escapeHtml(config.whatsappLink)

        return """
<!DOCTYPE html>
<html lang="sw">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$safeTitle</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 20px;
      background: radial-gradient(circle at top, #13543e 0%, #06251b 70%);
      color: #f2fbf6;
    }
    .card {
      width: 100%;
      max-width: 440px;
      background: rgba(15, 68, 51, 0.92);
      border: 1px solid #236e54;
      border-radius: 26px;
      padding: 32px 24px;
      text-align: center;
      box-shadow: 0 24px 50px rgba(0, 0, 0, 0.45);
    }
    .badge {
      display: inline-block;
      background: rgba(245, 158, 11, 0.16);
      color: #fde68a;
      border: 1px solid rgba(245, 158, 11, 0.45);
      font-size: 12px;
      font-weight: 700;
      letter-spacing: 0.8px;
      padding: 6px 14px;
      border-radius: 999px;
      margin-bottom: 18px;
      text-transform: uppercase;
    }
    h1 {
      font-size: 26px;
      line-height: 1.25;
      margin-bottom: 12px;
      color: #ffffff;
    }
    .prompt {
      font-size: 17px;
      font-weight: 600;
      color: #a7f3d0;
      margin-bottom: 12px;
      line-height: 1.45;
    }
    .note {
      font-size: 14px;
      color: #cfece0;
      line-height: 1.55;
      margin-bottom: 26px;
    }
    .cta-btn {
      display: block;
      width: 100%;
      padding: 18px 22px;
      background: #25d366;
      color: #032216;
      font-size: 18px;
      font-weight: 800;
      text-decoration: none;
      border-radius: 18px;
      box-shadow: 0 10px 26px rgba(37, 211, 102, 0.35);
      transition: transform 0.15s ease, background 0.15s ease;
    }
    .cta-btn:active { transform: scale(0.98); background: #1ebe5b; }
    .sub {
      margin-top: 14px;
      font-size: 12px;
      color: #83b89e;
    }
  </style>
</head>
<body>
  <main class="card">
    <span class="badge">Channel Rasmi • WhatsApp</span>
    <h1>$safeTitle</h1>
    <p class="prompt">$safePrompt</p>
    <p class="note">$safeNote</p>
    <a class="cta-btn" href="$safeUrl" target="_blank" rel="noopener noreferrer">$safeButton</a>
    <p class="sub">Inafunguka moja kwa moja kwenye WhatsApp bila kikwazo</p>
  </main>
</body>
</html>
        """.trimIndent()
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }
}
