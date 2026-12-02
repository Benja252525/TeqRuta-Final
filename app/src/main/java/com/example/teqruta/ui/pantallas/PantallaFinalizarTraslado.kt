package com.example.teqruta.ui.pantallas

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teqruta.datos.RepositorioTeqRuta
import com.example.teqruta.ui.componentes.IndicadorDesviacion
import com.example.teqruta.util.RecursosNativos

@Composable
fun PantallaFinalizarTraslado(
    idTraslado: String,
    repositorio: RepositorioTeqRuta,
    alFinalizarTrasladoExitoso: () -> Unit
) {
    val contexto = LocalContext.current
    val traslados by repositorio.traslados.collectAsState()
    val estaEnLinea by repositorio.estaEnLinea.collectAsState()
    val traslado = traslados.find { it.id == idTraslado }

    if (traslado == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Traslado no encontrado o ya finalizado.")
        }
        return
    }

    val odometroSugerido = traslado.odometroInicialKm + traslado.destino.distanciaOficialKmDesdeBase
    var textoOdometroFinal by remember { mutableStateOf(String.format("%.1f", odometroSugerido).replace(",", ".")) }
    var textoGastoPeajes by remember { mutableStateOf(traslado.destino.peajeOficialEstimadoIda.toInt().toString()) }
    var numeroComprobante by remember { mutableStateOf("") }
    var motivoDesviacion by remember { mutableStateOf("") }
    var textoObservaciones by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    // Recurso Nativo: Cámara para comprobante u odómetro
    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var rutaFotoComprobante by remember { mutableStateOf<String?>(null) }

    val lanzadorCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoBitmap = bitmap
            rutaFotoComprobante = RecursosNativos.guardarFotoComprobante(contexto, bitmap)
            RecursosNativos.vibrarConfirmacion(contexto)
        }
    }

    val odometroFinal = textoOdometroFinal.toDoubleOrNull() ?: 0.0
    val distanciaDeclarada = if (odometroFinal >= traslado.odometroInicialKm) odometroFinal - traslado.odometroInicialKm else 0.0
    val porcentajeDesviacion = if (traslado.distanciaOficialKm > 0) {
        ((distanciaDeclarada - traslado.distanciaOficialKm) / traslado.distanciaOficialKm) * 100.0
    } else 0.0
    val esDesviacionCritica = porcentajeDesviacion > 15.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Finalizar Traslado en Terreno",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Llegada a ${traslado.destino.nombre} (${traslado.destino.ciudad})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tarjeta resumen del viaje
        ElevatedCard(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Hora de Salida:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(traslado.horaInicioFormateada, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Odómetro de Salida:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${String.format("%.1f", traslado.odometroInicialKm)} km", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Distancia Oficial Teórica:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${traslado.distanciaOficialKm} km", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Vehículo y Combustible:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${traslado.patenteVehiculo} (${traslado.rendimientoKmPorLitro} km/l)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Campo Odómetro Final con validación
        OutlinedTextField(
            value = textoOdometroFinal,
            onValueChange = {
                textoOdometroFinal = it
                mensajeError = null
            },
            label = { Text("Kilometraje Final Odómetro (km)") },
            leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = mensajeError != null
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Cálculo dinámico de distancia y desviación en tiempo real
        if (distanciaDeclarada > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Distancia Recorrida Calculada:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            text = "${String.format("%.1f", distanciaDeclarada)} km",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    IndicadorDesviacion(
                        distanciaDeclaradaKm = distanciaDeclarada,
                        distanciaOficialKm = traslado.distanciaOficialKm
                    )
                }
            }
        }

        // Justificación OBLIGATORIA si la desviación supera el 15% (Auditoría TEQMED)
        AnimatedVisibility(
            visible = esDesviacionCritica,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFEBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Desviación superior al 15%. Debe ingresar el motivo del desvío para la auditoría de supervisión.",
                            fontSize = 12.sp,
                            color = Color(0xFFB71C1C),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = motivoDesviacion,
                    onValueChange = {
                        motivoDesviacion = it
                        mensajeError = null
                    },
                    label = { Text("Motivo de la Desviación (Obligatorio)") },
                    placeholder = { Text("Ej: Desvío por trabajos en Ruta del Itata, taco en peaje...") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.AltRoute, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    isError = esDesviacionCritica && motivoDesviacion.trim().isEmpty()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gasto en Peajes
        OutlinedTextField(
            value = textoGastoPeajes,
            onValueChange = { textoGastoPeajes = it },
            label = { Text("Gasto en Peajes ($ CLP)") },
            leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            supportingText = { Text("Monto abonado en peajes durante el traslado.") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = numeroComprobante,
            onValueChange = { numeroComprobante = it },
            label = { Text("N° Boleta / Comprobante de Peaje (Opcional)") },
            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // RECURSO NATIVO: Cámara para comprobante o foto de odómetro
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Respaldo Fotográfico (Cámara Nativa):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Adjunte fotografía del ticket de peaje o del tablero para auditoría.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (fotoBitmap != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            bitmap = fotoBitmap!!.asImageBitmap(),
                            contentDescription = "Foto capturada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Comprobante adjunto", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                            Text("Guardado localmente en la app", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            fotoBitmap = null
                            rutaFotoComprobante = null
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar foto", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { lanzadorCamara.launch(null) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tomar Foto del Ticket / Odómetro")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = textoObservaciones,
            onValueChange = { textoObservaciones = it },
            label = { Text("Observaciones / Motivo de Visita") },
            placeholder = { Text("Ej: Mantenimiento autoclave, calibración desfibrilador, etc.") },
            leadingIcon = { Icon(Icons.Default.NoteAlt, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4
        )

        // Banner animado de error en formulario
        AnimatedVisibility(
            visible = mensajeError != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            mensajeError?.let { err ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(err, color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val odoFinal = textoOdometroFinal.toDoubleOrNull()
                if (odoFinal == null || odoFinal <= traslado.odometroInicialKm) {
                    mensajeError = "El odómetro final debe ser un número estrictamente mayor al odómetro inicial (${traslado.odometroInicialKm} km)."
                    RecursosNativos.vibrarAlerta(contexto)
                    return@Button
                }

                if (esDesviacionCritica && motivoDesviacion.trim().isEmpty()) {
                    mensajeError = "La desviación supera el 15%. Debe escribir el motivo de la desviación para continuar."
                    RecursosNativos.vibrarAlerta(contexto)
                    return@Button
                }

                val peajes = textoGastoPeajes.toDoubleOrNull() ?: 0.0
                if (peajes < 0) {
                    mensajeError = "El gasto de peajes no puede ser negativo."
                    RecursosNativos.vibrarAlerta(contexto)
                    return@Button
                }

                RecursosNativos.vibrarConfirmacion(contexto)

                repositorio.finalizarTraslado(
                    idTraslado = traslado.id,
                    odometroFinalKm = odoFinal,
                    gastoPeajes = peajes,
                    observaciones = textoObservaciones,
                    numeroComprobantePeaje = numeroComprobante.ifBlank { null },
                    motivoDesviacion = motivoDesviacion.ifBlank { null },
                    fotoComprobanteUri = rutaFotoComprobante
                )
                alFinalizarTrasladoExitoso()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (estaEnLinea) "Guardar y Enviar a Supervisión" else "Guardar en Almacenamiento Local (Offline)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
