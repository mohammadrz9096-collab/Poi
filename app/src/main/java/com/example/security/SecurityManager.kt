package com.example.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private const val TAG = "ParsiBanSecurity"
private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
private const val HMAC_KEY_ALIAS = "parsiban_integrity_hmac_v2"
private const val AES_KEY_ALIAS = "parsiban_ai_secrets_aes_v1"
private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
private const val GCM_IV_LEN = 12
private const val GCM_TAG_BITS = 128

/**
 * Provides salted SHA-256 PIN verification with rate-limiting helpers,
 * delimiter-safe canonical payload encoding, AndroidKeyStore-backed HMAC-SHA256
 * integrity verification, AES-256-GCM encryption for user API keys, and HTTPS SSRF checks.
 *
 * Security rule: On real Android devices, if AndroidKeyStore fails, no hardcoded fallback key
 * is used — a SecurityException is thrown loudly. An ephemeral/test key is permitted ONLY when
 * explicitly running under JVM/Robolectric unit tests.
 */
class SecurityManager(
    private val context: Context,
    private val allowUnitTestKeyOverride: Boolean = false
) {

    fun generateSaltBase64(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val combined = "$saltBase64:$pin:${context.packageName}".toByteArray(StandardCharsets.UTF_8)
        val hash = digest.digest(combined)
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    fun verifyPin(candidatePin: String, saltBase64: String, expectedHash: String): Boolean {
        if (candidatePin.isBlank() || saltBase64.isBlank() || expectedHash.isBlank()) return false
        val actual = hashPin(candidatePin, saltBase64)
        return MessageDigest.isEqual(
            actual.toByteArray(StandardCharsets.UTF_8),
            expectedHash.toByteArray(StandardCharsets.UTF_8)
        )
    }

    /**
     * Computes exponential backoff lockout duration in milliseconds after consecutive failures.
     * 0..2 failures -> 0ms (no lockout)
     * 3 failures -> 15s, 4 -> 30s, 5 -> 60s, 6+ -> 120s
     */
    fun computeLockoutDurationMs(consecutiveFailures: Int): Long {
        if (consecutiveFailures < 3) return 0L
        val shift = (consecutiveFailures - 3).coerceIn(0, 3)
        return 15_000L shl shift
    }

    /**
     * Escapes backslashes and pipe delimiters so user/dynamic strings cannot inject extra
     * fields into canonical HMAC-signed payloads.
     */
    fun canonicalPayload(vararg fields: String): String {
        return fields.joinToString("|") { escapeField(it) }
    }

    private fun escapeField(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '|' -> sb.append("\\p")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun signPayload(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(getOrCreateHmacKey())
        val raw = mac.doFinal(payload.toByteArray(StandardCharsets.UTF_8))
        return Base64.encodeToString(raw, Base64.NO_WRAP)
    }

    fun verifyPayload(payload: String, signatureBase64: String): Boolean {
        if (signatureBase64.isBlank()) return false
        return try {
            val expected = signPayload(payload)
            MessageDigest.isEqual(
                expected.toByteArray(StandardCharsets.UTF_8),
                signatureBase64.toByteArray(StandardCharsets.UTF_8)
            )
        } catch (e: Exception) {
            Log.e(TAG, "HMAC verification failed", e)
            false
        }
    }

    fun encryptSecret(plaintext: String): String {
        if (plaintext.isBlank()) return ""
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateAesKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))
        val combined = ByteArray(iv.size + ciphertext.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decryptSecret(cipherBase64: String): String {
        if (cipherBase64.isBlank()) return ""
        return try {
            val combined = Base64.decode(cipherBase64, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LEN) return ""
            val iv = combined.copyOfRange(0, GCM_IV_LEN)
            val encrypted = combined.copyOfRange(GCM_IV_LEN, combined.size)
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decrypt secret", e)
            ""
        }
    }

    /**
     * Enforces HTTPS-only external URLs and rejects loopback/private/link-local targets.
     */
    fun validateHttpsEndpoint(rawUrl: String): Result<String> = Companion.validateHttpsEndpoint(rawUrl)

    companion object {
        fun validateHttpsEndpoint(rawUrl: String): Result<String> {
            val trimmed = rawUrl.trim().trimEnd('/')
            if (trimmed.isBlank()) {
                return Result.failure(IllegalArgumentException("نشانی سرور نمی‌تواند خالی باشد."))
            }
            val uri = runCatching { URI(trimmed) }.getOrNull()
                ?: return Result.failure(IllegalArgumentException("ساختار نشانی اینترنتی نامعتبر است."))
            if (!uri.scheme.equals("https", ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("برای امنیت کلید API فقط نشانی HTTPS مجاز است."))
            }
            val host = uri.host?.lowercase()?.trim()
                ?: return Result.failure(IllegalArgumentException("دامنه میزبان در نشانی یافت نشد."))
            if (isDisallowedHost(host)) {
                return Result.failure(IllegalArgumentException("استفاده از نشانی‌های محلی یا شبکه داخلی مجاز نیست."))
            }
            return Result.success(trimmed)
        }

        private fun isDisallowedHost(host: String): Boolean {
            val clean = host.trim('[', ']')
            if (clean == "localhost" ||
                clean == "0.0.0.0" ||
                clean == "::1" ||
                clean.endsWith(".local") ||
                clean.endsWith(".internal") ||
                clean.endsWith(".localhost") ||
                !clean.contains('.')
            ) {
                return true
            }
            val ipv4Parts = clean.split(".")
            if (ipv4Parts.size == 4 && ipv4Parts.all { it.toIntOrNull() in 0..255 }) {
                val a = ipv4Parts[0].toInt()
                val b = ipv4Parts[1].toInt()
                if (a == 127 || a == 10 || a == 0) return true
                if (a == 169 && b == 254) return true
                if (a == 172 && b in 16..31) return true
                if (a == 192 && b == 168) return true
                if (a == 100 && b in 64..127) return true
            }
            return false
        }
    }

    private fun isUnitTestEnvironment(): Boolean {
        if (allowUnitTestKeyOverride) return true
        return Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }

    private fun getOrCreateHmacKey(): SecretKey {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val existing = keyStore.getKey(HMAC_KEY_ALIAS, null) as? SecretKey
            if (existing != null) return existing

            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_HMAC_SHA256,
                KEYSTORE_PROVIDER
            )
            keyGenerator.init(
                KeyGenParameterSpec.Builder(
                    HMAC_KEY_ALIAS,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
                ).build()
            )
            keyGenerator.generateKey()
        } catch (e: Exception) {
            if (isUnitTestEnvironment()) {
                val testSeed = MessageDigest.getInstance("SHA-256")
                    .digest("unit-test-only-${context.packageName}".toByteArray(StandardCharsets.UTF_8))
                SecretKeySpec(testSeed, "HmacSHA256")
            } else {
                Log.e(TAG, "Critical: AndroidKeyStore unavailable on device", e)
                throw SecurityException(
                    "کلید سخت‌افزاری AndroidKeyStore در دسترس نیست؛ حفظ یکپارچگی امنیتی امکان‌پذیر نیست.",
                    e
                )
            }
        }
    }

    private fun getOrCreateAesKey(): SecretKey {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val existing = keyStore.getKey(AES_KEY_ALIAS, null) as? SecretKey
            if (existing != null) return existing

            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE_PROVIDER
            )
            keyGenerator.init(
                KeyGenParameterSpec.Builder(
                    AES_KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            keyGenerator.generateKey()
        } catch (e: Exception) {
            if (isUnitTestEnvironment()) {
                val testSeed = MessageDigest.getInstance("SHA-256")
                    .digest("unit-test-aes-${context.packageName}".toByteArray(StandardCharsets.UTF_8))
                SecretKeySpec(testSeed, "AES")
            } else {
                Log.e(TAG, "Critical: AndroidKeyStore AES unavailable on device", e)
                throw SecurityException(
                    "کلید رمزنگاری AndroidKeyStore در دسترس نیست.",
                    e
                )
            }
        }
    }
}
