package com.marcosmay.dieartikel

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

// Usa a voz do próprio Android para falar em alemão (funciona sem internet)
class Falador(context: Context) : TextToSpeech.OnInitListener {

    private var pronto = false
    private val tts = TextToSpeech(context.applicationContext, this)

    // O Android avisa aqui quando a voz terminou de carregar
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val resultado = tts.setLanguage(Locale.GERMAN)
            pronto = resultado != TextToSpeech.LANG_MISSING_DATA &&
                    resultado != TextToSpeech.LANG_NOT_SUPPORTED
            tts.setSpeechRate(0.9f)   // um pouquinho mais devagar, para aprender
        }
    }

    fun falar(texto: String) {
        if (pronto) {
            tts.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "dieartikel")
        }
    }

    fun desligar() {
        tts.stop()
        tts.shutdown()
    }
}

// Cria um Falador para a tela e desliga ele quando a tela fecha
@Composable
fun lembrarFalador(): Falador {
    val context = LocalContext.current
    val falador = remember { Falador(context) }
    DisposableEffect(Unit) {
        onDispose { falador.desligar() }
    }
    return falador
}

