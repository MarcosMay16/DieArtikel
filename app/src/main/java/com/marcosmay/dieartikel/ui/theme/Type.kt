package com.marcosmay.dieartikel.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.marcosmay.dieartikel.R

// A família da fonte: cada "grossura" aponta para um arquivo da pasta res/font
val PlusJakarta = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

// Pega os estilos padrão e troca só a fonte em todos eles
private val padrao = Typography()

val Typography = Typography(
    displayLarge = padrao.displayLarge.copy(fontFamily = PlusJakarta),
    displayMedium = padrao.displayMedium.copy(fontFamily = PlusJakarta),
    displaySmall = padrao.displaySmall.copy(fontFamily = PlusJakarta),
    headlineLarge = padrao.headlineLarge.copy(fontFamily = PlusJakarta),
    headlineMedium = padrao.headlineMedium.copy(fontFamily = PlusJakarta),
    headlineSmall = padrao.headlineSmall.copy(fontFamily = PlusJakarta),
    titleLarge = padrao.titleLarge.copy(fontFamily = PlusJakarta),
    titleMedium = padrao.titleMedium.copy(fontFamily = PlusJakarta),
    titleSmall = padrao.titleSmall.copy(fontFamily = PlusJakarta),
    bodyLarge = padrao.bodyLarge.copy(fontFamily = PlusJakarta),
    bodyMedium = padrao.bodyMedium.copy(fontFamily = PlusJakarta),
    bodySmall = padrao.bodySmall.copy(fontFamily = PlusJakarta),
    labelLarge = padrao.labelLarge.copy(fontFamily = PlusJakarta),
    labelMedium = padrao.labelMedium.copy(fontFamily = PlusJakarta),
    labelSmall = padrao.labelSmall.copy(fontFamily = PlusJakarta)
)