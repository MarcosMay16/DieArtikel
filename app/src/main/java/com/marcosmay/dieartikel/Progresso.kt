package com.marcosmay.dieartikel

import android.content.Context
import androidx.core.content.edit
import kotlin.math.pow
import kotlin.random.Random

class Progresso(context: Context) {

    // O "caderninho" do app, salvo no celular
    private val prefs = context.getSharedPreferences("progresso", Context.MODE_PRIVATE)

    // Quantos "papeizinhos" a palavra tem no saquinho (começa com 1)
    fun peso(palavra: Palavra): Int = prefs.getInt(palavra.alemao, 1)

    // Depois de cada resposta, atualiza os papeizinhos
    fun registrarResposta(palavra: Palavra, acertou: Boolean) {
        val atual = peso(palavra)
        val novo = if (acertou) {
            maxOf(1, atual - 1)   // acertou: perde 1 (mínimo 1)
        } else {
            minOf(7, atual + 2)   // errou: ganha 2 (máximo 7)
        }
        prefs.edit { putInt(palavra.alemao, novo) }
    }

    // Sorteia as palavras da sessão, dando mais chance às de peso maior
    fun sortear(palavras: List<Palavra>, quantidade: Int): List<Palavra> {
        return palavras
            .sortedByDescending { Random.nextDouble().pow(1.0 / peso(it)) }
            .take(quantidade)
            .shuffled()   // mistura, para as difíceis não virem todas no começo
    }
}

