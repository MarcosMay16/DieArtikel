package com.marcosmay.dieartikel

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun TelaAbertura(
    aoTerminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Vai de 0 (invisível, fora do lugar) até 1 (visível, no lugar)
    val aparecer = remember { Animatable(0f) }

    // Roda uma vez quando a tela abre: anima, espera e vai para o início
    LaunchedEffect(Unit) {
        aparecer.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
        delay(1000)
        aoTerminar()
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_dieartikel),
            contentDescription = "DieArtikel",
            modifier = Modifier
                .width(300.dp)
                .height(122.dp)
                .graphicsLayer {
                    alpha = aparecer.value
                    translationX = (1f - aparecer.value) * -120f * density   // entra da esquerda
                }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Treine der, die, das",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoSuave,
            modifier = Modifier.graphicsLayer { alpha = aparecer.value }
        )
    }
}

