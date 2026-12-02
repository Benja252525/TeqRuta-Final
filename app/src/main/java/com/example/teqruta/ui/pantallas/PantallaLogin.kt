package com.example.teqruta.ui.pantallas

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teqruta.datos.DatosPrueba
import com.example.teqruta.datos.RepositorioTeqRuta
import com.example.teqruta.modelo.RolUsuario
import com.example.teqruta.ui.componentes.InsigniaBento
import com.example.teqruta.ui.componentes.TarjetaBento
import com.example.teqruta.ui.componentes.TarjetaBentoHero
import com.example.teqruta.ui.theme.*
import com.example.teqruta.util.RecursosNativos

@Composable
fun PantallaLogin(
    repositorio: RepositorioTeqRuta,
    alIniciarSesionExitoso: (RolUsuario) -> Unit
) {
    val contexto = LocalContext.current
    var idUsuarioSeleccionado by remember { mutableStateOf(DatosPrueba.usuarios[0].id) }
    var clave by remember { mutableStateOf("123456") }
    var recordarDispositivo by remember { mutableStateOf(true) }
    var mensajeErrorClave by remember { mutableStateOf<String?>(null) }

    val usuarios = DatosPrueba.usuarios
    val usuarioSeleccionado = usuarios.find { it.id == idUsuarioSeleccionado } ?: usuarios[0]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // 1. HERO BENTO DE MARCA TEQRUTA
        TarjetaBentoHero(
            coloresGradiente = listOf(AzulTeqmedOscuro, AzulTeqmedPrimario, TealBiomedico),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp),
                        tint = Color.White
                    )
                }
                InsigniaBento(
                    texto = "TEQMED SpA · Biobío",
                    colorFondo = Color.White.copy(alpha = 0.18f),
                    colorTexto = Color.White,
                    icono = Icons.Default.VerifiedUser
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "TeqRuta",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "Control y auditoría inteligente de traslados en terreno con modo offline (+8h) y API REST.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.88f),
                lineHeight = 17.sp
            )
        }

        // 2. BENTO GRID DE SELECCIÓN DE PERFIL (2 COLUMNAS)
        Text(
            text = "Seleccione Perfil de Acceso",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        val filasUsuarios = usuarios.chunked(2)
        filasUsuarios.forEach { fila ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                fila.forEach { usuario ->
                    val estaSeleccionado = usuario.id == idUsuarioSeleccionado
                    val colorFondo by animateColorAsState(
                        targetValue = if (estaSeleccionado) AzulTeqmedSuave else MaterialTheme.colorScheme.surface,
                        label = "FondoPerfilBento"
                    )
                    val colorBorde by animateColorAsState(
                        targetValue = if (estaSeleccionado) AzulTeqmedPrimario else BordeTarjetaBento,
                        label = "BordePerfilBento"
                    )
                    val iconoRol = when (usuario.rol) {
                        RolUsuario.TECNICO -> Icons.Default.Build
                        RolUsuario.SUPERVISOR -> Icons.Default.FactCheck
                        RolUsuario.FINANZAS -> Icons.Default.Analytics
                        RolUsuario.ADMINISTRADOR -> Icons.Default.AdminPanelSettings
                    }

                    TarjetaBento(
                        colorFondo = colorFondo,
                        colorBorde = colorBorde,
                        radioEsquina = 18.dp,
                        onClick = {
                            RecursosNativos.vibrarConfirmacion(contexto)
                            idUsuarioSeleccionado = usuario.id
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (estaSeleccionado) AzulTeqmedPrimario else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconoRol,
                                    contentDescription = null,
                                    tint = if (estaSeleccionado) Color.White else AzulTeqmedOscuro,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (estaSeleccionado) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Seleccionado",
                                    tint = AzulTeqmedPrimario,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = usuario.nombre,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = usuario.rol.nombreVisible,
                            fontSize = 11.sp,
                            color = if (estaSeleccionado) AzulTeqmedPrimario else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (estaSeleccionado) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (fila.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // 3. TARJETA BENTO DE VALIDACIÓN PIN E INGRESO
        TarjetaBento(
            colorFondo = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Credenciales de ${usuarioSeleccionado.nombre}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = clave,
                onValueChange = {
                    clave = it
                    mensajeErrorClave = null
                },
                label = { Text("PIN o Clave de Acceso") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                isError = mensajeErrorClave != null,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            AnimatedVisibility(visible = mensajeErrorClave != null) {
                mensajeErrorClave?.let { err ->
                    Text(
                        text = err,
                        color = RojoCritico,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = recordarDispositivo,
                    onCheckedChange = { recordarDispositivo = it }
                )
                Text(
                    text = "Mantener sesión offline (autonomía 8 hrs)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (clave.trim().length < 4) {
                        mensajeErrorClave = "Ingrese un PIN válido (mínimo 4 dígitos)."
                        RecursosNativos.vibrarAlerta(contexto)
                    } else {
                        RecursosNativos.vibrarConfirmacion(contexto)
                        repositorio.iniciarSesion(usuarioSeleccionado.id)
                        alIniciarSesionExitoso(usuarioSeleccionado.rol)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulTeqmedPrimario),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ingresar como ${usuarioSeleccionado.rol.nombreVisible}", fontWeight = FontWeight.Bold)
            }
        }
    }
}
