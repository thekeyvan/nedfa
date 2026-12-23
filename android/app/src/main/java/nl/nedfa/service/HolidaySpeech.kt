package nl.nedfa.service

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Uses Nedfa's recorded audio when present, otherwise an installed Dutch offline voice. */
object HolidaySpeech {
    private var engine: TextToSpeech? = null
    private var generation = 0
    private var ready = false
    private var initialized = false
    private var pending: String? = null
    var notice by mutableStateOf<String?>(null); private set

    fun open(context: Context) {
        if (engine != null) return
        val current = ++generation
        initialized = false
        ready = false
        engine = TextToSpeech(context.applicationContext) { status ->
            Handler(Looper.getMainLooper()).post {
                if (current != generation) return@post
                initialized = true
                val speech = engine ?: return@post
                if (status == TextToSpeech.SUCCESS) {
                    val voice = runCatching {
                        speech.voices.orEmpty()
                            .filter { it.locale.language == "nl" && !it.isNetworkConnectionRequired }
                            .maxByOrNull { (if (it.locale.country == "NL") 1000 else 0) + it.quality }
                    }.getOrNull()
                    if (voice != null) {
                        ready = speech.setVoice(voice) == TextToSpeech.SUCCESS
                        if (ready) speech.setSpeechRate(0.87f)
                    }
                }
                pending?.let { text -> pending = null; say(text) }
            }
        }
    }

    fun play(text: String) {
        stop()
        notice = null
        if (Audio.has(text)) {
            Audio.play(text)
        } else if (!initialized && engine != null) {
            pending = text
        } else {
            say(text)
        }
    }

    private fun say(text: String) {
        if (!ready || engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "holiday") != TextToSpeech.SUCCESS) {
            notice = "Geen Nederlandse spraakstem beschikbaar. Je kunt Nederlands toevoegen bij de spraakinstellingen van je telefoon."
        }
    }

    fun stop() {
        pending = null
        Audio.stop()
        engine?.stop()
    }

    fun close() {
        stop()
        generation++
        engine?.shutdown()
        engine = null
        initialized = false
        ready = false
        notice = null
    }
}
