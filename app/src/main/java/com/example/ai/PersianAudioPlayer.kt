package com.example.ai

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "PersianAudioPlayer"

class PersianAudioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentAudioFile: File? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _activeKey = MutableStateFlow<String?>(null)
    val activeKey: StateFlow<String?> = _activeKey.asStateFlow()

    @Synchronized
    fun playWavBytes(key: String, wavBytes: ByteArray, onError: (String) -> Unit) {
        stop()
        if (wavBytes.isEmpty()) {
            onError("داده صوتی خالی دریافت شد.")
            return
        }
        try {
            val outFile = File(context.cacheDir, "parsiban_tts_${System.currentTimeMillis()}.wav")
            outFile.writeBytes(wavBytes)
            currentAudioFile = outFile
            val mp = MediaPlayer().apply {
                setDataSource(outFile.absolutePath)
                prepare()
                setOnCompletionListener { player ->
                    runCatching { player.release() }
                    if (mediaPlayer === player) {
                        mediaPlayer = null
                    }
                    _isPlaying.value = false
                    _activeKey.value = null
                    cleanupAudioFile()
                }
                setOnErrorListener { player, what, extra ->
                    Log.e(TAG, "MediaPlayer error: what=$what extra=$extra")
                    runCatching { player.release() }
                    if (mediaPlayer === player) {
                        mediaPlayer = null
                    }
                    _isPlaying.value = false
                    _activeKey.value = null
                    cleanupAudioFile()
                    onError("خطا در پخش فایل صوتی")
                    true
                }
                start()
            }
            mediaPlayer = mp
            _activeKey.value = key
            _isPlaying.value = true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play TTS audio", e)
            stop()
            onError(e.localizedMessage ?: "خطا در آماده‌سازی صدا")
        }
    }

    @Synchronized
    fun stop() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) runCatching { stop() }
                runCatching { release() }
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _isPlaying.value = false
            _activeKey.value = null
            cleanupAudioFile()
        }
    }

    private fun cleanupAudioFile() {
        runCatching { currentAudioFile?.delete() }
        currentAudioFile = null
    }
}
