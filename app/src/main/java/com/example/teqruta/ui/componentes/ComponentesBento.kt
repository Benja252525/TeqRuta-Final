package com.example.teqruta.ui.componentes

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teqruta.ui.theme.BordeTarjetaBento

/**
 * Bloque modular Bento Grid con bordes redondeados suaves, borde sutil
 * y micro-animación elástica al presionar.
 */
@Composable
fun TarjetaBento(
    modifier: Modifier = Modifier,
    colorFondo: Color = MaterialTheme.colorScheme.surface,
    colorBorde: Color = BordeTarjetaBento,
    radioEsquina: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado && onClick != null) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "EscalaBento"
    )

    Surface(
        modifier = modifier
            .scale(escala)
            .clip(RoundedCornerShape(radioEsquina))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaccion,
                        indication = ripple(),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(radioEsquina),
        color = colorFondo,
        border = BorderStroke(1.dp, colorBorde),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = contenido
        )
    }
}

/**
 * Bloque Hero Bento con degradado diagonal para acciones principales y KPIs destacados.
 */
@Composable
fun TarjetaBentoHero(
    coloresGradiente: List<Color>,
    modifier: Modifier = Modifier,
    radioEsquina: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado && onClick != null) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "EscalaHeroBento"
    )

    Box(
        modifier = modifier
            .scale(escala)
            .clip(RoundedCornerShape(radioEsquina))
            .background(Brush.linearGradient(colors = coloresGradiente))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaccion,
                        indication = ripple(color = Color.White),
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(18.dp)
    ) {
        Column(content = contenido)
    }
}

/**
 * Tile compacto KPI para mallas Bento asimétricas.
 */
@Composable
fun TarjetaBentoKpi(
    titulo: String,
    valor: String,
    icono: ImageVector,
    colorAcento: Color,
    colorFondo: Color,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    onClick: (() -> Unit)? = null
) {
    TarjetaBento(
        modifier = modifier,
        colorFondo = colorFondo,
        colorBorde = colorAcento.copy(alpha = 0.22f),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colorAcento.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colorAcento,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = titulo,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = valor,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitulo.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitulo,
                fontSize = 11.sp,
                color = colorAcento,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Píldora compacta de estado o etiqueta dentro de un bloque Bento.
 */
@Composable
fun InsigniaBento(
    texto: String,
    colorFondo: Color,
    colorTexto: Color,
    icono: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = colorFondo
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icono != null) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colorTexto,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = texto,
                color = colorTexto,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
