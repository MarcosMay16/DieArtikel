package com.marcosmay.dieartikel

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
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
        porcentagem >= 90 -> "Ausgezeichnet!" to "Você está dominando os artigos!"
        porcentagem >= 70 -> "Sehr gut!" to "Mais um pouco e você chega lá."
        porcentagem >= 50 -> "Gut gemacht!" to "Bom começo! Repita para fixar."
        else -> "Weiter so!" to "Ninguém nasce sabendo der, die, das. Bora de novo?"
    }

    // Qual desenho do Dieter aparece, conforme o resultado
    val desenhoDieter = when {
        porcentagem >= 90 -> R.drawable.dieter_comemorando
        porcentagem >= 50 -> R.drawable.dieter_feliz
        else -> R.drawable.dieter_ops
    }

    // Animação: o Dieter dá pulinhos (mais altos quando comemora)
    val alturaPulo = if (porcentagem >= 90) 18f else 6f
    val pulo = rememberInfiniteTransition(label = "pulo")
    val deslocamento by pulo.animateFloat(
        initialValue = 0f,
        targetValue = -alturaPulo,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "deslocamento"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Image(
            painter = painterResource(id = desenhoDieter),
            contentDescription = "Dieter reagindo ao resultado",
            modifier = Modifier
                .size(width = 160.dp, height = 168.dp)
                .graphicsLayer { translationY = deslocamento * density }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Círculo de porcentagem
        Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val grossura = 14.dp.toPx()
                val meio = grossura / 2
                val tamanho = Size(size.width - grossura, size.height - grossura)
                drawArc(
                    color = Trilho, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                    topLeft = Offset(meio, meio), size = tamanho,
                    style = Stroke(width = grossura)
                )
                drawArc(
                    color = Amarelo, startAngle = -90f, sweepAngle = 360f * porcentagem / 100f,
                    useCenter = false, topLeft = Offset(meio, meio), size = tamanho,
                    style = Stroke(width = grossura, cap = StrokeCap.Round)
                )
            }
            Text(text = "$porcentagem%", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Marinho)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = titulo, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Tinta)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "$acertos de $total acertos", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextoSuave)
        Spacer(modifier = Modifier.height(14.dp))
        Text(text = mensagem, fontSize = 18.sp, color = TextoMedio, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = aoJogarDeNovo,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Marinho, contentColor = Branco)
        ) {
            Text("Jogar de novo", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = aoVoltarInicio,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, Marinho),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Marinho)
        ) {
            Text("Voltar ao início", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}