package com.marcosmay.dieartikel

import android.content.Context
import org.json.JSONArray

// O "molde" de cada palavra
data class Palavra(
    val alemao: String,
    val artigo: String,
    val traducao: String,
    val categoria: String
)

// O banco começa vazio e é preenchido quando o app abre
var listaDePalavras: List<Palavra> = emptyList()

// Lê o arquivo palavras.json da pasta assets e transforma em fichas
fun carregarPalavras(context: Context): List<Palavra> {
    val texto = context.assets.open("palavras.json").bufferedReader().use { it.readText() }
    val json = JSONArray(texto)
    return List(json.length()) { i ->
        val item = json.getJSONObject(i)
        Palavra(
            alemao = item.getString("de"),
            artigo = item.getString("artigo"),
            traducao = item.getString("pt"),
            categoria = item.getString("categoria")
        )
    }
}