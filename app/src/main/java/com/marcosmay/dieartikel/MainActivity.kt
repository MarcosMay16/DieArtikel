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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcosmay.dieartikel.ui.theme.DieArtikelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DieArtikelTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TelaQuiz(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TelaQuiz(modifier: Modifier = Modifier) {
    // Embaralha as palavras uma vez, quando a tela abre
    val palavras = remember { listaDePalavras.shuffled() }

    // Memória da tela
    var indice by remember { mutableIntStateOf(0) }
    var respostaEscolhida by remember { mutableStateOf<String?>(null) }
    var mostrarTraducao by remember { mutableStateOf(false) }

    val palavraAtual = palavras[indice]
    val respondeu = respostaEscolhida != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Contador
        Text(
            text = "Palavra ${indice + 1} de ${palavras.size}",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Palavra: sem artigo antes de responder, com artigo depois
        Text(
            text = if (respondeu) "${palavraAtual.artigo} ${palavraAtual.alemao}" else palavraAtual.alemao,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )

        // Seta da tradução
        TextButton(onClick = { mostrarTraducao = !mostrarTraducao }) {
            Text(if (mostrarTraducao) "▲ esconder tradução" else "▼ ver tradução")
        }
        if (mostrarTraducao) {
            Text(text = palavraAtual.traducao, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Os três botões
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("der", "die", "das").forEach { artigo ->
                val cor = when {
                    !respondeu -> MaterialTheme.colorScheme.primary
                    artigo == palavraAtual.artigo -> Color(0xFF2E7D32)   // verde
                    artigo == respostaEscolhida -> Color(0xFFC62828)     // vermelho
                    else -> Color.Gray
                }
                Button(
                    onClick = { if (!respondeu) respostaEscolhida = artigo },
                    colors = ButtonDefaults.buttonColors(containerColor = cor)
                ) {
                    Text(artigo, fontSize = 20.sp)
                }
            }
        }

        // Depois de responder: mensagem + botão Próxima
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
                respostaEscolhida = null
                mostrarTraducao = false
                // Vai para a próxima; depois da última, volta para a primeira
                indice = (indice + 1) % palavras.size
            }) {
                Text("Próxima →")
            }
        }
    }
}