package com.openclaw.assistant.speech

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.SystemClock
import android.speech.SpeechRecognizer
import android.util.Log
import com.openclaw.assistant.R
import com.openclaw.assistant.backend.BackendManager
import com.openclaw.assistant.backend.BackendType
import com.openclaw.assistant.backend.HermesEndpointSelection
import com.openclaw.assistant.backend.HermesUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Own build: speech to text by Gemini. The recording goes to the voice-transcribe plugin on the
 * Hermes server, which holds the Google key. When that server cannot be reached,
 * SpeechRecognizerManager uses Android's recogniser for a while.
 */
object GeminiRecognizer {
    private const val TAG = "GeminiStt"
    private const val SAMPLE_RATE = 16_000
    private const val WINDOW = 512
    private const val SILENCE_AFTER_SPEECH_MS = 1500L
    private const val MAX_UTTERANCE_MS = 20_000L
    private const val SKIP_BEEP_MS = 400L
    private const val PRE_ROLL_WINDOWS = 16
    private const val PAUSE_AFTER_FAILURE_MS = 2 * 60_000L

    data class Server(val url: String, val key: String)

    @Volatile
    private var unavailableUntil = 0L

    private val http = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    /** The Hermes server to transcribe with, or null to use Android's recogniser. */
    suspend fun server(context: Context): Server? {
        if (SystemClock.elapsedRealtime() < unavailableUntil) return null
        val backend = BackendManager.getInstance(context).backends.first().firstOrNull {
            it.type == BackendType.HERMES_API_SERVER && it.enabled && it.isPrimary
        } ?: return null
        val base = HermesEndpointSelection.forBackend(backend.id) ?: backend.baseUrl ?: return null
        val key = backend.apiKeyOrToken?.takeIf { it.isNotBlank() } ?: return null
        return Server("${HermesUrl.apiBase(base)}/plugins/voice-transcribe/transcribe", key)
    }

    @SuppressLint("MissingPermission")
    fun listen(
        context: Context,
        server: Server,
        language: String,
        noSpeechTimeoutMs: Long
    ): Flow<SpeechResult> = flow {
        val minBytes = AudioRecord.getMinBufferSize(
            SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION, SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBytes, SAMPLE_RATE * 2)
        )
        val audioError = SpeechResult.Error(
            context.getString(R.string.error_speech_audio), SpeechRecognizer.ERROR_AUDIO
        )
        try {
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                emit(audioError)
                return@flow
            }
            recorder.startRecording()
            if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                emit(audioError)
                return@flow
            }
            Log.i(TAG, "Listening")
            emit(SpeechResult.Ready)

            val endpointer =
                SpeechEndpointer(SILENCE_AFTER_SPEECH_MS, noSpeechTimeoutMs, MAX_UTTERANCE_MS)
            val detector = LoudnessDetector()
            val windows = ArrayList<ShortArray>()
            var heardMs = 0L
            var speechFrom = 0
            var loudest = -100f
            val pcm = ShortArray(WINDOW)
            while (true) {
                currentCoroutineContext().ensureActive()
                val read = recorder.read(pcm, 0, WINDOW)
                if (read <= 0) {
                    emit(audioError)
                    return@flow
                }
                val window = pcm.copyOf(read)
                windows.add(window)
                val durationMs = read * 1000L / SAMPLE_RATE
                heardMs += durationMs
                val decibel = decibel(window)
                loudest = maxOf(loudest, decibel)
                if (windows.size % 3 == 0) {
                    // the scale of RecognitionListener.onRmsChanged, about -2..10
                    emit(SpeechResult.RmsChanged(((decibel + 50f) / 4f).coerceIn(-2f, 10f)))
                }
                // the "I am listening" beep must not count as speech
                val isSpeech = heardMs > SKIP_BEEP_MS && detector.isSpeech(decibel)

                val event = endpointer.accept(isSpeech, durationMs)
                if (event == SpeechEndpointer.Event.SPEECH_STARTED) {
                    speechFrom = maxOf(0, windows.size - PRE_ROLL_WINDOWS)
                    emit(SpeechResult.Listening)
                } else if (event == SpeechEndpointer.Event.END_OF_SPEECH) {
                    break
                } else if (event == SpeechEndpointer.Event.NO_SPEECH) {
                    Log.i(TAG, "No speech, loudest ${loudest.toInt()} dB")
                    emit(
                        SpeechResult.Error(
                            context.getString(R.string.error_speech_input_timeout),
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                        )
                    )
                    return@flow
                }
            }
            recorder.stop()
            emit(SpeechResult.Processing)

            val samples = join(windows.subList(speechFrom, windows.size))
            val started = SystemClock.elapsedRealtime()
            val text = try {
                transcribe(server, language, wavOf(samples, SAMPLE_RATE))
            } catch (e: Exception) {
                Log.e(TAG, "Transcribing failed, using Android's recogniser for a while: ${e.message}")
                unavailableUntil = SystemClock.elapsedRealtime() + PAUSE_AFTER_FAILURE_MS
                // ERROR_CLIENT makes the callers start listening again
                emit(
                    SpeechResult.Error(
                        context.getString(R.string.error_speech_client),
                        SpeechRecognizer.ERROR_CLIENT
                    )
                )
                return@flow
            }
            Log.i(
                TAG,
                "Transcribed ${samples.size / SAMPLE_RATE.toFloat()} s in " +
                    "${SystemClock.elapsedRealtime() - started} ms, loudest ${loudest.toInt()} dB"
            )
            emit(
                if (text.isEmpty()) {
                    SpeechResult.Error(
                        context.getString(R.string.error_speech_no_match),
                        SpeechRecognizer.ERROR_NO_MATCH
                    )
                } else {
                    SpeechResult.Result(text = text, confidence = 1f, alternatives = emptyList())
                }
            )
        } finally {
            recorder.release()
        }
    }.flowOn(Dispatchers.IO)

    private fun transcribe(server: Server, language: String, wav: ByteArray): String {
        val request = Request.Builder()
            .url("${server.url}?lang=$language")
            .header("Authorization", "Bearer ${server.key}")
            .post(wav.toRequestBody("audio/wav".toMediaType()))
            .build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            return JSONObject(response.body?.string().orEmpty()).getString("text").trim()
        }
    }

    private fun join(windows: List<ShortArray>): ShortArray {
        val all = ShortArray(windows.sumOf { it.size })
        var at = 0
        for (window in windows) {
            window.copyInto(all, at)
            at += window.size
        }
        return all
    }

    private fun decibel(window: ShortArray): Float {
        var sum = 0.0
        for (sample in window) {
            val value = sample / 32768.0
            sum += value * value
        }
        return (20 * log10(sqrt(sum / window.size) + 1e-6)).toFloat()
    }
}
