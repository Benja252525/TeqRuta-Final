package com.example.teqruta.ui.pantallas

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teqruta.datos.DatosPrueba
import com.example.teqruta.datos.RepositorioTeqRuta
import com.example.teqruta.modelo.RolUsuario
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logotipo de TEQMED
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "TeqRuta",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "TEQMED SpA · Control de Traslados en Terreno",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Selector rápido de perfil
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Seleccione Perfil / Usuario de Prueba:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    usuarios.forEach { usuario ->
                        val estaSeleccionado = usuario.id == idUsuarioSeleccionado
                        val colorFondoCard by animateColorAsState(
                            targetValue = if (estaSeleccionado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            label = "ColorFondoUsuario"
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorFondoCard,
                            tonalElevation = if (estaSeleccionado) 4.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    idUsuarioSeleccionado = usuario.id
                                    mensajeErrorClave = null
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = estaSeleccionado,
                                    onClick = {
                                        idUsuarioSeleccionado = usuario.id
                                        mensajeErrorClave = null
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = usuario.nombre,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${usuario.rol.nombreVisible} · ${usuario.correo}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Campo de contraseña con validación en vivo
            OutlinedTextField(
                value = clave,
                onValueChange = {
                    clave = it
                    if (it.length >= 4) {
                        mensajeErrorClave = null
                    }
                },
                label = { Text("Contraseña / PIN de Terreno") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                isError = mensajeErrorClave != null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Animación para el mensaje de error de validación
            AnimatedVisibility(
                visible = mensajeErrorClave != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                mensajeErrorClave?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = recordarDispositivo,
                    onCheckedChange = { recordarDispositivo = it }
                )
                Text(
                    text = "Recordar sesión en este dispositivo (Modo Offline)",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFE8F5E9),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.OfflinePin,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Soporta hasta 8 horas sin cobertura. Los datos se respaldan de inmediato en el almacenamiento local.",
                        fontSize = 11.sp,
                        color = Color(0xFF1B5E20)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (clave.trim().length < 4) {
                        mensajeErrorClave = "El PIN o contraseña debe tener al menos 4 caracteres."
                        RecursosNativos.vibrarAlerta(contexto)
                        return@Button
                    }
                    RecursosNativos.vibrarConfirmacion(contexto)
                    repositorio.iniciarSesion(idUsuarioSeleccionado)
                    alIniciarSesionExitoso(usuarioSeleccionado.rol)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ingresar al Sistema", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
