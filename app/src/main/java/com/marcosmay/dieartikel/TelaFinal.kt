package com.marcosmay.dieartikel

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TelaFinal(
    acertos: Int,
    total: Int,
    aoJogarDeNovo: () -> Unit,
    aoVoltarInicio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val porcentagem = acertos * 100 / total

    val (titulo, mensagem) = when {
        porcentagem >= 90 -> "Ausgezeichnet! 🏆" to "Você está dominando os artigos!"
        porcentagem >= 70 -> "Sehr gut! 👏" to "Mais um pouco e você chega lá."
        porcentagem >= 50 -> "Gut gemacht! 💪" to "Bom começo! Repita para fixar."
        else -> "Weiter so! 🌱" to "Ninguém nasce sabendo der, die, das. Bora de novo?"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = titulo, fontSize = 32.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "$porcentagem%",
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = "$acertos de $total acertos", fontSize = 18.sp)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = mensagem, fontSize = 18.sp, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = aoJogarDeNovo) {
            Text("Jogar de novo", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = aoVoltarInicio) {
            Text("Voltar ao início", fontSize = 18.sp)
        }
    }
}