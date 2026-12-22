package com.marcosmay.dieartikel

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Composable
fun PalavraDoQuiz(palavra: Palavra, respondeu: Boolean) {
    val falador = lembrarFalador()

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val escalaDoCelular = LocalDensity.current.fontScale
        val tamanhoQueCabe = maxWidth.value / (palavra.alemao.length * 0.64f) / escalaDoCelular
        val tamanho = minOf(44f, tamanhoQueCabe)

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (respondeu) palavra.artigo else " ",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Verde
            )
            Text(
                text = palavra.alemao,
                fontSize = tamanho.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Tinta,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
            if (respondeu) {
                // Plural, embaixo da palavra
                Text(
                    text = textoDoPlural(palavra),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoSuave
                )
                TextButton(onClick = { falador.falar("${palavra.artigo} ${palavra.alemao}") }) {
                    Text("🔊 ouvir", color = Marinho, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}