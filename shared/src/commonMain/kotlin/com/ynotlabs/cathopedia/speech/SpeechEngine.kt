package com.ynotlabs.cathopedia.speech

import androidx.compose.runtime.Composable

/**
 * The device's own text-to-speech, one utterance at a time. Android wraps
 * TextToSpeech and iOS wraps AVSpeechSynthesizer. Both pick the voice through
 * [SpeechVoices], so each language is read with its own accent.
 */
interface SpeechEngine {
    /** False while the platform engine is still starting (Android binds a service). */
    val isReady: Boolean

    /** Whether this device has a voice for [language]. */
    fun hasVoice(language: String): Boolean

    /**
     * Reads [text] aloud from character [startAt], replacing anything already being
     * read. [rate] is a multiplier on the app's prayer pace (1 = normal).
     * [onProgress] reports the character offset in [text] being spoken, so a pause
     * can resume there. Both callbacks run on the main thread and never after [stop];
     * [onDone] runs when the text finishes.
     */
    fun speak(
        text: String,
        language: String,
        rate: Float,
        startAt: Int,
        onProgress: (Int) -> Unit,
        onDone: () -> Unit,
    )

    fun stop()

    /**
     * The voices installed for [language], most natural first, in every accent the device has.
     * [displayLanguage] is the app's language, for naming the accents.
     */
    fun voices(language: String, displayLanguage: String): List<SpeechVoice> = emptyList()

    /** Reads [language] with this voice from now on; null, or one since removed, means the best there is. */
    fun chooseVoice(language: String, voiceId: String?) = Unit

    /** True where the app can send the user to install a missing voice (Android). */
    val canInstallVoices: Boolean

    fun openVoiceInstall()

    fun release()
}

/** One voice the reader can pick. */
data class SpeechVoice(
    val id: String,
    /** The voice's own name ("Daniel"); null on Android, whose voices only have codes, so they are numbered. */
    val name: String?,
    /** Its accent as a country, "United Kingdom". */
    val region: String,
    /** A higher-quality, human-sounding voice rather than the basic one. */
    val natural: Boolean,
    /** Spoken by the engine's server, so it needs a connection. */
    val online: Boolean = false,
    /** Tells unnamed voices of one region apart. */
    val number: Int = 0,
)

/** The platform engine, alive while the calling composable is. */
@Composable
expect fun rememberSpeechEngine(): SpeechEngine

object SpeechVoices {
    /** Where the reader's voice for [language] is remembered. */
    fun preferenceKey(language: String): String = "prayer_voice_${language.lowercase()}"

    /**
     * The voice locale for each content language, chosen for the accent of the
     * texts the app ships: Brazilian Portuguese (the pt prayers are the texts in use
     * in Brazil), Spanish from Spain (the es prayers follow the Spanish Compendium),
     * Tamil from India. Latin has no voice on any platform, so it is read by an
     * Italian voice, which is close to the Church's (ecclesiastical) pronunciation.
     */
    fun localeFor(language: String): String = when (language.lowercase()) {
        "en" -> "en-US"
        "la", "it" -> "it-IT"
        "fr" -> "fr-FR"
        "es" -> "es-ES"
        "pt" -> "pt-BR"
        "de" -> "de-DE"
        "nl" -> "nl-NL"
        "pl" -> "pl-PL"
        "ta" -> "ta-IN"
        else -> language
    }
}
