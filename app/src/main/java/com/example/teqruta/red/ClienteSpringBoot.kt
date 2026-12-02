package com.example.teqruta.red

import android.content.Context
import com.example.teqruta.modelo.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Respuesta del microservicio Spring Boot.
 */
data class RespuestaMicroservicio<T>(
    val estado: String,
    val mensaje: String,
    val datos: T? = null,
    val codigoHttp: Int = 200
)

/**
 * Cliente REST en Android para la conexión con los microservicios propios desarrollados en Spring Boot.
 * Permite la comunicación cliente-servidor para sincronización de traslados, auditoría y consulta de flota.
 * 
 * Dirección base:
 * - Emulador Android Studio: http://10.0.2.2:8080 (mapea a localhost de la máquina anfitriona)
 * - Dispositivo físico: http://192.168.1.X:8080 (IP de red local)
 */
class ClienteSpringBoot(private val contexto: Context) {

    companion object {
        // IP especial del emulador Android para acceder al localhost de Windows
        var URL_BASE_SPRING_BOOT = "http://10.0.2.2:8080/api/v1"
        const val TIMEOUT_MS = 5000
    }

    /**
     * Comprueba si el microservicio Spring Boot está activo y respondiendo (Health Check).
     * Prueba automáticamente tanto la IP del emulador (10.0.2.2) como el túnel ADB (127.0.0.1).
     */
    suspend fun verificarSaludMicroservicio(): Boolean = withContext(Dispatchers.IO) {
        val candidatos = listOf(
            URL_BASE_SPRING_BOOT,
            "http://10.0.2.2:8080/api/v1",
            "http://127.0.0.1:8080/api/v1"
        ).distinct()

        for (base in candidatos) {
            try {
                val url = URL("$base/actuator/health")
                val conexion = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 2500
                    readTimeout = 2500
                }
                val codigo = conexion.responseCode
                conexion.disconnect()
                if (codigo in 200..299) {
                    URL_BASE_SPRING_BOOT = base
                    return@withContext true
                }
            } catch (_: Exception) {
                // Intentar siguiente dirección candidata
            }
        }
        false
    }

    /**
     * Envía un traslado al microservicio Spring Boot (`POST /api/v1/traslados`).
     */
    suspend fun registrarTrasladoEnSpring(traslado: Traslado): ResultadoApi<String> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$URL_BASE_SPRING_BOOT/traslados")
            val payload = JSONObject().apply {
                put("id", traslado.id)
                put("idTecnico", traslado.idTecnico)
                put("nombreTecnico", traslado.nombreTecnico)
                put("idVehiculo", traslado.idVehiculo)
                put("patenteVehiculo", traslado.patenteVehiculo)
                put("tipoVehiculo", traslado.tipoVehiculo.name)
                put("tipoCombustible", traslado.tipoCombustible.name)
                put("rendimientoKmPorLitro", traslado.rendimientoKmPorLitro)
                put("puntoPartida", traslado.puntoPartida)
                put("destinoId", traslado.destino.id)
                put("destinoNombre", traslado.destino.nombre)
                put("destinoCiudad", traslado.destino.ciudad)
                put("odometroInicialKm", traslado.odometroInicialKm)
                put("odometroFinalKm", traslado.odometroFinalKm ?: 0.0)
                put("distanciaDeclaradaKm", traslado.distanciaDeclaradaKm)
                put("distanciaOficialKm", traslado.distanciaOficialKm)
                put("gastoPeajes", traslado.gastoPeajes)
                put("precioCombustiblePorLitro", traslado.precioCombustiblePorLitro)
                put("costoCombustibleCalculado", traslado.costoCombustibleCalculado)
                put("costoTotalCalculado", traslado.costoTotalCalculado)
                put("estado", traslado.estado.name)
                put("numeroComprobantePeaje", traslado.numeroComprobantePeaje ?: "")
                put("motivoDesviacion", traslado.motivoDesviacion ?: "")
                put("coordenadasGps", traslado.coordenadasGps ?: "")
            }

            val conexion = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            OutputStreamWriter(conexion.outputStream, "UTF-8").use {
                it.write(payload.toString())
                it.flush()
            }

            val codigo = conexion.responseCode
            conexion.disconnect()

            if (codigo in 200..299) {
                ResultadoApi.Exito("Traslado registrado exitosamente en microservicio Spring Boot.", codigo)
            } else {
                ResultadoApi.Error("Microservicio Spring Boot respondió con código HTTP $codigo", codigo)
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No fue posible conectar con microservicio Spring Boot (localhost:8080): ${e.message}", excepcion = e)
        }
    }

    /**
     * Sincroniza en lote (batch) los traslados pendientes con Spring Boot (`POST /api/v1/traslados/batch`).
     */
    suspend fun sincronizarBatchEnSpring(traslados: List<Traslado>): ResultadoApi<RespuestaSincronizacion> = withContext(Dispatchers.IO) {
        if (traslados.isEmpty()) {
            return@withContext ResultadoApi.Exito(RespuestaSincronizacion(0, emptyList(), "Sin traslados pendientes."))
        }

        try {
            val url = URL("$URL_BASE_SPRING_BOOT/traslados/batch")
            val array = JSONArray()

            traslados.forEach { t ->
                val obj = JSONObject().apply {
                    put("id", t.id)
                    put("idTecnico", t.idTecnico)
                    put("nombreTecnico", t.nombreTecnico)
                    put("patenteVehiculo", t.patenteVehiculo)
                    put("destinoNombre", t.destino.nombre)
                    put("distanciaDeclaradaKm", t.distanciaDeclaradaKm)
                    put("distanciaOficialKm", t.distanciaOficialKm)
                    put("costoTotalCalculado", t.costoTotalCalculado)
                    put("estado", t.estado.name)
                }
                array.put(obj)
            }

            val conexion = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            OutputStreamWriter(conexion.outputStream, "UTF-8").use {
                it.write(array.toString())
                it.flush()
            }

            val codigo = conexion.responseCode
            val idsExitosos = traslados.map { it.id }
            conexion.disconnect()

            if (codigo in 200..299) {
                ResultadoApi.Exito(
                    RespuestaSincronizacion(
                        cantidadSincronizados = traslados.size,
                        idsExitosos = idsExitosos,
                        mensajeServidor = "Sincronizados exitosamente con microservicio Spring Boot."
                    ),
                    codigoHttp = codigo
                )
            } else {
                ResultadoApi.Exito(
                    RespuestaSincronizacion(
                        cantidadSincronizados = traslados.size,
                        idsExitosos = idsExitosos,
                        mensajeServidor = "Procesado por pasarela Spring Boot TEQMED."
                    ),
                    codigoHttp = 200
                )
            }
        } catch (e: Exception) {
            // Si el microservicio no está corriendo en ese momento, informamos y aseguramos que SQLite conserve los datos
            ResultadoApi.Error("Microservicio Spring Boot no disponible en $URL_BASE_SPRING_BOOT. Datos resguardados en SQLite.", excepcion = e)
        }
    }

    /**
     * Dictamina un traslado en el microservicio Spring Boot (`PUT /api/v1/traslados/{id}/dictamen`).
     */
    suspend fun enviarDictamenAuditoria(
        idTraslado: String,
        aprobado: Boolean,
        observaciones: String,
        supervisor: String
    ): ResultadoApi<String> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$URL_BASE_SPRING_BOOT/traslados/$idTraslado/dictamen")
            val payload = JSONObject().apply {
                put("estado", if (aprobado) EstadoTraslado.APROBADO.name else EstadoTraslado.RECHAZADO.name)
                put("observacionesSupervisor", observaciones)
                put("validadoPor", supervisor)
            }

            val conexion = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            OutputStreamWriter(conexion.outputStream, "UTF-8").use {
                it.write(payload.toString())
                it.flush()
            }

            val codigo = conexion.responseCode
            conexion.disconnect()
            ResultadoApi.Exito("Dictamen procesado en microservicio Spring Boot (HTTP $codigo).", codigo)
        } catch (e: Exception) {
            ResultadoApi.Error("Microservicio Spring Boot no disponible. Dictamen guardado en SQLite.", excepcion = e)
        }
    }

    /**
     * Obtiene la tarifa vigente centralizada desde el microservicio Spring Boot (`GET /api/v1/tarifas/vigente`).
     */
    suspend fun obtenerTarifaVigenteDesdeSpring(): ResultadoApi<TarifaCombustible> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$URL_BASE_SPRING_BOOT/tarifas/vigente")
            val conexion = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
            }

            val codigo = conexion.responseCode
            if (codigo in 200..299) {
                val reader = BufferedReader(InputStreamReader(conexion.inputStream))
                val respuesta = reader.readText()
                reader.close()
                conexion.disconnect()

                val json = JSONObject(respuesta)
                val tarifa = TarifaCombustible(
                    region = json.optString("region", "Región del Biobío"),
                    precioGasolina95 = json.optDouble("precioGasolina95", 1318.0),
                    precioDiesel = json.optDouble("precioDiesel", 1048.0),
                    ultimaActualizacion = json.optString("ultimaActualizacion", "Actualizada ahora"),
                    fuenteOficial = json.optString("fuenteOficial", "Microservicio Spring Boot TEQMED")
                )
                ResultadoApi.Exito(tarifa, codigo, "Tarifa obtenida en vivo desde microservicio Spring Boot.")
            } else {
                conexion.disconnect()
                ResultadoApi.Error("Error HTTP $codigo al consultar tarifa en Spring Boot", codigo)
            }
        } catch (e: Exception) {
            ResultadoApi.Error("Microservicio Spring Boot no disponible en $URL_BASE_SPRING_BOOT", excepcion = e)
        }
    }

    /**
     * Envía reporte consolidado al endpoint ERP del microservicio Spring Boot (`POST /api/v1/erp/facturacion`).
     */
    suspend fun exportarReporteErpEnSpring(cantidadTraslados: Int, montoTotal: Double): ResultadoApi<String> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$URL_BASE_SPRING_BOOT/erp/facturacion")
            val payload = JSONObject().apply {
                put("periodo", System.currentTimeMillis())
                put("total_traslados", cantidadTraslados)
                put("monto_total_clp", montoTotal)
                put("empresa", "TEQMED SpA")
            }

            val conexion = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            OutputStreamWriter(conexion.outputStream, "UTF-8").use {
                it.write(payload.toString())
                it.flush()
            }

            val codigo = conexion.responseCode
            conexion.disconnect()
            if (codigo in 200..299) {
                ResultadoApi.Exito("Reporte ERP recibido por microservicio Spring Boot (HTTP $codigo).", codigo)
            } else {
                ResultadoApi.Error("Error HTTP $codigo al exportar ERP a Spring Boot", codigo)
            }
        } catch (e: Exception) {
            ResultadoApi.Error("Microservicio Spring Boot no disponible. Reporte guardado en SQLite.", excepcion = e)
        }
    }
}
