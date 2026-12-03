package com.example.model

enum class AiProviderId(
    val id: String,
    val titleFa: String,
    val shortNameFa: String,
    val badgeFa: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val suggestedModels: List<String>,
    val descriptionFa: String,
    val requiresApiKey: Boolean
) {
    GEMINI_NATIVE(
        id = "gemini_native",
        titleFa = "جمنای داخلی (Firebase App Check)",
        shortNameFa = "جمنای داخلی",
        badgeFa = "بدون نیاز به کلید",
        defaultBaseUrl = "",
        defaultModel = "gemini-4-hydrogen",
        suggestedModels = listOf("gemini-4-hydrogen", "gemini-3.5-flash-lite"),
        descriptionFa = "متصل به سرویس داخلی Firebase AI Logic بدون نیاز به کلید API (در ایران در صورت کندی یا محدودیت شبکه، به صورت خودکار به درگاه ایران/پروکسی منتقل می‌شود).",
        requiresApiKey = false
    ),
    GEMINI_IRAN_RELAY(
        id = "gemini_iran_relay",
        titleFa = "جمنای (درگاه ایران / پروکسی اختصاصی)",
        shortNameFa = "جمنای ایران",
        badgeFa = "بدون فیلترشکن",
        defaultBaseUrl = "https://api.avalai.ir/v1",
        defaultModel = "gemini-2.5-flash",
        suggestedModels = listOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-4-hydrogen"),
        descriptionFa = "اتصال به جمنای از طریق درگاه‌های ایرانی یا Cloudflare Worker بدون نیاز به VPN.",
        requiresApiKey = true
    ),
    OPENAI_CHATGPT(
        id = "openai_chatgpt",
        titleFa = "چت‌جی‌پی‌تی (OpenAI ChatGPT)",
        shortNameFa = "ChatGPT",
        badgeFa = "OpenAI / درگاه",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini",
        suggestedModels = listOf("gpt-4o-mini", "gpt-4o", "gpt-4.1-mini", "o4-mini"),
        descriptionFa = "مدل‌های خانواده GPT از OpenAI؛ با تغییر نشانی پایه به درگاه ایرانی (مثل AvalAI یا GapGPT) روی اینترنت ایران کار می‌کند.",
        requiresApiKey = true
    ),
    ANTHROPIC_CLAUDE(
        id = "anthropic_claude",
        titleFa = "کلود (Anthropic Claude)",
        shortNameFa = "Claude",
        badgeFa = "تحلیل ادبی دقیق",
        defaultBaseUrl = "https://api.anthropic.com",
        defaultModel = "claude-3-5-haiku-latest",
        suggestedModels = listOf("claude-3-5-haiku-latest", "claude-sonnet-4-20250514", "claude-3-7-sonnet-latest"),
        descriptionFa = "بسیار دقیق در درک متون ادبی، نثر کلاسیک و دستور زبان فارسی؛ قابل اتصال مستقیم یا از طریق درگاه ایرانی.",
        requiresApiKey = true
    ),
    DEEPSEEK(
        id = "deepseek",
        titleFa = "دیپ‌سیک (DeepSeek)",
        shortNameFa = "DeepSeek",
        badgeFa = "سازگار در ایران",
        defaultBaseUrl = "https://api.deepseek.com/v1",
        defaultModel = "deepseek-chat",
        suggestedModels = listOf("deepseek-chat", "deepseek-reasoner"),
        descriptionFa = "قدرت استدلال بالا در قواعد دستوری و پاسخ‌دهی با احتمال دسترسی بهتر در اینترنت ایران.",
        requiresApiKey = true
    ),
    XAI_GROK(
        id = "xai_grok",
        titleFa = "گراک (xAI Grok)",
        shortNameFa = "Grok",
        badgeFa = "xAI / درگاه",
        defaultBaseUrl = "https://api.x.ai/v1",
        defaultModel = "grok-3-mini",
        suggestedModels = listOf("grok-3-mini", "grok-3"),
        descriptionFa = "مدل هوش مصنوعی xAI با پشتیبانی از نشانی رسمی یا درگاه واسط ایرانی.",
        requiresApiKey = true
    ),
    OPENROUTER_CUSTOM(
        id = "openrouter_custom",
        titleFa = "اوپن‌روتر / درگاه دلخواه (OpenAI-Compat)",
        shortNameFa = "درگاه سفارشی",
        badgeFa = "چندمدلی",
        defaultBaseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "qwen/qwen-2.5-72b-instruct",
        suggestedModels = listOf(
            "qwen/qwen-2.5-72b-instruct",
            "meta-llama/llama-3.3-70b-instruct",
            "openai/gpt-4o-mini",
            "anthropic/claude-3.5-haiku"
        ),
        descriptionFa = "پشتیبانی از OpenRouter یا هر سرور سازگار با استاندارد OpenAI برای اجرای مدل‌های آزاد و تجاری.",
        requiresApiKey = true
    );

    companion object {
        fun fromId(id: String?): AiProviderId =
            entries.firstOrNull { it.id == id } ?: GEMINI_NATIVE
    }
}

