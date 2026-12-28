package com.ynotlabs.cathopedia.speech

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.FileInputStream
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

@Composable
actual fun rememberSpeechEngine(): SpeechEngine {
    val context = LocalContext.current
    val engine = remember {
        val app = context.applicationContext
        PrayerAudioPacks.directory = java.io.File(app.filesDir, "prayer_audio").path
        RecordedSpeechEngine(AndroidSpeechEngine(app), AndroidSegmentPlayer())
    }
    DisposableEffect(engine) { onDispose { engine.release() } }
    return engine
}

/** Normal speed for prayer: a little slower than the engine's conversational default. */
private const val PRAYER_PACE = 0.9f

private class AndroidSpeechEngine(private val context: Context) : SpeechEngine {
    private val main = Handler(Looper.getMainLooper())
    /** One utterance in flight: [base] is where in the part's text the spoken substring starts. */
    private class Utterance(
        val base: Int,
        val onProgress: (Int) -> Unit,
        val onDone: () -> Unit,
        /** Says it again with an installed voice, when an online one could not be reached. */
        val retry: (() -> Unit)?,
    )

    private val callbacks = ConcurrentHashMap<String, Utterance>()
    private var counter = 0
    private var pending: (() -> Unit)? = null
    private var currentVoice: String? = null
    /** The reader's choice per language. */
    private val chosen = mutableMapOf<String, String>()
    private var released = false

    override var isReady by mutableStateOf(false)
        private set

    private val tts: TextToSpeech = TextToSpeech(context) { status ->
        main.post {
            if (released) return@post
            isReady = status == TextToSpeech.SUCCESS
            pending?.takeIf { isReady }?.invoke()
            pending = null
        }
    }

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) = Unit
            override fun onDone(utteranceId: String) = finish(utteranceId)

            // Called as each word starts, with offsets into the spoken substring.
            override fun onRangeStart(utteranceId: String, start: Int, end: Int, frame: Int) {
                val utterance = callbacks[utteranceId] ?: return
                main.post {
                    if (callbacks[utteranceId] === utterance) utterance.onProgress(utterance.base + start)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String) = fail(utteranceId)
            override fun onError(utteranceId: String, errorCode: Int) = fail(utteranceId)
        })
    }

    private fun finish(utteranceId: String) {
        callbacks.remove(utteranceId)?.let { main.post(it.onDone) }
    }

    private fun fail(utteranceId: String) {
        val utterance = callbacks.remove(utteranceId) ?: return
        main.post(utterance.retry ?: utterance.onDone)
    }

    private fun installedVoices(language: String): List<Voice> =
        runCatching { tts.voices }.getOrNull().orEmpty()
            .filter { it.locale.language == Locale.forLanguageTag(SpeechVoices.localeFor(language)).language }
            .filterNot { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in it.features.orEmpty() }

    override fun chooseVoice(language: String, voiceId: String?) {
        if (voiceId == null) chosen.remove(language) else chosen[language] = voiceId
    }

    override fun voices(language: String, displayLanguage: String): List<SpeechVoice> {
        if (!isReady) return emptyList()
        val home = Locale.forLanguageTag(SpeechVoices.localeFor(language)).country
        return installedVoices(language)
            // "en-US-language" is only another name for the region's default voice.
            .filterNot { it.name.endsWith("-language") }
            .groupBy { it.locale.country }
            .toList()
            .sortedWith(compareByDescending<Pair<String, List<Voice>>> { it.first == home }.thenBy { it.first })
            .flatMap { (_, voices) ->
                // The same speaker comes in an installed and an online version; both keep one number.
                val speakers = voices.map(::speaker).distinct().sorted()
                voices.sortedWith(compareBy<Voice> { speakers.indexOf(speaker(it)) }.thenBy { it.isNetworkConnectionRequired })
                    .map {
                        SpeechVoice(
                            id = it.name,
                            name = null,
                            region = it.locale.getDisplayCountry(Locale.forLanguageTag(displayLanguage)),
                            natural = it.isNetworkConnectionRequired || it.quality > Voice.QUALITY_HIGH,
                            online = it.isNetworkConnectionRequired,
                            number = speakers.indexOf(speaker(it)) + 1,
                        )
                    }
            }
    }

    private fun speaker(voice: Voice) = voice.name.removeSuffix("-local").removeSuffix("-network")

    /** The best installed voice with the language's own accent (language and country both match). */
    private fun bestVoice(tag: String): Voice? {
        val want = Locale.forLanguageTag(tag)
        return runCatching { tts.voices }.getOrNull().orEmpty()
            .filter { it.locale.language == want.language && it.locale.country == want.country }
            .filterNot { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in it.features.orEmpty() }
            .sortedWith(compareBy<Voice> { it.isNetworkConnectionRequired }.thenByDescending { it.quality })
            .firstOrNull()
    }

    override fun hasVoice(language: String): Boolean {
        if (!isReady) return true
        val tag = SpeechVoices.localeFor(language)
        return bestVoice(tag) != null ||
            tts.isLanguageAvailable(Locale.forLanguageTag(tag)) >= TextToSpeech.LANG_AVAILABLE
    }

    override fun speak(
        text: String,
        language: String,
        rate: Float,
        startAt: Int,
        onProgress: (Int) -> Unit,
        onDone: () -> Unit,
    ) = speak(text, language, rate, startAt, onProgress, onDone, useChosen = true)

    private fun speak(
        text: String,
        language: String,
        rate: Float,
        startAt: Int,
        onProgress: (Int) -> Unit,
        onDone: () -> Unit,
        useChosen: Boolean,
    ) {
        if (released) return
        if (!isReady) {
            pending = { speak(text, language, rate, startAt, onProgress, onDone) }
            return
        }
        val tag = SpeechVoices.localeFor(language)
        val wanted = chosen[language].takeIf { useChosen }
        val voiceKey = "$tag/$wanted"
        if (voiceKey != currentVoice) {
            val voice = wanted?.let { id -> installedVoices(language).find { it.name == id } } ?: bestVoice(tag)
            if (voice != null) tts.voice = voice else tts.language = Locale.forLanguageTag(tag)
            currentVoice = voiceKey
        }
        tts.setSpeechRate(rate * PRAYER_PACE)
        callbacks.clear()
        val from = startAt.coerceIn(0, text.length)
        val id = "prayer-${++counter}"
        callbacks[id] = Utterance(from, onProgress, onDone,
            retry = if (wanted == null) null else ({ speak(text, language, rate, startAt, onProgress, onDone, useChosen = false) }))
        tts.speak(text.substring(from), TextToSpeech.QUEUE_FLUSH, null, id)
    }

    override fun stop() {
        pending = null
        callbacks.clear()
        if (isReady) tts.stop()
    }

    override val canInstallVoices: Boolean = true

    override fun openVoiceInstall() {
        val install = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val settings = Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(install)
        } catch (_: ActivityNotFoundException) {
            runCatching { context.startActivity(settings) }
        }
    }

    override fun release() {
        released = true
        stop()
        tts.shutdown()
    }
}

