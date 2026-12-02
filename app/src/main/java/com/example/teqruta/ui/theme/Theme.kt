package com.example.teqruta.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaOscuroTeqRuta = darkColorScheme(
    primary = AzulClaroOscuro,
    onPrimary = AzulTeqmedOscuro,
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = AzulTeqmedSuave,
    secondary = TealClaroOscuro,
    onSecondary = Color(0xFF00332C),
    secondaryContainer = Color(0xFF0F3D37),
    onSecondaryContainer = TealBiomedicoSuave,
    background = FondoOscuroBento,
    onBackground = Color(0xFFF8FAFC),
    surface = SuperficieOscuraBento,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF283548),
    onSurfaceVariant = Color(0xFF94A3B8)
)

private val EsquemaClaroTeqRuta = lightColorScheme(
    primary = AzulTeqmedPrimario,
    onPrimary = Color.White,
    primaryContainer = AzulTeqmedSuave,
    onPrimaryContainer = AzulTeqmedOscuro,
    secondary = TealBiomedico,
    onSecondary = Color.White,
    secondaryContainer = TealBiomedicoSuave,
    onSecondaryContainer = Color(0xFF004D40),
    tertiary = IndigoTelemetria,
    onTertiary = Color.White,
    tertiaryContainer = IndigoSuave,
    background = FondoLienzoBento,
    onBackground = TextoPrincipalBento,
    surface = SuperficieTarjetaBento,
    onSurface = TextoPrincipalBento,
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = TextoSecundarioBento
)

@Composable
fun TeqRutaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val esquemaColores = if (darkTheme) EsquemaOscuroTeqRuta else EsquemaClaroTeqRuta

    MaterialTheme(
        colorScheme = esquemaColores,
        typography = Typography,
        content = content
    )
}
