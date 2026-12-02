package com.example.teqruta.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.teqruta.modelo.EstadoTraslado
import com.example.teqruta.modelo.TipoVehiculo
import com.example.teqruta.red.ResultadoApi
import com.example.teqruta.ui.componentes.InsigniaBento
import com.example.teqruta.ui.componentes.TarjetaBento
import com.example.teqruta.ui.componentes.TarjetaBentoHero
import com.example.teqruta.ui.theme.*
import com.example.teqruta.util.RecursosNativos
import kotlinx.coroutines.launch

@Composable
fun PantallaReporteRentabilidad(
    repositorio: RepositorioTeqRuta
) {
    val contexto = LocalContext.current
    val traslados by repositorio.traslados.collectAsState()
    val destinos by repositorio.destinos.collectAsState()
    val alcanceCorrutina = rememberCoroutineScope()

    var mensajeExportacion by remember { mutableStateOf<String?>(null) }

    val trasladosCompletados = traslados.filter {
        it.estado == EstadoTraslado.APROBADO || it.estado == EstadoTraslado.PENDIENTE_APROBACION
    }

    val gastoTotal = trasladosCompletados.sumOf { it.costoTotalCalculado }
    val totalKm = trasladosCompletados.sumOf { it.distanciaDeclaradaKm }
    val costoMedioPorVisita = if (trasladosCompletados.isNotEmpty()) gastoTotal / trasladosCompletados.size else 0.0

    val costoFlotaEmpresa = trasladosCompletados.filter { it.tipoVehiculo == TipoVehiculo.EMPRESA }.sumOf { it.costoTotalCalculado }
    val costoVehiculosParticulares = trasladosCompletados.filter { it.tipoVehiculo == TipoVehiculo.PARTICULAR }.sumOf { it.costoTotalCalculado }
    val proporcionEmpresa = if (gastoTotal > 0) (costoFlotaEmpresa / gastoTotal).toFloat().coerceIn(0f, 1f) else 0.5f

    val trasladosPorDestino = destinos.map { dest ->
        val viajesDestino = trasladosCompletados.filter { it.destino.id == dest.id }
        val costoAcumulado = viajesDestino.sumOf { it.costoTotalCalculado }
        Triple(dest, viajesDestino.size, costoAcumulado)
    }.filter { it.second > 0 }.sortedByDescending { it.third }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. HERO FINANCIERO BENTO
        TarjetaBentoHero(
            coloresGradiente = listOf(Color(0xFF064E3B), EsmeraldaFinanzas, TealBiomedico),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InsigniaBento(
                    texto = "RENTABILIDAD ERP",
                    colorFondo = Color.White.copy(alpha = 0.2f),
                    colorTexto = Color.White,
                    icono = Icons.Default.Analytics
                )
                InsigniaBento(
                    texto = "${trasladosCompletados.size} visitas",
                    colorFondo = Color.White.copy(alpha = 0.16f),
                    colorTexto = Color.White
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Gasto Total Movilización Auditada",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.sp
            )
            Text(
                text = "$${String.format("%,.0f", gastoTotal)} CLP",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${String.format("%.1f", totalKm)} km totales recorridos · Región del Biobío",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 11.sp
            )
        }

        // 2. FILA BENTO ASIMÉTRICA: COSTO MEDIO + DISTRIBUCIÓN DE FLOTA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TarjetaBento(
                colorFondo = AzulTeqmedSuave.copy(alpha = 0.7f),
                colorBorde = AzulTeqmedPrimario.copy(alpha = 0.25f),
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight()
            ) {
                Text("Costo Medio", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$${String.format("%,.0f", costoMedioPorVisita)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AzulTeqmedOscuro
                )
                Text("CLP / visita", fontSize = 11.sp, color = AzulTeqmedPrimario, fontWeight = FontWeight.SemiBold)
            }

            TarjetaBento(
                colorFondo = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
            ) {
                Text("Distribución por Flota", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { proporcionEmpresa },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AzulTeqmedPrimario,
                    trackColor = TealBiomedico.copy(alpha = 0.35f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Empresa", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$${String.format("%,.0f", costoFlotaEmpresa)}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Particulares", fontSize = 11.sp, color = TealBiomedico)
                    Text("$${String.format("%,.0f", costoVehiculosParticulares)}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TealBiomedico)
                }
            }
        }

        // 3. DETALLE POR INSTITUCIÓN DE SALUD
        Text(
            text = "Costos por Institución de Salud",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(trasladosPorDestino) { (dest, cantidadVisitas, costoAcumulado) ->
                TarjetaBento(
                    colorFondo = MaterialTheme.colorScheme.surface,
                    radioEsquina = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(AzulTeqmedSuave),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalHospital,
                                    contentDescription = null,
                                    tint = AzulTeqmedPrimario,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = dest.nombre,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${dest.ciudad} · $cantidadVisitas visita(s)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$${String.format("%,.0f", costoAcumulado)}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = EsmeraldaFinanzas
                            )
                            Text(
                                text = "${dest.distanciaOficialKmDesdeBase} km base",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = mensajeExportacion != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            TarjetaBento(
                colorFondo = EsmeraldaSuave,
                colorBorde = EsmeraldaFinanzas.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EsmeraldaFinanzas, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = mensajeExportacion ?: "",
                        color = Color(0xFF065F46),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Button(
            onClick = {
                alcanceCorrutina.launch {
                    RecursosNativos.vibrarConfirmacion(contexto)
                    val res = repositorio.exportarReporteErpApiRest()
                    mensajeExportacion = when (res) {
                        is ResultadoApi.Exito -> "Reporte auditado transmitido exitosamente a la API REST del ERP TEQMED."
                        is ResultadoApi.Error -> "Resguardado en SQLite para envío posterior: ${res.mensaje}"
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AzulTeqmedOscuro),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Exportar Reporte a API REST ERP", fontWeight = FontWeight.Bold)
        }
    }
}
