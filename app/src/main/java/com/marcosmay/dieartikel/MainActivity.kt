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

enum class Tela { ABERTURA, INICIO, QUIZ, FINAL }

@Composable
fun DieArtikelApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val progresso = remember { Progresso(context) }

    var tela by remember { mutableStateOf(Tela.ABERTURA) }

    var palavrasDaSessao by remember { mutableStateOf(listOf<Palavra>()) }
    var quantidade by remember { mutableIntStateOf(10) }
    var acertosFinal by remember { mutableIntStateOf(0) }
    var totalFinal by remember { mutableIntStateOf(0) }
    var rodada by remember { mutableIntStateOf(0) }

    when (tela) {
        Tela.ABERTURA -> TelaAbertura(
            aoTerminar = { tela = Tela.INICIO },
            modifier = modifier
        )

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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Palavra ${indice + 1} de ${palavras.size}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextoSuave)
            Text("$acertos acertos", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextoSuave)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp