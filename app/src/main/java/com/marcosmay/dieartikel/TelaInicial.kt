package com.marcosmay.dieartikel

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Botão arredondado que fica marcado ou desmarcado (categorias e quantidade)
@Composable
fun Pilula(
    texto: String,
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    corSelecionada: Color = Marinho,
    textoSelecionado: Color = Branco
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selecionado) corSelecionada else Branco,
            contentColor = if (selecionado) textoSelecionado else TextoMedio,
            disabledContainerColor = Trilho,
            disabledContentColor = Color(0xFFA3ACC2)
        ),
        border = if (selecionado || !habilitado) null else BorderStroke(1.dp, Borda),
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) {
        Text(
            text = texto,
            fontSize = 15.sp,
            fontWeight = if (selecionado) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaInicial(
    aoComecar: (palavras: List<Palavra>, quantidade: Int) -> Unit,
    aoPesquisar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todasCategorias = remember { listaDePalavras.map { it.categoria }.distinct().sorted() }
    val quantidades = listOf(10, 20, 30, 40, 50)

    var categoriasEscolhidas by remember { mutableStateOf(setOf<String>()) }
    var quantidadeEscolhida by remember { mutableIntStateOf(10) }

    val disponiveis = if (categoriasEscolhidas.isEmpty()) {
        listaDePalavras
    } else {
        listaDePalavras.filter { it.categoria in categoriasEscolhidas }
    }
    val total = disponiveis.size

    val quantidadeFinal = when {
        total < quantidades.first() -> total
        quantidadeEscolhida <= total -> quantidadeEscolhida
        else -> quantidades.last { it <= total }
    }

    // Animação: o Dieter balança de um lado para o outro
    val balanco = rememberInfiniteTransition(label = "balanco")
    val angulo by balanco.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "angulo"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Nome do app + botão de pesquisa
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildAnnotatedString {
                    append("Die")
                    withStyle(SpanStyle(color = Marinho)) { append("Artikel") }
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Tinta
            )
            Pilula(texto = "🔍 Pesquisar", selecionado = false, onClick = aoPesquisar)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Dieter acenando + balão de fala
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.dieter_acenando),
                contentDescription = "Dieter, o mascote, acenando",
                modifier = Modifier
                    .size(width = 110.dp, height = 116.dp)
                    .graphicsLayer {
                        rotationZ = angulo
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(18.dp))
                    .background(Branco, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text("Hallo! Bereit?", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Tinta)
                Text("Vamos treinar der, die, das comigo?", fontSize = 14.sp, color = TextoSuave)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Categorias", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Tinta)
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Pilula(
                texto = "Todas",
                selecionado = categoriasEscolhidas.isEmpty(),
                onClick = { categoriasEscolhidas = emptySet() }
            )
            todasCategorias.forEach { categoria ->
                Pilula(
                    texto = categoria.replaceFirstChar { it.uppercase() },
                    selecionado = categoria in categoriasEscolhidas,
                    onClick = {
                        categoriasEscolhidas = if (categoria in categoriasEscolhidas) {
                            categoriasEscolhidas - categoria
                        } else {
                            categoriasEscolhidas + categoria
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Quantas palavras?", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Tinta)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quantidades.forEach { qtd ->
                Pilula(
                    texto = "$qtd",
                    selecionado = qtd == quantidadeFinal,
                    onClick = { quantidadeEscolhida = qtd },
                    modifier = Modifier.weight(1f),
                    habilitado = qtd <= total,
                    corSelecionada = Amarelo,
                    textoSelecionado = Tinta
                )
            }
        }

        if (total < quantidades.last()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (total < quantidades.first())
                    "ⓘ Esta seleção tem só $total palavras: a sessão vai ter $total."
                else
                    "ⓘ Esta seleção tem $total palavras.",
                fontSize = 14.sp,
                color = TextoSuave
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { aoComecar(disponiveis, quantidadeFinal) },
            enabled = total > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Marinho, contentColor = Branco)
        ) {
            Text("Começar", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}