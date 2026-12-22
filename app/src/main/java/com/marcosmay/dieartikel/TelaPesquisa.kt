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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.Normalizer

fun normalizar(texto: String): String {
    val alemao = texto.lowercase().trim()
        .replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
    return Normalizer.normalize(alemao, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
}

fun pesquisar(busca: String): List<Palavra> {
    var termo = normalizar(busca)
    listOf("der ", "die ", "das ").forEach { artigo ->
        if (termo.startsWith(artigo)) termo = termo.removePrefix(artigo)
    }
    if (termo.isBlank()) return emptyList()

    return listaDePalavras
        .filter { normalizar(it.alemao).contains(termo) || normalizar(it.traducao).contains(termo) }
        .sortedWith(compareBy({ !normalizar(it.alemao).startsWith(termo) }, { it.alemao }))
}

@Composable
fun TelaPesquisa(
    aoVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { aoVoltar() }

    val falador = lembrarFalador()
    var busca by remember { mutableStateOf("") }
    val resultados = remember(busca) { pesquisar(busca) }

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

            resultados.isEmpty() -> Text(
                "Nenhuma palavra encontrada para \"$busca\".",
                fontSize = 15.sp,
                color = TextoSuave
            )

            else -> {
                Text("${resultados.size} resultado(s)", fontSize = 14.sp, color = TextoSuave)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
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