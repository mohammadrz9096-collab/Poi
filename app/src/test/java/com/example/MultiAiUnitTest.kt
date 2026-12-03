package com.example

import com.example.ai.MultiAiClient
import com.example.ai.MultiAiOrchestrator
import com.example.model.AiNetworkSettings
import com.example.model.AiProviderConfig
import com.example.model.AiProviderId
import com.example.model.IranRelayPreset
import com.example.security.SecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MultiAiUnitTest {

    @Test
    fun urlNormalizationProducesExpectedEndpoints() {
        assertEquals(
            "https://api.avalai.ir/v1/chat/completions",
            MultiAiClient.normalizeOpenAiChatUrl("https://api.avalai.ir/v1/")
        )
        assertEquals(
            "https://api.metisai.ir/openai/v1/chat/completions",
            MultiAiClient.normalizeOpenAiChatUrl("https://api.metisai.ir/openai/v1")
        )
        assertEquals(
            "https://custom-proxy.example.com/v1/chat/completions",
            MultiAiClient.normalizeOpenAiChatUrl("https://custom-proxy.example.com")
        )
        assertEquals(
            "https://api.anthropic.com/v1/messages",
            MultiAiClient.normalizeAnthropicUrl("https://api.anthropic.com")
        )
        assertEquals(
            "https://cf-proxy.example.workers.dev/v1beta/models/gemini-2.5-flash:generateContent",
            MultiAiClient.normalizeGeminiRestUrl("https://cf-proxy.example.workers.dev", "gemini-2.5-flash")
        )
    }

    @Test
    fun openAiCompatibleGatewayDetectionWorksForIranRelays() {
        assertTrue(MultiAiClient.isOpenAiCompatibleGateway(IranRelayPreset.AVALAI.baseUrl))
        assertTrue(MultiAiClient.isOpenAiCompatibleGateway(IranRelayPreset.GAPGPT.baseUrl))
        assertTrue(MultiAiClient.isOpenAiCompatibleGateway(IranRelayPreset.METISAI.baseUrl))
        assertFalse(MultiAiClient.isOpenAiCompatibleGateway("https://my-cf-gemini-worker.example.workers.dev"))
    }

    @Test
    fun universalIranRelaySuppliesKeysAndGatewayToAllExternalProviders() {
        val settings = AiNetworkSettings(
            iranBypassMode = true,
            universalIranRelayEnabled = true,
            universalIranRelayUrl = IranRelayPreset.AVALAI.baseUrl,
            universalIranRelayKey = "test-relay-key-123"
        )
        assertTrue(settings.effectiveConfig(AiProviderId.GEMINI_NATIVE).isReady)
        val chatGpt = settings.effectiveConfig(AiProviderId.OPENAI_CHATGPT)
        val claude = settings.effectiveConfig(AiProviderId.ANTHROPIC_CLAUDE)
        val deepseek = settings.effectiveConfig(AiProviderId.DEEPSEEK)
        assertTrue(chatGpt.isReady)
        assertTrue(claude.isReady)
        assertTrue(deepseek.isReady)
        assertEquals("https://api.avalai.ir/v1", chatGpt.baseUrl)
        assertEquals("test-relay-key-123", claude.apiKey)
        assertEquals(AiProviderId.entries.size, settings.readyProviderCount)
    }

    @Test
    fun dedicatedProviderKeyOverridesUniversalRelay() {
        val dedicated = AiProviderConfig(
            providerId = AiProviderId.DEEPSEEK,
            enabled = true,
            apiKey = "ds-own-key",
            baseUrl = "https://api.deepseek.com/v1",
            modelName = "deepseek-reasoner"
        )
        val settings = AiNetworkSettings(
            universalIranRelayEnabled = true,
            universalIranRelayUrl = IranRelayPreset.AVALAI.baseUrl,
            universalIranRelayKey = "universal-key",
            configs = AiNetworkSettings.defaultProviderConfigs() + (AiProviderId.DEEPSEEK to dedicated)
        )
        val effective = settings.effectiveConfig(AiProviderId.DEEPSEEK)
        assertEquals("ds-own-key", effective.apiKey)
        assertEquals("https://api.deepseek.com/v1", effective.baseUrl)
        assertEquals("deepseek-reasoner", effective.modelName)
    }

    @Test
    fun extractJsonBlockStripsMarkdownCodeFences() {
        val raw = """
            ```json
            {"questions": [{"stem": "سوال ۱", "options": ["الف", "ب", "ج", "د"], "correctIndex": 0}]}
            ```
        """.trimIndent()
        val extracted = MultiAiOrchestrator.extractJsonBlock(raw)
        assertTrue(extracted.startsWith("{"))
        assertTrue(extracted.endsWith("}"))
        assertTrue(extracted.contains("\"questions\""))
    }

    @Test
    fun httpsEndpointValidationAllowsPublicHttpsAndBlocksUnsafeTargets() {
        assertTrue(SecurityManager.validateHttpsEndpoint("https://api.avalai.ir/v1/").isSuccess)
        assertTrue(SecurityManager.validateHttpsEndpoint("https://api.deepseek.com/v1").isSuccess)

        assertTrue(SecurityManager.validateHttpsEndpoint("").isFailure)
        assertTrue(SecurityManager.validateHttpsEndpoint("http://api.avalai.ir/v1").isFailure)
        assertTrue(SecurityManager.validateHttpsEndpoint("https://localhost:8080/v1").isFailure)
        assertTrue(SecurityManager.validateHttpsEndpoint("https://127.0.0.1/v1").isFailure)
        assertTrue(SecurityManager.validateHttpsEndpoint("https://10.0.0.5/v1").isFailure)
        assertTrue(SecurityManager.validateHttpsEndpoint("https://192.168.1.10/v1").isFailure)
        assertTrue(SecurityManager.validateHttpsEndpoint("https://169.254.169.254/latest").isFailure)
        assertTrue(SecurityManager.validateHttpsEndpoint("https://metadata.internal/v1").isFailure)
    }
}
