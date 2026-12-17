package com.marcosmay.dieartikel

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TelaInicial(
    aoComecar: (palavras: List<Palavra>, quantidade: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Pega as categorias que existem no banco, sem repetir
    val todasCategorias = remember { listaDePalavras.map { it.categoria }.distinct().sorted() }
    val quantidades = listOf(10, 20, 30, 40, 50)

    // Conjunto vazio = "Todas"
    var categoriasEscolhidas by remember { mutableStateOf(setOf<String>()) }
    var quantidadeEscolhida by remember { mutableIntStateOf(10) }

    // Palavras que entram no sorteio, conforme as categorias marcadas
    val disponiveis = if (categoriasEscolhidas.isEmpty()) {
        listaDePalavras
    } else {
        listaDePalavras.filter { it.categoria in categoriasEscolhidas }
    }
    val total = disponiveis.size

    // Se a quantidade escolhida não cabe, usa a maior que cabe
    val quantidadeFinal = when {
        total < quantidades.first() -> total
        quantidadeEscolhida <= total -> quantidadeEscolhida
        else -> quantidades.last { it <= total }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "DieArtikel", fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Text(text = "Treine der, die, das", fontSize = 18.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(32.dp))

        // Categorias
        Text(text = "Categorias", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            FilterChip(
                selected = categoriasEscolhidas.isEmpty(),
                onClick = { categoriasEscolhidas = emptySet() },
                label = { Text("Todas") }
            )
            todasCategorias.forEach { categoria ->
                FilterChip(
                    selected = categoria in categoriasEscolhidas,
                    onClick = {
                        categoriasEscolhidas = if (categoria in categoriasEscolhidas) {
                            categoriasEscolhidas - categoria   // desmarca
                        } else {
                            categoriasEscolhidas + categoria   // marca
                        }
                    },
                    label = { Text(categoria.replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Quantidade
        Text(text = "Quantas palavras?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quantidades.forEach { qtd ->
                FilterChip(
                    selected = qtd == quantidadeFinal,
                    onClick = { quantidadeEscolhida = qtd },
                    label = { Text("$qtd") },
                    enabled = qtd <= total   // fica cinza se não tiver palavras suficientes
                )
            }
        }

        // Aviso quando a seleção tem poucas palavras
        if (total < quantidades.last()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (total < quantidades.first())
                    "ⓘ Esta seleção tem só $total palavras: a sessão vai ter $total."
                else
                    "ⓘ Esta seleção tem $total palavras.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { aoComecar(disponiveis, quantidadeFinal) },
            enabled = total > 0
        ) {
            Text("Começar", fontSize = 20.sp)
        }
    }
}

