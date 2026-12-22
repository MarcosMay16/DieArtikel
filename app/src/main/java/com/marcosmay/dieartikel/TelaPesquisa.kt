package com.marcosmay.dieartikel

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.Normalizer

// ---------- Busca ----------

fun normalizar(texto: String): String {
    val alemao = texto.lowercase().trim()
        .replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
    return Normalizer.normalize(alemao, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
}

// Tira "der ", "die " ou "das " do começo do que foi digitado
fun tirarArtigo(texto: String): String {
    var resultado = texto.trim()
    listOf("der ", "die ", "das ").forEach { artigo ->
        if (resultado.lowercase().startsWith(artigo)) resultado = resultado.substring(artigo.length)
    }
    return resultado.trim()
}

fun pesquisar(busca: String): List<Palavra> {
    val termo = normalizar(tirarArtigo(busca))
    if (termo.isBlank()) return emptyList()

    return listaDePalavras
        .filter { normalizar(it.alemao).contains(termo) || normalizar(it.traducao).contains(termo) }
        .sortedWith(compareBy({ !normalizar(it.alemao).startsWith(termo) }, { it.alemao }))
}

// ---------- Palpite do Dieter ----------

// O palpite: a palavra, o artigo provável e o motivo
data class Palpite(val palavra: String, val artigo: String, val motivo: String)

// Terminações que quase sempre têm o mesmo artigo
// (como fica normalizado, como mostrar, artigo)
private val regrasDeTerminacao = listOf(
    Triple("ung", "-ung", "die"),
    Triple("heit", "-heit", "die"),
    Triple("keit", "-keit", "die"),
    Triple("schaft", "-schaft", "die"),
    Triple("ion", "-ion", "die"),
    Triple("taet", "-tät", "die"),
    Triple("chen", "-chen", "das"),
    Triple("lein", "-lein", "das"),
    Triple("ling", "-ling", "der"),
    Triple("ismus", "-ismus", "der")
)

fun adivinharArtigo(busca: String): Palpite? {
    val original = tirarArtigo(busca)
    val termo = normalizar(original)

    // Muito curta, ou a palavra já existe no banco: não precisa adivinhar
    if (termo.length < 4) return null
    if (listaDePalavras.any { normalizar(it.alemao) == termo }) return null

    val nome = original.replaceFirstChar { it.uppercase() }

    // 1) Palavra composta: procura a MAIOR palavra conhecida que fica no final
    //    (a parte conhecida precisa ter 4+ letras e sobrar 3+ letras na frente)
    val base = listaDePalavras
        .filter {
            val n = normalizar(it.alemao)
            n.length >= 4 && termo.length >= n.length + 3 && termo.endsWith(n)
        }
        .maxByOrNull { it.alemao.length }

    if (base != null) {
        return Palpite(
            palavra = nome,
            artigo = base.artigo,
            motivo = "Termina em ${base.alemao} (${base.artigo} ${base.alemao}). " +
                    "Em palavras compostas, o artigo é sempre o da última parte."
        )
    }

    // 2) Terminação conhecida
    val regra = regrasDeTerminacao.firstOrNull { termo.endsWith(it.first) }
    if (regra != null) {
        return Palpite(
            palavra = nome,
            artigo = regra.third,
            motivo = "Palavras terminadas em ${regra.second} costumam ser ${regra.third}."
        )
    }

    return null
}

// ---------- Tela ----------

@Composable
fun TelaPesquisa(
    aoVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { aoVoltar() }

    val falador = lembrarFalador()
    var busca by remember { mutableStateOf("") }
    val resultados = remember(busca) { pesquisar(busca) }
    val palpite = remember(busca) { adivinharArtigo(busca) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        TextButton(onClick = aoVoltar, contentPadding = PaddingValues(0.dp)) {
            Text("← Voltar", color = Marinho, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Text("Pesquisar palavra", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Tinta)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ex.: Auto ou carro") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Marinho,
                unfocusedBorderColor = Borda,
                focusedContainerColor = Branco,
                unfocusedContainerColor = Branco,
                cursorColor = Marinho
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            busca.isBlank() -> Text(
                "Digite em alemão ou em português para ver o artigo e a tradução de qualquer uma das ${listaDePalavras.size} palavras.",
                fontSize = 15.sp,
                color = TextoSuave
            )

            resultados.isEmpty() && palpite == null -> Text(
                "Nenhuma palavra encontrada para \"$busca\".",
                fontSize = 15.sp,
                color = TextoSuave
            )

            else -> {
                if (resultados.isNotEmpty()) {
                    Text("${resultados.size} resultado(s)", fontSize = 14.sp, color = TextoSuave)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    // O palpite aparece primeiro, quando existir
                    if (palpite != null) {
                        item(key = "palpite") {
                            CartaoPalpite(
                                palpite = palpite,
                                aoOuvir = { falador.falar("${palpite.artigo} ${palpite.palavra}") }
                            )
                        }
                    }
                    items(resultados, key = { it.alemao }) { palavra ->
                        CartaoResultado(
                            palavra = palavra,
                            aoOuvir = { falador.falar("${palavra.artigo} ${palavra.alemao}") }
                        )
                    }
                }
            }
        }
    }
}

// ---------- Cartões ----------

// Cartão amarelinho com o palpite do Dieter
@Composable
fun CartaoPalpite(palpite: Palpite, aoOuvir: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF4D6), RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("🐶 Palpite do Dieter", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoMedio)
            Text(
                text = buildAnnotatedString {
                    append("Provavelmente ")
                    withStyle(SpanStyle(color = Marinho, fontWeight = FontWeight.ExtraBold)) {
                        append(palpite.artigo + " ")
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(palpite.palavra)
                    }
                },
                fontSize = 19.sp,
                color = Tinta
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(palpite.motivo, fontSize = 14.sp, color = TextoSuave)
        }
        TextButton(onClick = aoOuvir) {
            Text("🔊", fontSize = 22.sp)
        }
    }
}

@Composable
fun CartaoResultado(palavra: Palavra, aoOuvir: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Branco, RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Marinho, fontWeight = FontWeight.ExtraBold)) {
                        append(palavra.artigo + " ")
                    }
                    append(palavra.alemao)
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Tinta
            )
            Text(palavra.traducao, fontSize = 15.sp, color = TextoMedio)
            Text(textoDoPlural(palavra), fontSize = 14.sp, color = TextoSuave)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = palavra.categoria.replaceFirstChar { it.uppercase() },
                fontSize = 12.sp,
                color = TextoSuave,
                modifier = Modifier
                    .background(Trilho, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            )
        }
        TextButton(onClick = aoOuvir) {
            Text("🔊", fontSize = 22.sp)
        }
    }
}