package com.marcosmay.dieartikel

import android.content.Context
import org.json.JSONArray

// O "molde" de cada palavra
data class Palavra(
    val alemao: String,
    val artigo: String,
    val traducao: String,
    val categoria: String,
    val plural: String = ""   // vazio = a palavra não tem plural
)

// O banco começa vazio e é preenchido quando o app abre
var listaDePalavras: List<Palavra> = emptyList()

fun carregarPalavras(context: Context): List<Palavra> {
    val texto = context.assets.open("palavras.json").bufferedReader().use { it.readText() }
    val json = JSONArray(texto)
    return List(json.length()) { i ->
        val item = json.getJSONObject(i)
        Palavra(
            alemao = item.getString("de"),
            artigo = item.getString("artigo"),
            traducao = item.getString("pt"),
            categoria = item.getString("categoria"),
            plural = item.optString("plural", "")   // optString: se não tiver, usa ""
        )
    }
}

// Texto pronto do plural, para mostrar nas telas
fun textoDoPlural(palavra: Palavra): String =
    if (palavra.plural.isBlank()) "sem plural" else "plural: die ${palavra.plural}"