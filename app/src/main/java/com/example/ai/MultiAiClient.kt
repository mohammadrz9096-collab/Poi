package com.example.ai

import com.example.model.AiProviderConfig
import com.example.model.AiProviderId
import com.example.model.ChatMessage
import com.example.security.SecurityManager
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

private const val SYSTEM_PROMPT_FA =
    "تو «استاد پارسی‌بان»، دبیر مجرب، ادیب و متخصص طراحی آزمون فارسی پایه دهم هستی. " +
        "همیشه به زبان فارسی روان، دقیق، علمی و محترمانه پاسخ بده. " +
        "تحلیل‌ها را در سه قلمرو زبانی، ادبی و فکری دسته‌بندی کن، ریشه واژگان را دقیق بگو و از آوردن مطالب نامطمئن خودداری کن."

/**
 * Multi-provider REST client supporting ChatGPT (OpenAI), Claude (Anthropic), DeepSeek,
 * xAI Grok, OpenRouter, and Iran-accessible relays / Cloudflare Gemini reverse proxies.
 *
 * Security: Never logs API keys or Authorization headers, enforces HTTPS endpoints only,
 * and rejects private/loopback hosts via SecurityManager.validateHttpsEndpoint().
 */
class MultiAiClient(
    private val securityManager: SecurityManager? = null
) {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(55, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    suspend fun generateCompletion(
        config: AiProviderConfig,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        systemInstruction: String = SYSTEM_PROMPT_FA
    ): String = withContext(Dispatchers.IO) {
        if (!config.isReady) {
            throw IllegalStateException("کلید API یا نشانی درگاه برای ${config.providerId.shortNameFa} تنظیم نشده است.")
        }

        val validatedUrl = if (securityManager != null) {
            securityManager.validateHttpsEndpoint(config.baseUrl).getOrElse { err ->
                throw IllegalArgumentException(err.message ?: "نشانی درگاه نامعتبر است.")
            }
        } else {
            config.baseUrl.trim().trimEnd('/')
        }

        val useAnthropicNative = config.providerId == AiProviderId.ANTHROPIC_CLAUDE &&
            validatedUrl.contains("api.anthropic.com", ignoreCase = true)

        val useGeminiNativeProxy = config.providerId == AiProviderId.GEMINI_IRAN_RELAY &&
            !isOpenAiCompatibleGateway(validatedUrl)

        val request = when {
            useAnthropicNative -> buildAnthropicRequest(validatedUrl, config.apiKey, config.modelName, historyMessages, userPrompt, systemInstruction)
            useGeminiNativeProxy -> buildGeminiRestRequest(validatedUrl, config.apiKey, config.modelName, historyMessages, userPrompt, systemInstruction)
            else -> buildOpenAiRequest(validatedUrl, config.apiKey, config.modelName, historyMessages, userPrompt, systemInstruction)
        }

        try {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(translateHttpError(response.code, rawBody, config.providerId))
                }
                val parsed = when {
                    useAnthropicNative -> parseAnthropicResponse(rawBody)
                    useGeminiNativeProxy -> parseGeminiRestResponse(rawBody)
                    else -> parseOpenAiResponse(rawBody)
                }
                if (parsed.isBlank()) {
                    throw IOException("پاسخ متنی معتبری از ${config.providerId.shortNameFa} دریافت نشد.")
                }
                parsed
            }
        } catch (e: IOException) {
            if (e.message?.any { it in '\u0600'..'\u06FF' } == true) {
                throw e
            }
            throw IOException(translateNetworkException(e, config.providerId), e)
        }
    }

    private fun buildOpenAiRequest(
        baseUrl: String,
        apiKey: String,
        modelName: String,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        systemInstruction: String
    ): Request {
        val url = normalizeOpenAiChatUrl(baseUrl)
        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemInstruction))
            historyMessages.filter { !it.isStreaming && it.id != "welcome" }.takeLast(10).forEach { msg ->
                put(
                    JSONObject()
                        .put("role", if (msg.isUser) "user" else "assistant")
                        .put("content", msg.text)
                )
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val payload = JSONObject()
            .put("model", modelName.trim())
            .put("messages", messages)
            .put("temperature", 0.4)
            .toString()

        return Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${apiKey.trim()}")
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .post(payload.toRequestBody(JSON_MEDIA))
            .build()
    }

    private fun buildAnthropicRequest(
        baseUrl: String,
        apiKey: String,
        modelName: String,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        systemInstruction: String
    ): Request {
        val url = normalizeAnthropicUrl(baseUrl)
        val messages = JSONArray().apply {
            historyMessages.filter { !it.isStreaming && it.id != "welcome" }.takeLast(10).forEach { msg ->
                put(
                    JSONObject()
                        .put("role", if (msg.isUser) "user" else "assistant")
                        .put("content", msg.text)
                )
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val payload = JSONObject()
            .put("model", modelName.trim())
            .put("max_tokens", 2048)
            .put("system", systemInstruction)
            .put("messages", messages)
            .toString()

        return Request.Builder()
            .url(url)
            .header("x-api-key", apiKey.trim())
            .header("anthropic-version", "2023-06-01")
            .header("Content-Type", "application/json")
            .post(payload.toRequestBody(JSON_MEDIA))
            .build()
    }

    private fun buildGeminiRestRequest(
        baseUrl: String,
        apiKey: String,
        modelName: String,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        systemInstruction: String
    ): Request {
        val url = normalizeGeminiRestUrl(baseUrl, modelName.trim())
        val contents = JSONArray().apply {
            historyMessages.filter { !it.isStreaming && it.id != "welcome" }.takeLast(10).forEach { msg ->
                put(
                    JSONObject()
                        .put("role", if (msg.isUser) "user" else "model")
                        .put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                )
            }
            put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            )
        }
        val payload = JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            .put("contents", contents)
            .toString()

        return Request.Builder()
            .url(url)
            .header("x-goog-api-key", apiKey.trim())
            .header("Content-Type", "application/json")
            .post(payload.toRequestBody(JSON_MEDIA))
            .build()
    }

    companion object {
        fun isOpenAiCompatibleGateway(baseUrl: String): Boolean {
            val lower = baseUrl.lowercase()
            return lower.endsWith("/v1") ||
                lower.contains("/v1/") ||
                lower.contains("avalai") ||
                lower.contains("gapgpt") ||
                lower.contains("metisai") ||
                lower.contains("openrouter") ||
                lower.contains("liara") ||
                lower.contains("openai")
        }

        fun normalizeOpenAiChatUrl(baseUrl: String): String {
            val clean = baseUrl.trim().trimEnd('/')
            return when {
                clean.endsWith("/chat/completions") -> clean
                clean.endsWith("/v1") || clean.endsWith("/openai") -> "$clean/chat/completions"
                else -> "$clean/v1/chat/completions"
            }
        }

        fun normalizeAnthropicUrl(baseUrl: String): String {
            val clean = baseUrl.trim().trimEnd('/')
            return when {
                clean.endsWith("/messages") -> clean
                clean.endsWith("/v1") -> "$clean/messages"
                else -> "$clean/v1/messages"
            }
        }

        fun normalizeGeminiRestUrl(baseUrl: String, modelName: String): String {
            val clean = baseUrl.trim().trimEnd('/')
            val safeModel = modelName.ifBlank { "gemini-2.5-flash" }
            return when {
                clean.contains(":generateContent") -> clean
                clean.endsWith("/v1beta") -> "$clean/models/$safeModel:generateContent"
                else -> "$clean/v1beta/models/$safeModel:generateContent"
            }
        }

        fun parseOpenAiResponse(rawJson: String): String {
            val root = JSONObject(rawJson)
            val choices = root.optJSONArray("choices") ?: return ""
            if (choices.length() == 0) return ""
            val msg = choices.getJSONObject(0).optJSONObject("message") ?: return ""
            return msg.optString("content", "").trim()
        }

        fun parseAnthropicResponse(rawJson: String): String {
            val root = JSONObject(rawJson)
            val contentArr = root.optJSONArray("content") ?: return ""
            val sb = StringBuilder()
            for (i in 0 until contentArr.length()) {
                val item = contentArr.optJSONObject(i) ?: continue
                if (item.optString("type") == "text") {
                    sb.append(item.optString("text", ""))
                }
            }
            return sb.toString().trim()
        }

        fun parseGeminiRestResponse(rawJson: String): String {
            val root = JSONObject(rawJson)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val parts = candidates.getJSONObject(0)
                .optJSONObject("content")
                ?.optJSONArray("parts") ?: return ""
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val p = parts.optJSONObject(i) ?: continue
                sb.append(p.optString("text", ""))
            }
            return sb.toString().trim()
        }

        fun translateHttpError(code: Int, body: String, provider: AiProviderId): String {
            val apiMsg = runCatching {
                JSONObject(body).optJSONObject("error")?.optString("message")
            }.getOrNull().orEmpty()
            return when (code) {
                401 -> "کلید API برای ${provider.shortNameFa} نادرست یا نامعتبر است (کد ۴۰۱)."
                402 -> "اعتبار حساب ${provider.shortNameFa} کافی نیست (کد ۴۰۲)."
                403 -> "دسترسی مسدود شده است (کد ۴۰۳). در اینترنت ایران از درگاه واسط یا تغییر مسیر استفاده کنید."
                404 -> "نشانی درگاه یا نام مدل برای ${provider.shortNameFa} یافت نشد (کد ۴۰۴)."
                429 -> "محدودیت تعداد درخواست یا سهمیه ${provider.shortNameFa} پر شده است (کد ۴۲۹)."
                in 500..599 -> "سرور ${provider.shortNameFa} موقتاً پاسخگو نیست (کد $code)."
                else -> "خطای سرویس ${provider.shortNameFa} (کد $code)${if (apiMsg.isNotBlank()) ": $apiMsg" else ""}"
            }
        }

        fun translateNetworkException(e: Exception, provider: AiProviderId): String {
            return when (e) {
                is UnknownHostException ->
                    "نام دامنه ${provider.shortNameFa} در اینترنت فعلی پیدا نشد؛ اتصال شبکه یا نشانی درگاه ایران را بررسی کنید."
                is ConnectException, is SocketTimeoutException ->
                    "پاسخی از سرور ${provider.shortNameFa} در اینترنت فعلی دریافت نشد (احتمال محدودیت شبکه یا فیلترینگ؛ از درگاه سازگار با ایران استفاده کنید)."
                is SSLException ->
                    "برقراری ارتباط امن HTTPS با ${provider.shortNameFa} با اختلال شبکه مواجه شد (در اینترنت ایران از درگاه واسط استفاده کنید)."
                else -> e.localizedMessage ?: "خطای ارتباط با ${provider.shortNameFa}"
            }
        }
    }
}