/** Plays a recorded part straight out of the pack file (MediaPlayer takes a byte range). */
private class AndroidSegmentPlayer : SegmentPlayer {
    private val main = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var token = 0

    override fun play(
        segment: AudioSegment,
        rate: Float,
        startFraction: Float,
        onProgress: (Float) -> Unit,
        onDone: () -> Unit,
    ) {
        stop()
        val mine = ++token
        val finish = { main.post { if (mine == token) { stop(); onDone() } } }
        val mp = MediaPlayer()
        player = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            FileInputStream(segment.path).use { mp.setDataSource(it.fd, segment.offset, segment.length) }
            mp.setOnCompletionListener { finish() }
            mp.setOnErrorListener { _, _, _ -> finish(); true }
            mp.prepare()
            val duration = mp.duration.coerceAtLeast(1)
            if (startFraction > 0f) mp.seekTo((duration * startFraction).toInt())
            mp.playbackParams = mp.playbackParams.setSpeed(rate)
            mp.start()
            // MediaPlayer has no position callback, so poll it a few times a second.
            val tick = object : Runnable {
                override fun run() {
                    if (mine != token || player !== mp) return
                    runCatching { onProgress(mp.currentPosition.toFloat() / duration) }
                    main.postDelayed(this, 200)
                }
            }
            main.postDelayed(tick, 200)
        } catch (e: Exception) {
            finish()
        }
    }

    override fun stop() {
        token++
        player?.let { runCatching { it.stop() }; it.release() }
        player = null
    }

    override fun release() = stop()
}
