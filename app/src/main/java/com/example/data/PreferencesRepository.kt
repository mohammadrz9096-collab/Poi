package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AiNetworkSettings
import com.example.model.AiProviderConfig
import com.example.model.AiProviderId
import com.example.model.ExamAttemptRecord
import com.example.model.IranRelayPreset
import com.example.security.SecurityManager
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppThemeOption
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "parsiban_prefs")

data class UserPreferencesState(
    val themeOption: AppThemeOption = AppThemeOption.DARK_BROWN,
    val fontOption: AppFontOption = AppFontOption.VAZIRMATN,
    val fontScale: Float = 1.0f,
    val pinEnabled: Boolean = false,
    val lockExamOnly: Boolean = false,
    val pinSalt: String = "",
    val pinHash: String = "",
    val failedPinAttempts: Int = 0,
    val pinLockoutUntilMillis: Long = 0L,
    val installationUuid: String = "",
    val completedLessonIds: Set<Int> = emptySet(),
    val bookmarkedWordIds: Set<String> = emptySet(),
    val examHistory: List<ExamAttemptRecord> = emptyList(),
    val tamperDetected: Boolean = false,
    val aiNetworkSettings: AiNetworkSettings = AiNetworkSettings()
)

class PreferencesRepository(
    private val context: Context,
    private val securityManager: SecurityManager
) {
    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val FONT_ID = stringPreferencesKey("font_id")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val LOCK_EXAM_ONLY = booleanPreferencesKey("lock_exam_only")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val FAILED_PIN_ATTEMPTS = intPreferencesKey("failed_pin_attempts")
        val PIN_LOCKOUT_UNTIL = longPreferencesKey("pin_lockout_until")
        val INSTALLATION_UUID = stringPreferencesKey("installation_uuid")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val COMPLETED_LESSONS_SIG = stringPreferencesKey("completed_lessons_sig")
        val BOOKMARKED_WORDS = stringSetPreferencesKey("bookmarked_words")
        val EXAM_HISTORY_JSON = stringPreferencesKey("exam_history_json")
        val EXAM_HISTORY_SIG = stringPreferencesKey("exam_history_sig")
        val AI_NETWORK_SETTINGS_JSON = stringPreferencesKey("ai_network_settings_json")
        val AI_RELAY_KEY_ENC = stringPreferencesKey("ai_relay_key_enc")
    }

    suspend fun ensureInstallationUuid(): String {
        val current = context.dataStore.data.first()[Keys.INSTALLATION_UUID]
        if (!current.isNullOrBlank()) return current
        val created = UUID.randomUUID().toString()
        context.dataStore.edit { prefs ->
            if (prefs[Keys.INSTALLATION_UUID].isNullOrBlank()) {
                prefs[Keys.INSTALLATION_UUID] = created
            }
        }
        return context.dataStore.data.first()[Keys.INSTALLATION_UUID] ?: created
    }

    val stateFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        val theme = AppThemeOption.fromId(prefs[Keys.THEME_ID])
        val font = AppFontOption.fromId(prefs[Keys.FONT_ID])
        val fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f)
        val pinEnabled = prefs[Keys.PIN_ENABLED] ?: false
        val lockExamOnly = prefs[Keys.LOCK_EXAM_ONLY] ?: false
        val pinSalt = prefs[Keys.PIN_SALT].orEmpty()
        val pinHash = prefs[Keys.PIN_HASH].orEmpty()
        val failedAttempts = prefs[Keys.FAILED_PIN_ATTEMPTS] ?: 0
        val lockoutUntil = prefs[Keys.PIN_LOCKOUT_UNTIL] ?: 0L
        val installUuid = prefs[Keys.INSTALLATION_UUID].orEmpty()
        val bookmarks = prefs[Keys.BOOKMARKED_WORDS] ?: emptySet()

        var tamper = false

        val rawCompleted = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
        val completedSig = prefs[Keys.COMPLETED_LESSONS_SIG]
        val completedCanonicalList = rawCompleted.mapNotNull { it.toIntOrNull() }.sorted().joinToString(",")
        val completedCanonicalPayload = securityManager.canonicalPayload("completed", installUuid, completedCanonicalList)
        val verifiedCompleted = if (rawCompleted.isEmpty()) {
            emptySet()
        } else if (installUuid.isNotBlank() && completedSig != null && securityManager.verifyPayload(completedCanonicalPayload, completedSig)) {
            rawCompleted.mapNotNull { it.toIntOrNull() }.toSet()
        } else {
            tamper = true
            emptySet()
        }

        val rawHistoryJson = prefs[Keys.EXAM_HISTORY_JSON].orEmpty()
        val historySig = prefs[Keys.EXAM_HISTORY_SIG]
        val verifiedHistory = if (rawHistoryJson.isBlank()) {
            emptyList()
        } else {
            val listPayload = securityManager.canonicalPayload("history", installUuid, rawHistoryJson)
            val listValid = installUuid.isNotBlank() && historySig != null && securityManager.verifyPayload(listPayload, historySig)
            val decoded = decodeExamHistory(rawHistoryJson, installUuid)
            if (!listValid) {
                tamper = true
                decoded.map { it.copy(isTampered = true) }
            } else {
                if (decoded.any { it.isTampered }) tamper = true
                decoded
            }
        }

        val aiSettings = decodeAiSettings(
            rawJson = prefs[Keys.AI_NETWORK_SETTINGS_JSON].orEmpty(),
            encRelayKey = prefs[Keys.AI_RELAY_KEY_ENC].orEmpty()
        )

        UserPreferencesState(
            themeOption = theme,
            fontOption = font,
            fontScale = fontScale,
            pinEnabled = pinEnabled && pinHash.isNotBlank(),
            lockExamOnly = lockExamOnly,
            pinSalt = pinSalt,
            pinHash = pinHash,
            failedPinAttempts = failedAttempts,
            pinLockoutUntilMillis = lockoutUntil,
            installationUuid = installUuid,
            completedLessonIds = verifiedCompleted,
            bookmarkedWordIds = bookmarks,
            examHistory = verifiedHistory,
            tamperDetected = tamper,
            aiNetworkSettings = aiSettings
        )
    }

    suspend fun saveAiNetworkSettings(settings: AiNetworkSettings) {
        val encRelay = if (settings.universalIranRelayKey.isNotBlank()) {
            securityManager.encryptSecret(settings.universalIranRelayKey)
        } else {
            ""
        }
        val encodedJson = encodeAiSettings(settings)
        context.dataStore.edit { prefs ->
            prefs[Keys.AI_NETWORK_SETTINGS_JSON] = encodedJson
            if (encRelay.isNotBlank()) {
                prefs[Keys.AI_RELAY_KEY_ENC] = encRelay
            } else {
                prefs.remove(Keys.AI_RELAY_KEY_ENC)
            }
        }
    }

    private fun encodeAiSettings(settings: AiNetworkSettings): String {
        val providersObj = JSONObject()
        AiProviderId.entries.forEach { pid ->
            val cfg = settings.configs[pid] ?: AiProviderConfig(pid)
            val encKey = if (cfg.apiKey.isNotBlank()) securityManager.encryptSecret(cfg.apiKey) else ""
            providersObj.put(
                pid.id,
                JSONObject().apply {
                    put("enabled", cfg.enabled)
                    put("apiKeyEnc", encKey)
                    put("baseUrl", cfg.baseUrl)
                    put("modelName", cfg.modelName)
                }
            )
        }
        return JSONObject().apply {
            put("iranBypassMode", settings.iranBypassMode)
            put("universalRelayEnabled", settings.universalIranRelayEnabled)
            put("universalRelayUrl", settings.universalIranRelayUrl)
            put("selectedChatProvider", settings.selectedChatProvider.id)
            put("providers", providersObj)
        }.toString()
    }

    private fun decodeAiSettings(rawJson: String, encRelayKey: String): AiNetworkSettings {
        if (rawJson.isBlank()) return AiNetworkSettings()
        return try {
            val root = JSONObject(rawJson)
            val relayKey = if (encRelayKey.isNotBlank()) securityManager.decryptSecret(encRelayKey) else ""
            val providersJson = root.optJSONObject("providers")
            val map = AiProviderId.entries.associateWith { pid ->
                val item = providersJson?.optJSONObject(pid.id)
                if (item == null) {
                    AiProviderConfig(pid)
                } else {
                    val encKey = item.optString("apiKeyEnc", "")
                    val plainKey = if (encKey.isNotBlank()) securityManager.decryptSecret(encKey) else ""
                    AiProviderConfig(
                        providerId = pid,
                        enabled = item.optBoolean("enabled", pid == AiProviderId.GEMINI_NATIVE),
                        apiKey = plainKey,
                        baseUrl = item.optString("baseUrl", pid.defaultBaseUrl).ifBlank { pid.defaultBaseUrl },
                        modelName = item.optString("modelName", pid.defaultModel).ifBlank { pid.defaultModel }
                    )
                }
            }
            AiNetworkSettings(
                iranBypassMode = root.optBoolean("iranBypassMode", true),
                universalIranRelayEnabled = root.optBoolean("universalRelayEnabled", false),
                universalIranRelayUrl = root.optString("universalRelayUrl", IranRelayPreset.AVALAI.baseUrl)
                    .ifBlank { IranRelayPreset.AVALAI.baseUrl },
                universalIranRelayKey = relayKey,
                selectedChatProvider = AiProviderId.fromId(root.optString("selectedChatProvider")),
                configs = map
            )
        } catch (_: Exception) {
            AiNetworkSettings()
        }
    }

    suspend fun setTheme(option: AppThemeOption) {
        context.dataStore.edit { it[Keys.THEME_ID] = option.id }
    }

    suspend fun setFontOption(option: AppFontOption) {
        context.dataStore.edit { it[Keys.FONT_ID] = option.id }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun setPin(pin: String, lockExamOnly: Boolean) {
        val salt = securityManager.generateSaltBase64()
        val hash = securityManager.hashPin(pin, salt)
        context.dataStore.edit {
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
            it[Keys.PIN_ENABLED] = true
            it[Keys.LOCK_EXAM_ONLY] = lockExamOnly
            it[Keys.FAILED_PIN_ATTEMPTS] = 0
            it[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun disablePin() {
        context.dataStore.edit {
            it[Keys.PIN_ENABLED] = false
            it.remove(Keys.PIN_SALT)
            it.remove(Keys.PIN_HASH)
            it[Keys.FAILED_PIN_ATTEMPTS] = 0
            it[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun recordPinAttemptResult(success: Boolean, nowMillis: Long): Long {
        var lockoutUntil = 0L
        context.dataStore.edit { prefs ->
            if (success) {
                prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
                prefs[Keys.PIN_LOCKOUT_UNTIL] = 0L
            } else {
                val nextAttempts = (prefs[Keys.FAILED_PIN_ATTEMPTS] ?: 0) + 1
                val duration = securityManager.computeLockoutDurationMs(nextAttempts)
                lockoutUntil = if (duration > 0L) nowMillis + duration else 0L
                prefs[Keys.FAILED_PIN_ATTEMPTS] = nextAttempts
                prefs[Keys.PIN_LOCKOUT_UNTIL] = lockoutUntil
            }
        }
        return lockoutUntil
    }

    suspend fun setLockExamOnly(examOnly: Boolean) {
        context.dataStore.edit { it[Keys.LOCK_EXAM_ONLY] = examOnly }
    }

    suspend fun toggleLessonCompleted(lessonId: Int) {
        val installUuid = ensureInstallationUuid()
        context.dataStore.edit { prefs ->
            val currentRaw = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            val sig = prefs[Keys.COMPLETED_LESSONS_SIG]
            val currentList = currentRaw.mapNotNull { it.toIntOrNull() }.sorted().joinToString(",")
            val currentPayload = securityManager.canonicalPayload("completed", installUuid, currentList)
            val validSet = if (currentRaw.isEmpty() || (sig != null && securityManager.verifyPayload(currentPayload, sig))) {
                currentRaw.mapNotNull { it.toIntOrNull() }.toMutableSet()
            } else {
                mutableSetOf()
            }
            if (!validSet.add(lessonId)) {
                validSet.remove(lessonId)
            }
            val nextList = validSet.sorted().joinToString(",")
            val nextPayload = securityManager.canonicalPayload("completed", installUuid, nextList)
            prefs[Keys.COMPLETED_LESSONS] = validSet.map { it.toString() }.toSet()
            prefs[Keys.COMPLETED_LESSONS_SIG] = securityManager.signPayload(nextPayload)
        }
    }

    suspend fun toggleWordBookmark(wordId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_WORDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(wordId)) {
                current.remove(wordId)
            }
            prefs[Keys.BOOKMARKED_WORDS] = current
        }
    }

    suspend fun recordExamAttempt(record: ExamAttemptRecord) {
        val installUuid = ensureInstallationUuid()
        context.dataStore.edit { prefs ->
            val oldJson = prefs[Keys.EXAM_HISTORY_JSON].orEmpty()
            val oldSig = prefs[Keys.EXAM_HISTORY_SIG]
            val oldPayload = securityManager.canonicalPayload("history", installUuid, oldJson)
            val existing = if (oldJson.isNotBlank() && oldSig != null && securityManager.verifyPayload(oldPayload, oldSig)) {
                decodeExamHistory(oldJson, installUuid).filter { !it.isTampered }.toMutableList()
            } else {
                mutableListOf()
            }
            existing.add(0, record.copy(isTampered = false))
            val trimmed = existing.take(25)
            val encoded = encodeExamHistory(trimmed, installUuid)
            val newPayload = securityManager.canonicalPayload("history", installUuid, encoded)
            prefs[Keys.EXAM_HISTORY_JSON] = encoded
            prefs[Keys.EXAM_HISTORY_SIG] = securityManager.signPayload(newPayload)
        }
    }

    suspend fun clearExamHistory() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.EXAM_HISTORY_JSON)
            prefs.remove(Keys.EXAM_HISTORY_SIG)
        }
    }

    suspend fun resetTamperedProgress() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.COMPLETED_LESSONS)
            prefs.remove(Keys.COMPLETED_LESSONS_SIG)
            prefs.remove(Keys.EXAM_HISTORY_JSON)
            prefs.remove(Keys.EXAM_HISTORY_SIG)
        }
    }

    suspend fun simulateTamperLatestRecordForDebug() {
        val installUuid = ensureInstallationUuid()
        context.dataStore.edit { prefs ->
            val oldJson = prefs[Keys.EXAM_HISTORY_JSON].orEmpty()
            if (oldJson.isNotBlank()) {
                val arr = JSONArray(oldJson)
                if (arr.length() > 0) {
                    val first = arr.getJSONObject(0)
                    first.put("earned", 99.0)
                    val modifiedJson = arr.toString()
                    prefs[Keys.EXAM_HISTORY_JSON] = modifiedJson
                    val payload = securityManager.canonicalPayload("history", installUuid, modifiedJson)
                    prefs[Keys.EXAM_HISTORY_SIG] = securityManager.signPayload(payload)
                }
            }
        }
    }

    private fun recordCanonicalPayload(rec: ExamAttemptRecord, installUuid: String): String {
        return securityManager.canonicalPayload(
            "exam_rec",
            installUuid,
            rec.id,
            rec.timestampMillis.toString(),
            rec.modeTitle,
            rec.lessonTitlesSummary,
            rec.correctCount.toString(),
            rec.totalCount.toString(),
            rec.earnedScore.toString(),
            rec.maxScore.toString()
        )
    }

    private fun encodeExamHistory(items: List<ExamAttemptRecord>, installUuid: String): String {
        val array = JSONArray()
        items.forEach { item ->
            val lessonObj = JSONObject()
            item.perLessonBreakdown.forEach { (k, v) -> lessonObj.put(k, "${v.first}:${v.second}") }
            val catObj = JSONObject()
            item.perCategoryBreakdown.forEach { (k, v) -> catObj.put(k, "${v.first}:${v.second}") }
            val recSig = securityManager.signPayload(recordCanonicalPayload(item, installUuid))
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("ts", item.timestampMillis)
                    put("mode", item.modeTitle)
                    put("lessons", item.lessonTitlesSummary)
                    put("correct", item.correctCount)
                    put("total", item.totalCount)
                    put("earned", item.earnedScore)
                    put("max", item.maxScore)
                    put("perLesson", lessonObj)
                    put("perCat", catObj)
                    put("recSig", recSig)
                }
            )
        }
        return array.toString()
    }

    private fun decodeExamHistory(json: String, installUuid: String): List<ExamAttemptRecord> {
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { idx ->
                val obj = array.getJSONObject(idx)
                val rec = ExamAttemptRecord(
                    id = obj.getString("id"),
                    timestampMillis = obj.getLong("ts"),
                    modeTitle = obj.getString("mode"),
                    lessonTitlesSummary = obj.getString("lessons"),
                    correctCount = obj.getInt("correct"),
                    totalCount = obj.getInt("total"),
                    earnedScore = obj.getDouble("earned"),
                    maxScore = obj.getDouble("max"),
                    perLessonBreakdown = parseBreakdown(obj.optJSONObject("perLesson")),
                    perCategoryBreakdown = parseBreakdown(obj.optJSONObject("perCat")),
                    isTampered = false
                )
                val recSig = obj.optString("recSig", "")
                val sigValid = installUuid.isNotBlank() &&
                    recSig.isNotBlank() &&
                    securityManager.verifyPayload(recordCanonicalPayload(rec, installUuid), recSig)
                rec.copy(isTampered = !sigValid)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseBreakdown(obj: JSONObject?): Map<String, Pair<Int, Int>> {
        if (obj == null) return emptyMap()
        val result = linkedMapOf<String, Pair<Int, Int>>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val parts = obj.optString(key).split(":")
            if (parts.size == 2) {
                val c = parts[0].toIntOrNull() ?: 0
                val t = parts[1].toIntOrNull() ?: 0
                result[key] = c to t
            }
        }
        return result
    }
}
