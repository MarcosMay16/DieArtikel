package com.marcosmay.dieartikel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcosmay.dieartikel.ui.theme.DieArtikelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        listaDePalavras = carregarPalavras(this)
        setContent {
            // Sempre o tema claro, sem as cores automáticas do papel de parede
            DieArtikelTheme(darkTheme = false, dynamicColor = false) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Fundo
                ) { innerPadding ->
                    DieArtikelApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

enum class Tela { INICIO, QUIZ, FINAL }

@Composable
fun DieArtikelApp(modifier: Modifier = Modifier) {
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
    val palavras = remember { progresso.sortear(palavrasDisponiveis, quantidade) }

    var indice by remember { mutableIntStateOf(0) }
    var acertos by remember { mutableIntStateOf(0) }
    var respostaEscolhida by remember { mutableStateOf<String?>(null) }
    var mostrarTraducao by remember { mutableStateOf(false) }

    val palavraAtual = palavras[indice]
    val respondeu = respostaEscolhida != null
    val acertou = respostaEscolhida == palavraAtual.artigo
    val ultima = indice == palavras.size - 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Contador e acertos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Palavra ${indice + 1} de ${palavras.size}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextoSuave)
            Text("$acertos acertos", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextoSuave)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Barra de progresso: um trilho cinza com uma parte amarela por cima
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Trilho)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((indice + 1f) / palavras.size)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Amarelo)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Cartão branco com a palavra
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(24.dp))
                .background(Branco, RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = buildAnnotatedString {
                    if (respondeu) {
                        withStyle(SpanStyle(color = Verde)) { append(palavraAtual.artigo + " ") }
                    }
                    append(palavraAtual.alemao)
                },
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Tinta
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { mostrarTraducao = !mostrarTraducao }) {
                Text(
                    if (mostrarTraducao) "▲ esconder tradução" else "▼ ver tradução",
                    color = Marinho,
                    fontWeight = FontWeight.Bold
                )
            }
            if (mostrarTraducao) {
                Text(palavraAtual.traducao, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = TextoMedio)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botões der, die, das
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("der", "die", "das").forEach { artigo ->
                val (fundo, corTexto) = when {
                    !respondeu -> Branco to Marinho
                    artigo == palavraAtual.artigo -> Verde to Branco
                    artigo == respostaEscolhida -> Vermelho to Branco
                    else -> Branco to Color(0xFF8A94AD)
                }
                Button(
                    onClick = {
                        if (!respondeu) {
                            respostaEscolhida = artigo
                            val certo = artigo == palavraAtual.artigo
                            if (certo) acertos++
                            progresso.registrarResposta(palavraAtual, certo)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = fundo, contentColor = corTexto),
                    border = if (fundo == Branco) BorderStroke(1.dp, Borda) else null
                ) {
                    Text(artigo, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Mensagem de acerto ou erro
        if (respondeu) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (acertou) "Richtig! ✓" else "Falsch! O certo é ${palavraAtual.artigo}",
                color = if (acertou) Verde else Vermelho,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Botão amarelo Próxima
        if (respondeu) {
            Button(
                onClick = {
                    if (ultima) {
                        aoTerminar(acertos, palavras.size)
                    } else {
                        respostaEscolhida = null
                        mostrarTraducao = false
                        indice++
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Amarelo, contentColor = Tinta)
            ) {
                Text(if (ultima) "Ver resultado" else "Próxima", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}