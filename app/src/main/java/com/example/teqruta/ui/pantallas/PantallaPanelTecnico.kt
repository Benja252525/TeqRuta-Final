package com.example.teqruta.ui.pantallas

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teqruta.datos.RepositorioTeqRuta
import com.example.teqruta.modelo.EstadoSincronizacion
import com.example.teqruta.modelo.EstadoTraslado
import com.example.teqruta.red.ResultadoApi
import com.example.teqruta.ui.componentes.InsigniaBento
import com.example.teqruta.ui.componentes.TarjetaBento
import com.example.teqruta.ui.componentes.TarjetaBentoHero
import com.example.teqruta.ui.componentes.TarjetaBentoKpi
import com.example.teqruta.ui.theme.*
import com.example.teqruta.util.RecursosNativos
import kotlinx.coroutines.launch

@Composable
fun PantallaPanelTecnico(
    repositorio: RepositorioTeqRuta,
    alNavegarAIniciarTraslado: () -> Unit,
    alNavegarAFinalizarTraslado: (String) -> Unit,
    alNavegarAHistorial: () -> Unit,
    alNavegarASeleccionVehiculo: () -> Unit
) {
    val contexto = LocalContext.current
    val usuarioActual by repositorio.usuarioActual.collectAsState()
    val estaEnLinea by repositorio.estaEnLinea.collectAsState()
    val estaSincronizando by repositorio.estaSincronizando.collectAsState()
    val traslados by repositorio.traslados.collectAsState()
    val trasladoActivo by repositorio.trasladoActivo.collectAsState()
    val vehiculos by repositorio.vehiculos.collectAsState()
    val totalRegistrosBaseDatos by repositorio.totalRegistrosBaseDatos.collectAsState()
    val microservicioActivo by repositorio.microservicioActivo.collectAsState()
    val ultimoMensajeApi by repositorio.ultimoMensajeApi.collectAsState()

    val alcanceCorrutina = rememberCoroutineScope()
    var mensajeSincronizacion by remember { mutableStateOf<String?>(null) }
    var ubicacionGpsTexto by remember { mutableStateOf<String?>(null) }

    val lanzadorPermisoGps = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val concedido = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) {
            ubicacionGpsTexto = RecursosNativos.obtenerCoordenadasGps(contexto)
            RecursosNativos.vibrarConfirmacion(contexto)
        } else {
            ubicacionGpsTexto = "Permiso GPS denegado"
        }
    }

    val misTraslados = traslados.filter { it.idTecnico == usuarioActual.id }
    val trasladosPendientesSincronizar = misTraslados.filter { it.estadoSincronizacion == EstadoSincronizacion.LOCAL_PENDIENTE }
    val vehiculoAsignado = vehiculos.find { it.id == usuarioActual.idVehiculoAsignado } ?: vehiculos.firstOrNull()

    val totalKm = misTraslados.filter { it.estado != EstadoTraslado.EN_CURSO }.sumOf { it.distanciaDeclaradaKm }
    val cantidadTraslados = misTraslados.size
    val gastoTotal = misTraslados.filter { it.estado != EstadoTraslado.EN_CURSO }.sumOf { it.costoTotalCalculado }

    val pulsacionAlfa by rememberInfiniteTransition(label = "PulsacionBento").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AlfaPulso"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. BANNER BENTO DE PENDIENTES OFFLINE
        AnimatedVisibility(
            visible = trasladosPendientesSincronizar.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            TarjetaBento(
                colorFondo = AmbarSuave,
                colorBorde = AmbarAlerta.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AmbarAlerta.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = AmbarAlerta,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${trasladosPendientesSincronizar.size} traslado(s) en SQLite",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = if (estaEnLinea) "Listo para sincronizar vía API REST" else "Modo terreno sin señal (+8 hrs)",
                            fontSize = 11.sp,
                            color = Color(0xFFB45309)
                        )
                    }
                    if (estaEnLinea) {
                        Button(
                            onClick = {
                                alcanceCorrutina.launch {
                                    val resultado = repositorio.sincronizarTrasladosApiRest()
                                    RecursosNativos.vibrarConfirmacion(contexto)
                                    mensajeSincronizacion = when (resultado) {
                                        is ResultadoApi.Exito -> "Sincronizados ${resultado.datos.cantidadSincronizados} traslado(s) con Spring Boot."
                                        is ResultadoApi.Error -> "API REST: ${resultado.mensaje}"
                                    }
                                }
                            },
                            enabled = !estaSincronizando,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmbarAlerta)
                        ) {
                            if (estaSincronizando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Sincronizar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // FEEDBACK DE SINCRONIZACIÓN / PRUEBA API
        AnimatedVisibility(
            visible = mensajeSincronizacion != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            mensajeSincronizacion?.let { msg ->
                TarjetaBento(
                    colorFondo = EsmeraldaSuave,
                    colorBorde = EsmeraldaFinanzas.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EsmeraldaFinanzas,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF065F46),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { mensajeSincronizacion = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = EsmeraldaFinanzas, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // 2. BLOQUE HERO BENTO (VIAJE EN CURSO O INICIAR RUTA)
        if (trasladoActivo != null) {
            val traslado = trasladoActivo!!
            TarjetaBentoHero(
                coloresGradiente = listOf(AzulTeqmedOscuro, AzulTeqmedPrimario),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 2.dp,
                        color = Color(0xFF38BDF8).copy(alpha = pulsacionAlfa),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InsigniaBento(
                        texto = "TRASLADO EN CURSO",
                        colorFondo = Color.White.copy(alpha = 0.2f),
                        colorTexto = Color.White,
                        icono = Icons.Default.Navigation
                    )
                    Text(
                        text = traslado.horaInicioFormateada,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = traslado.destino.nombre,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${traslado.destino.ciudad} · Ref. oficial ${traslado.distanciaOficialKm} km",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InsigniaBento(
                        texto = "Odóm: ${traslado.odometroInicialKm.toInt()} km",
                        colorFondo = Color.White.copy(alpha = 0.15f),
                        colorTexto = Color.White
                    )
                    if (!traslado.coordenadasGps.isNullOrBlank()) {
                        InsigniaBento(
                            texto = "GPS Activo",
                            colorFondo = TealBiomedico.copy(alpha = 0.6f),
                            colorTexto = Color.White,
                            icono = Icons.Default.GpsFixed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        RecursosNativos.vibrarConfirmacion(contexto)
                        alNavegarAFinalizarTraslado(traslado.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = AzulTeqmedOscuro
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Flag, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Finalizar Visita y Rendir", fontWeight = FontWeight.ExtraBold)
                }
            }
        } else {
            TarjetaBentoHero(
                coloresGradiente = listOf(AzulTeqmedOscuro, AzulTeqmedPrimario, TealBiomedico),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hola, ${usuarioActual.nombre.substringBefore(" ")}",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Servicio Técnico · Región del Biobío",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                    InsigniaBento(
                        texto = if (estaEnLinea) "En línea" else "Offline",
                        colorFondo = if (estaEnLinea) Color(0xFF22C55E).copy(alpha = 0.25f) else AmbarAlerta.copy(alpha = 0.3f),
                        colorTexto = Color.White,
                        icono = if (estaEnLinea) Icons.Default.Wifi else Icons.Default.CloudOff
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        RecursosNativos.vibrarConfirmacion(contexto)
                        alNavegarAIniciarTraslado()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = AzulTeqmedOscuro
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.AddLocationAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Iniciar Nuevo Traslado", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }

        // 3. MALLA BENTO ASIMÉTRICA DE KPIs (IZQUIERDA ALTA 1.15f + DERECHA APILADA 0.85f)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bloque Alto: Costo Total Movilización
            TarjetaBento(
                colorFondo = EsmeraldaSuave,
                colorBorde = EsmeraldaFinanzas.copy(alpha = 0.28f),
                modifier = Modifier
                    .weight(1.12f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EsmeraldaFinanzas.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = EsmeraldaFinanzas,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        InsigniaBento(
                            texto = "CLP",
                            colorFondo = EsmeraldaFinanzas.copy(alpha = 0.14f),
                            colorTexto = EsmeraldaFinanzas
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column {
                        Text(
                            text = "Gasto Movilización",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF065F46)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$${String.format("%,.0f", gastoTotal)}",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF064E3B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Combustible + peajes auditables",
                            fontSize = 11.sp,
                            color = EsmeraldaFinanzas
                        )
                    }
                }
            }

            // Columna Derecha Apilada: Kilómetros + Traslados
            Column(
                modifier = Modifier.weight(0.88f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaBentoKpi(
                    titulo = "Kilómetros",
                    valor = "${String.format("%.1f", totalKm)} km",
                    icono = Icons.Default.Speed,
                    colorAcento = AzulTeqmedPrimario,
                    colorFondo = AzulTeqmedSuave.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                )
                TarjetaBentoKpi(
                    titulo = "Traslados",
                    valor = "$cantidadTraslados viajes",
                    icono = Icons.AutoMirrored.Filled.AltRoute,
                    colorAcento = TealBiomedico,
                    colorFondo = TealBiomedicoSuave.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 4. FILA BENTO 2 COLUMNAS: VEHÍCULO + SENSOR GPS NATIVO
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bloque Vehículo
            TarjetaBento(
                colorFondo = MaterialTheme.colorScheme.surface,
                onClick = {
                    RecursosNativos.vibrarConfirmacion(contexto)
                    alNavegarASeleccionVehiculo()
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AzulTeqmedSuave),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = AzulTeqmedPrimario,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Cambiar vehículo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Móvil Asignado",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = vehiculoAsignado?.marcaModelo ?: "Sin móvil",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                InsigniaBento(
                    texto = vehiculoAsignado?.patente ?: "Asignar",
                    colorFondo = AzulTeqmedSuave,
                    colorTexto = AzulTeqmedOscuro
                )
            }

            // Bloque GPS Nativo
            TarjetaBento(
                colorFondo = IndigoSuave.copy(alpha = 0.65f),
                colorBorde = IndigoTelemetria.copy(alpha = 0.25f),
                onClick = {
                    lanzadorPermisoGps.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(IndigoTelemetria.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = null,
                            tint = IndigoTelemetria,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    InsigniaBento(
                        texto = "GPS",
                        colorFondo = IndigoTelemetria.copy(alpha = 0.15f),
                        colorTexto = IndigoTelemetria
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Sensor Satelital",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = ubicacionGpsTexto ?: "Tocar para medir",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoTelemetria,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 5. BLOQUE BENTO TELEMETRÍA TÉCNICA: SQLITE + API REST SPRING BOOT
        TarjetaBento(
            colorFondo = MaterialTheme.colorScheme.surface,
            colorBorde = if (microservicioActivo) EsmeraldaFinanzas.copy(alpha = 0.4f) else BordeTarjetaBento,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (microservicioActivo) EsmeraldaSuave else AzulTeqmedSuave
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = null,
                        tint = if (microservicioActivo) EsmeraldaFinanzas else AzulTeqmedPrimario,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (microservicioActivo) Color(0xFF22C55E) else AmbarAlerta)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (microservicioActivo) "Spring Boot API · CONECTADA" else "Spring Boot API · En espera",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (microservicioActivo) EsmeraldaFinanzas else Color(0xFFB45309)
                        )
                    }
                    Text(
                        text = "SQLite (teqruta.db): $totalRegistrosBaseDatos registros",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = {
                        alcanceCorrutina.launch {
                            val ok = repositorio.verificarConexionMicroservicio()
                            RecursosNativos.vibrarConfirmacion(contexto)
                            mensajeSincronizacion = if (ok) {
                                "Conexión verificada con Microservicio Spring Boot (HTTP 200 UP)."
                            } else {
                                "Microservicio local apagado. Inicie iniciar_microservicio.bat para probar en vivo."
                            }
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Probar API", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Último evento: $ultimoMensajeApi",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 6. BLOQUE BENTO ACCESO RÁPIDO AL HISTORIAL
        TarjetaBento(
            colorFondo = MaterialTheme.colorScheme.surface,
            onClick = {
                RecursosNativos.vibrarConfirmacion(contexto)
                alNavegarAHistorial()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = AzulTeqmedOscuro,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Historial Completo de Traslados",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Revisar auditoría, estados y comprobantes",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = AzulTeqmedPrimario,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
