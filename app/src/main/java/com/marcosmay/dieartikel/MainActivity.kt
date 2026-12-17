package com.marcosmay.dieartikel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcosmay.dieartikel.ui.theme.DieArtikelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        listaDePalavras = carregarPalavras(this)   // carrega o banco
        setContent {
            DieArtikelTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DieArtikelApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

enum class Tela { INICIO, QUIZ, FINAL }

@Composable
fun DieArtikelApp(modifier: Modifier = Modifier) {
    // Abre o caderninho de progresso uma vez
    val context = LocalContext.current
    val progresso = remember { Progresso(context) }

    var tela by remember { mutableStateOf(Tela.INICIO) }

    var palavrasDaSessao by remember { mutableStateOf(listOf<Palavra>()) }
    var quantidade by remember { mutableIntStateOf(10) }
    var acertosFinal by remember { mutableIntStateOf(0) }
    var totalFinal by remember { mutableIntStateOf(0) }
    var rodada by remember { mutableIntStateOf(0) }

    when (tela) {
        Tela.INICIO -> TelaInicial(
            aoComecar = { palavras, qtd ->
                palavrasDaSessao = palavras
                quantidade = qtd
                rodada++
                tela = Tela.QUIZ
            },
            modifier = modifier
        )

        Tela.QUIZ -> key(rodada) {
            TelaQuiz(
                palavrasDisponiveis = palavrasDaSessao,
                quantidade = quantidade,
                progresso = progresso,
                aoTerminar = { acertos, total ->
                    acertosFinal = acertos
                    totalFinal = total
                    tela = Tela.FINAL
                },
                modifier = modifier
            )
        }

        Tela.FINAL -> TelaFinal(
            acertos = acertosFinal,
            total = totalFinal,
            aoJogarDeNovo = {
                rodada++
                tela = Tela.QUIZ
            },
            aoVoltarInicio = { tela = Tela.INICIO },
            modifier = modifier
        )
    }
}

@Composable
fun TelaQuiz(
    palavrasDisponiveis: List<Palavra>,
    quantidade: Int,
    progresso: Progresso,
    aoTerminar: (acertos: Int, total: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Sorteio inteligente: as erradas têm mais chance
    val palavras = remember { progresso.sortear(palavrasDisponiveis, quantidade) }

    var indice by remember { mutableIntStateOf(0) }
    var acertos by remember { mutableIntStateOf(0) }
    var respostaEscolhida by remember { mutableStateOf<String?>(null) }
    var mostrarTraducao by remember { mutableStateOf(false) }

    val palavraAtual = palavras[indice]
    val respondeu = respostaEscolhida != null
    val ultima = indice == palavras.size - 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Palavra ${indice + 1} de ${palavras.size}",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (respondeu) "${palavraAtual.artigo} ${palavraAtual.alemao}" else palavraAtual.alemao,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )

        TextButton(onClick = { mostrarTraducao = !mostrarTraducao }) {
            Text(if (mostrarTraducao) "▲ esconder tradução" else "▼ ver tradução")
        }
        if (mostrarTraducao) {
            Text(text = palavraAtual.traducao, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("der", "die", "das").forEach { artigo ->
                val cor = when {
                    !respondeu -> MaterialTheme.colorScheme.primary
                    artigo == palavraAtual.artigo -> Color(0xFF2E7D32)   // verde
                    artigo == respostaEscolhida -> Color(0xFFC62828)     // vermelho
                    else -> Color.Gray
                }
                Button(
                    onClick = {
                        if (!respondeu) {
                            respostaEscolhida = artigo
                            val acertou = artigo == palavraAtual.artigo
                            if (acertou) acertos++
                            progresso.registrarResposta(palavraAtual, acertou)   // anota no caderninho
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = cor)
                ) {
                    Text(artigo, fontSize = 20.sp)
                }
            }
        }

        if (respondeu) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = if (respostaEscolhida == palavraAtual.artigo)
                    "Richtig! ✅"
                else
                    "Falsch ❌ — o certo é \"${palavraAtual.artigo}\"",
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                if (ultima) {
                    aoTerminar(acertos, palavras.size)
                } else {
                    respostaEscolhida = null
                    mostrarTraducao = false
                    indice++
                }
            }) {
                Text(if (ultima) "Ver resultado" else "Próxima →")
            }
        }
    }
}