enum class IranRelayPreset(
    val id: String,
    val titleFa: String,
    val baseUrl: String,
    val noteFa: String
) {
    AVALAI(
        id = "avalai",
        titleFa = "آوال‌ای‌آی (AvalAI ایران)",
        baseUrl = "https://api.avalai.ir/v1",
        noteFa = "بدون فیلترشکن در ایران • پشتیبانی همزمان از ChatGPT، Claude، Gemini، DeepSeek و Grok با یک کلید"
    ),
    GAPGPT(
        id = "gapgpt",
        titleFa = "گپ‌جی‌پی‌تی (GapGPT ایران)",
        baseUrl = "https://api.gapgpt.app/v1",
        noteFa = "درگاه ایرانی سازگار با اینترنت داخل کشور برای تمام مدل‌های مطرح"
    ),
    METISAI(
        id = "metisai",
        titleFa = "متیس (MetisAI ایران)",
        baseUrl = "https://api.metisai.ir/openai/v1",
        noteFa = "درگاه داخلی سازگار با API استاندارد OpenAI"
    ),
    OPENROUTER(
        id = "openrouter",
        titleFa = "OpenRouter جهانی",
        baseUrl = "https://openrouter.ai/api/v1",
        noteFa = "دسترسی یکجا به ده‌ها مدل (GPT، Claude، Llama، Qwen، Gemini)"
    )
}

data class AiProviderConfig(
    val providerId: AiProviderId,
    val enabled: Boolean = providerId == AiProviderId.GEMINI_NATIVE,
    val apiKey: String = "",
    val baseUrl: String = providerId.defaultBaseUrl,
    val modelName: String = providerId.defaultModel
) {
    val isReady: Boolean
        get() = if (!providerId.requiresApiKey) {
            true
        } else {
            apiKey.isNotBlank() && baseUrl.isNotBlank() && modelName.isNotBlank()
        }
}

data class AiNetworkSettings(
    val iranBypassMode: Boolean = true,
    val universalIranRelayEnabled: Boolean = false,
    val universalIranRelayUrl: String = IranRelayPreset.AVALAI.baseUrl,
    val universalIranRelayKey: String = "",
    val selectedChatProvider: AiProviderId = AiProviderId.GEMINI_NATIVE,
    val configs: Map<AiProviderId, AiProviderConfig> = defaultProviderConfigs()
) {
    fun effectiveConfig(providerId: AiProviderId): AiProviderConfig {
        val raw = configs[providerId] ?: AiProviderConfig(providerId = providerId)
        if (providerId == AiProviderId.GEMINI_NATIVE) return raw
        if (raw.apiKey.isNotBlank()) return raw
        if (universalIranRelayEnabled && universalIranRelayKey.isNotBlank() && universalIranRelayUrl.isNotBlank()) {
            val mappedModel = when (providerId) {
                AiProviderId.GEMINI_IRAN_RELAY -> raw.modelName.ifBlank { "gemini-2.5-flash" }
                AiProviderId.OPENAI_CHATGPT -> raw.modelName.ifBlank { "gpt-4o-mini" }
                AiProviderId.ANTHROPIC_CLAUDE -> raw.modelName.ifBlank { "claude-3-5-haiku-latest" }
                AiProviderId.DEEPSEEK -> raw.modelName.ifBlank { "deepseek-chat" }
                AiProviderId.XAI_GROK -> raw.modelName.ifBlank { "grok-3-mini" }
                AiProviderId.OPENROUTER_CUSTOM -> raw.modelName.ifBlank { "qwen/qwen-2.5-72b-instruct" }
                AiProviderId.GEMINI_NATIVE -> raw.modelName
            }
            return raw.copy(
                enabled = true,
                apiKey = universalIranRelayKey,
                baseUrl = universalIranRelayUrl,
                modelName = mappedModel
            )
        }
        return raw
    }

    val readyProviderCount: Int
        get() = AiProviderId.entries.count { effectiveConfig(it).isReady }

    companion object {
        fun defaultProviderConfigs(): Map<AiProviderId, AiProviderConfig> =
            AiProviderId.entries.associateWith { AiProviderConfig(providerId = it) }
    }
}

enum class CouncilItemStatus {
    LOADING,
    SUCCESS,
    ERROR
}

data class ProviderCouncilResponse(
    val providerId: AiProviderId,
    val providerTitle: String,
    val modelUsed: String,
    val status: CouncilItemStatus,
    val answerText: String = "",
    val errorMessage: String? = null,
    val durationMs: Long = 0L
)

data class MultiAiCouncilState(
    val question: String = "",
    val isRunning: Boolean = false,
    val isSynthesizing: Boolean = false,
    val responses: List<ProviderCouncilResponse> = emptyList(),
    val synthesizedSummary: String? = null,
    val synthesizerName: String? = null,
    val synthesisError: String? = null
)
