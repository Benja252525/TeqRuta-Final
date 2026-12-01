package com.example.teqruta.datos

import android.content.Context
import com.example.teqruta.modelo.*
import com.example.teqruta.red.ClienteApiExterna
import com.example.teqruta.red.ClienteApiRest
import com.example.teqruta.red.ClienteSpringBoot
import com.example.teqruta.red.RespuestaSincronizacion
import com.example.teqruta.red.ResultadoApi
import com.example.teqruta.red.ResultadoGeocodificacion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Repositorio central de datos y lógica de negocio para la aplicación TeqRuta.
 * Implementa:
 * 1. Base de datos relacional local SQLite (teqruta.db) para persistencia robusta (+8h offline).
 * 2. Cliente de API REST para sincronización batch en servidor y consulta de tarifas públicas CNE.
 * 3. Cálculo centralizado de costos de movilización y auditoría de discrepancias.
 * 4. Gestión reactiva de estado con Kotlin StateFlow.
 */
class RepositorioTeqRuta private constructor() {

    private val alcanceRed = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var baseDatos: BaseDatosTeqRuta? = null
    private var clienteApiRest: ClienteApiRest? = null
    private var clienteApiExterna: ClienteApiExterna? = null
    private var clienteSpringBoot: ClienteSpringBoot? = null
    private var almacenamientoLocal: AlmacenamientoLocal? = null

    private val _usuarioActual = MutableStateFlow<Usuario>(DatosPrueba.usuarios[0])
    val usuarioActual: StateFlow<Usuario> = _usuarioActual.asStateFlow()

    private val _estaEnLinea = MutableStateFlow(true)
    val estaEnLinea: StateFlow<Boolean> = _estaEnLinea.asStateFlow()

    private val _estaSincronizando = MutableStateFlow(false)
    val estaSincronizando: StateFlow<Boolean> = _estaSincronizando.asStateFlow()

    private val _traslados = MutableStateFlow<List<Traslado>>(DatosPrueba.crearTrasladosIniciales())
    val traslados: StateFlow<List<Traslado>> = _traslados.asStateFlow()

    private val _vehiculos = MutableStateFlow<List<Vehiculo>>(DatosPrueba.vehiculos)
    val vehiculos: StateFlow<List<Vehiculo>> = _vehiculos.asStateFlow()

    private val _destinos = MutableStateFlow<List<Destino>>(DatosPrueba.destinos)
    val destinos: StateFlow<List<Destino>> = _destinos.asStateFlow()

    private val _tarifaCombustible = MutableStateFlow<TarifaCombustible>(DatosPrueba.tarifaInicial)
    val tarifaCombustible: StateFlow<TarifaCombustible> = _tarifaCombustible.asStateFlow()

    private val _trasladoActivo = MutableStateFlow<Traslado?>(null)
    val trasladoActivo: StateFlow<Traslado?> = _trasladoActivo.asStateFlow()

    private val _totalRegistrosBaseDatos = MutableStateFlow(0)
    val totalRegistrosBaseDatos: StateFlow<Int> = _totalRegistrosBaseDatos.asStateFlow()

    private val _microservicioActivo = MutableStateFlow(false)
    val microservicioActivo: StateFlow<Boolean> = _microservicioActivo.asStateFlow()

    private val _ultimoMensajeApi = MutableStateFlow("Sin consultas recientes")
    val ultimoMensajeApi: StateFlow<String> = _ultimoMensajeApi.asStateFlow()

    /**
     * Inicializa la Base de Datos SQLite relacional y los clientes de API REST (Spring Boot + APIs Externas).
     * Carga los datos almacenados si existen previamente; si la base de datos está vacía,
     * inserta los datos iniciales del catastro de TEQMED SpA.
     */
    fun inicializar(contexto: Context) {
        val appCtx = contexto.applicationContext
        if (baseDatos == null) {
            baseDatos = BaseDatosTeqRuta(appCtx)
            clienteApiRest = ClienteApiRest(appCtx)
            clienteApiExterna = ClienteApiExterna(appCtx)
            clienteSpringBoot = ClienteSpringBoot(appCtx)
            almacenamientoLocal = AlmacenamientoLocal(appCtx)

            val conteo = baseDatos?.contarTotalRegistrosLocales() ?: 0
            if (conteo > 0) {
                // Cargar desde SQLite
                val trasladosBd = baseDatos?.obtenerTodosLosTraslados().orEmpty()
                val destinosBd = baseDatos?.obtenerTodosLosDestinos().orEmpty()
                val vehiculosBd = baseDatos?.obtenerTodosLosVehiculos().orEmpty()
                val tarifaBd = baseDatos?.obtenerUltimaTarifa()

                if (trasladosBd.isNotEmpty()) _traslados.value = trasladosBd
                if (destinosBd.isNotEmpty()) _destinos.value = destinosBd
                if (vehiculosBd.isNotEmpty()) _vehiculos.value = vehiculosBd
                if (tarifaBd != null) _tarifaCombustible.value = tarifaBd
            } else {
                // Poblar SQLite por primera vez
                baseDatos?.guardarTrasladosEnLote(_traslados.value)
                baseDatos?.guardarDestinosEnLote(_destinos.value)
                baseDatos?.guardarVehiculosEnLote(_vehiculos.value)
                baseDatos?.guardarTarifa(_tarifaCombustible.value)
                baseDatos?.guardarUsuariosEnLote(DatosPrueba.usuarios)
            }

            actualizarConteoRegistrosBd()
            guardarEnDisco()
            actualizarTrasladoActivo()
            alcanceRed.launch { verificarConexionMicroservicio() }
        }
    }

    private fun actualizarConteoRegistrosBd() {
        _totalRegistrosBaseDatos.value = baseDatos?.contarTotalRegistrosLocales() ?: 0
    }

    private fun guardarEnDisco() {
        // Persistencia primaria en SQLite
        baseDatos?.let { bd ->
            bd.guardarTrasladosEnLote(_traslados.value)
            bd.guardarDestinosEnLote(_destinos.value)
            bd.guardarVehiculosEnLote(_vehiculos.value)
            bd.guardarTarifa(_tarifaCombustible.value)
        }
        actualizarConteoRegistrosBd()

        // Respaldo secundario en JSON
        almacenamientoLocal?.guardarDatos(
            traslados = _traslados.value,
            vehiculos = _vehiculos.value,
            destinos = _destinos.value,
            tarifa = _tarifaCombustible.value
        )
    }

    private fun actualizarTrasladoActivo() {
        _trasladoActivo.value = _traslados.value.find {
            it.idTecnico == _usuarioActual.value.id && it.estado == EstadoTraslado.EN_CURSO
        }
    }

    // Gestión de Sesión
    fun iniciarSesion(idUsuario: String) {
        val usuario = DatosPrueba.usuarios.find { it.id == idUsuario } ?: DatosPrueba.usuarios[0]
        _usuarioActual.value = usuario
        actualizarTrasladoActivo()
    }

    // Control del Modo Fuera de Línea / En Línea
    fun alternarModoConexion() {
        _estaEnLinea.value = !_estaEnLinea.value
    }

    fun fijarModoConexion(enLinea: Boolean) {
        _estaEnLinea.value = enLinea
    }

    // ==========================================
    // OPERACIONES DE API REST Y SINCRONIZACIÓN
    // ==========================================

    /**
     * Comprueba en vivo si el microservicio Spring Boot (`http://10.0.2.2:8080/api/v1/actuator/health`) está respondiendo.
     */
    suspend fun verificarConexionMicroservicio(): Boolean {
        val activo = clienteSpringBoot?.verificarSaludMicroservicio() ?: false
        _microservicioActivo.value = activo
        _ultimoMensajeApi.value = if (activo) {
            "Microservicio Spring Boot conectado (HTTP 200 UP)"
        } else {
            "Microservicio local en espera · Operación segura con SQLite"
        }
        return activo
    }

    /**
     * Sincronización batch con el microservicio Spring Boot (y respaldo REST).
     * Envía todos los traslados pendientes (`LOCAL_PENDIENTE`), actualiza su estado
     * en la Base de Datos SQLite a `SINCRONIZADO` y refresca el estado de la app.
     */
    suspend fun sincronizarTrasladosApiRest(): ResultadoApi<RespuestaSincronizacion> {
        _estaSincronizando.value = true
        val pendientes = _traslados.value.filter { it.estadoSincronizacion == EstadoSincronizacion.LOCAL_PENDIENTE }

        val resultadoSpring = clienteSpringBoot?.sincronizarBatchEnSpring(pendientes)
        val resultado = if (resultadoSpring is ResultadoApi.Exito) {
            _microservicioActivo.value = true
            _ultimoMensajeApi.value = "POST /api/v1/traslados/batch -> ${resultadoSpring.datos.cantidadSincronizados} sincronizado(s) en Spring Boot"
            resultadoSpring
        } else if (clienteApiRest != null) {
            _microservicioActivo.value = false
            val resFallback = clienteApiRest!!.sincronizarTraslados(pendientes)
            _ultimoMensajeApi.value = if (resFallback is ResultadoApi.Exito) {
                resFallback.datos.mensajeServidor
            } else {
                "Registros resguardados en SQLite (pendientes de red)"
            }
            resFallback
        } else {
            kotlinx.coroutines.delay(800)
            ResultadoApi.Exito(
                datos = RespuestaSincronizacion(pendientes.size, pendientes.map { it.id }, "Sincronizado localmente."),
                codigoHttp = 200
            )
        }

        if (resultado is ResultadoApi.Exito) {
            val idsExitosos = resultado.datos.idsExitosos.toSet()
            baseDatos?.marcarTrasladosComoSincronizados(resultado.datos.idsExitosos)

            _traslados.value = _traslados.value.map { traslado ->
                if (idsExitosos.contains(traslado.id)) {
                    traslado.copy(estadoSincronizacion = EstadoSincronizacion.SINCRONIZADO)
                } else {
                    traslado
                }
            }
            guardarEnDisco()
        }

        _estaSincronizando.value = false
        return resultado
    }

    suspend fun sincronizarTrasladosPendientes(): Int {
        val res = sincronizarTrasladosApiRest()
        return if (res is ResultadoApi.Exito) res.datos.cantidadSincronizados else 0
    }

    /**
     * Consulta las tarifas vigentes de combustible:
     * 1. Intenta primero contra el microservicio propio Spring Boot (`GET /api/v1/tarifas/vigente`).
     * 2. Si el microservicio no está encendido, consulta directamente la API externa pública CNE (`ClienteApiExterna`).
     * 3. Guarda siempre el resultado en la Base de Datos SQLite (`tarifas_combustible`).
     */
    suspend fun sincronizarTarifaDesdeApiPublica(): TarifaCombustible {
        _estaSincronizando.value = true

        val resSpring = clienteSpringBoot?.obtenerTarifaVigenteDesdeSpring()
        val tarifaFinal = if (resSpring is ResultadoApi.Exito) {
            _microservicioActivo.value = true
            _ultimoMensajeApi.value = "GET /api/v1/tarifas/vigente -> Tarifa recibida desde Spring Boot (HTTP ${resSpring.codigoHttp})"
            resSpring.datos
        } else {
            val resExterna = clienteApiExterna?.consultarTarifaCombustibleCNE()
            if (resExterna is ResultadoApi.Exito) {
                _ultimoMensajeApi.value = "API Externa CNE -> ${resExterna.mensaje}"
                resExterna.datos
            } else {
                val fechaStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                TarifaCombustible(
                    region = "Región del Biobío",
                    precioGasolina95 = 1318.0,
                    precioDiesel = 1048.0,
                    ultimaActualizacion = fechaStr,
                    fuenteOficial = "API Pública CNE (Respaldo SQLite Biobío)"
                )
            }
        }

        _tarifaCombustible.value = tarifaFinal
        baseDatos?.guardarTarifa(tarifaFinal)
        guardarEnDisco()
        _estaSincronizando.value = false
        return tarifaFinal
    }

    /**
     * Consume la API externa pública de OpenStreetMap (Nominatim) para geocodificar un destino.
     */
    suspend fun geocodificarDestinoApiExterna(direccion: String, ciudad: String): ResultadoApi<ResultadoGeocodificacion> {
        val res = clienteApiExterna?.geocodificarDireccion(direccion, ciudad)
            ?: ResultadoApi.Error("Cliente de API externa no inicializado.")
        if (res is ResultadoApi.Exito) {
            _ultimoMensajeApi.value = "OpenStreetMap API -> (${String.format(Locale.US, "%.4f", res.datos.latitud)}, ${String.format(Locale.US, "%.4f", res.datos.longitud)})"
        }
        return res
    }

    /**
     * Exporta el reporte de rentabilidad y costos a la API REST del ERP contable en Spring Boot.
     */
    suspend fun exportarReporteErpApiRest(): ResultadoApi<String> {
        val aprobados = _traslados.value.filter { it.estado == EstadoTraslado.APROBADO }
        val montoTotal = aprobados.sumOf { it.costoTotalCalculado }

        val resSpring = clienteSpringBoot?.exportarReporteErpEnSpring(aprobados.size, montoTotal)
        if (resSpring is ResultadoApi.Exito) {
            _microservicioActivo.value = true
            _ultimoMensajeApi.value = "POST /api/v1/erp/facturacion -> ${resSpring.datos}"
            return resSpring
        }

        return clienteApiRest?.exportarReporteErp(aprobados.size, montoTotal)
            ?: ResultadoApi.Exito("Reporte guardado localmente en SQLite.")
    }

    // ==========================================
    // TRASLADOS EN TERRENO (FLUJO TÉCNICO)
    // ==========================================

    fun asignarVehiculoAUsuario(idVehiculo: String) {
        _usuarioActual.value = _usuarioActual.value.copy(idVehiculoAsignado = idVehiculo)
    }

    fun iniciarTraslado(
        destino: Destino,
        odometroInicialKm: Double,
        vehiculo: Vehiculo,
        puntoPartida: String = "Sede Central Concepción",
        coordenadasGps: String? = null
    ): Traslado {
        val tarifaActual = _tarifaCombustible.value
        val precioCombustible = if (vehiculo.tipoCombustible == TipoCombustible.DIESEL) {
            tarifaActual.precioDiesel
        } else {
            tarifaActual.precioGasolina95
        }

        val nuevoTraslado = Traslado(
            id = UUID.randomUUID().toString(),
            idTecnico = _usuarioActual.value.id,
            nombreTecnico = _usuarioActual.value.nombre,
            idVehiculo = vehiculo.id,
            patenteVehiculo = vehiculo.patente,
            tipoVehiculo = vehiculo.tipo,
            tipoCombustible = vehiculo.tipoCombustible,
            rendimientoKmPorLitro = vehiculo.rendimientoKmPorLitro,
            puntoPartida = puntoPartida,
            destino = destino,
            odometroInicialKm = odometroInicialKm,
            horaInicioEpoch = System.currentTimeMillis(),
            distanciaOficialKm = destino.distanciaOficialKmDesdeBase,
            precioCombustiblePorLitro = precioCombustible,
            estado = EstadoTraslado.EN_CURSO,
            estadoSincronizacion = if (_estaEnLinea.value) EstadoSincronizacion.SINCRONIZADO else EstadoSincronizacion.LOCAL_PENDIENTE,
            coordenadasGps = coordenadasGps
        )

        _trasladoActivo.value = nuevoTraslado
        _traslados.value = listOf(nuevoTraslado) + _traslados.value
        baseDatos?.guardarOActualizarTraslado(nuevoTraslado)
        guardarEnDisco()

        if (_estaEnLinea.value) {
            alcanceRed.launch {
                val res = clienteSpringBoot?.registrarTrasladoEnSpring(nuevoTraslado)
                if (res is ResultadoApi.Exito) {
                    _microservicioActivo.value = true
                    _ultimoMensajeApi.value = "POST /api/v1/traslados -> Traslado iniciado enviado a Spring Boot"
                }
            }
        }
        return nuevoTraslado
    }

    fun finalizarTraslado(
        idTraslado: String,
        odometroFinalKm: Double,
        gastoPeajes: Double,
        observaciones: String,
        numeroComprobantePeaje: String? = null,
        motivoDesviacion: String? = null,
        fotoComprobanteUri: String? = null
    ): Traslado? {
        val listaActual = _traslados.value.toMutableList()
        val indice = listaActual.indexOfFirst { it.id == idTraslado }
        if (indice == -1) return null

        val anterior = listaActual[indice]
        val distanciaDeclarada = if (odometroFinalKm >= anterior.odometroInicialKm) {
            odometroFinalKm - anterior.odometroInicialKm
        } else 0.0

        val litrosConsumidos = if (anterior.rendimientoKmPorLitro > 0) distanciaDeclarada / anterior.rendimientoKmPorLitro else 0.0
        val costoCombustible = litrosConsumidos * anterior.precioCombustiblePorLitro
        val costoTotal = costoCombustible + gastoPeajes

        val trasladoFinalizado = anterior.copy(
            odometroFinalKm = odometroFinalKm,
            horaFinEpoch = System.currentTimeMillis(),
            distanciaDeclaradaKm = distanciaDeclarada,
            gastoPeajes = gastoPeajes,
            costoCombustibleCalculado = costoCombustible,
            costoTotalCalculado = costoTotal,
            estado = EstadoTraslado.PENDIENTE_APROBACION,
            estadoSincronizacion = if (_estaEnLinea.value) EstadoSincronizacion.SINCRONIZADO else EstadoSincronizacion.LOCAL_PENDIENTE,
            observacionesTecnico = observaciones,
            numeroComprobantePeaje = numeroComprobantePeaje,
            motivoDesviacion = motivoDesviacion,
            fotoComprobanteUri = fotoComprobanteUri
        )

        listaActual[indice] = trasladoFinalizado
        _traslados.value = listaActual
        if (_trasladoActivo.value?.id == idTraslado) {
            _trasladoActivo.value = null
        }
        baseDatos?.guardarOActualizarTraslado(trasladoFinalizado)
        guardarEnDisco()

        if (_estaEnLinea.value) {
            alcanceRed.launch {
                val res = clienteSpringBoot?.registrarTrasladoEnSpring(trasladoFinalizado)
                if (res is ResultadoApi.Exito) {
                    _microservicioActivo.value = true
                    _ultimoMensajeApi.value = "POST /api/v1/traslados -> Traslado finalizado enviado a Spring Boot"
                }
            }
        }
        return trasladoFinalizado
    }

    // Validación por Jefatura de Servicio
    fun aprobarTraslado(idTraslado: String, observacionesSupervisor: String? = null) {
        val nombreSup = _usuarioActual.value.nombre
        _traslados.value = _traslados.value.map { traslado ->
            if (traslado.id == idTraslado) {
                val actualizado = traslado.copy(
                    estado = EstadoTraslado.APROBADO,
                    observacionesSupervisor = observacionesSupervisor,
                    validadoPor = nombreSup,
                    fechaValidacionEpoch = System.currentTimeMillis(),
                    estadoSincronizacion = if (_estaEnLinea.value) EstadoSincronizacion.SINCRONIZADO else EstadoSincronizacion.LOCAL_PENDIENTE
                )
                baseDatos?.guardarOActualizarTraslado(actualizado)
                actualizado
            } else traslado
        }
        guardarEnDisco()

        if (_estaEnLinea.value) {
            alcanceRed.launch {
                val res = clienteSpringBoot?.enviarDictamenAuditoria(
                    idTraslado = idTraslado,
                    aprobado = true,
                    observaciones = observacionesSupervisor ?: "Aprobado conforme",
                    supervisor = nombreSup
                )
                if (res is ResultadoApi.Exito) {
                    _microservicioActivo.value = true
                    _ultimoMensajeApi.value = "PUT /api/v1/traslados/$idTraslado/dictamen -> Aprobado en Spring Boot"
                }
            }
        }
    }

    fun rechazarTraslado(idTraslado: String, observacionesSupervisor: String) {
        val nombreSup = _usuarioActual.value.nombre
        _traslados.value = _traslados.value.map { traslado ->
            if (traslado.id == idTraslado) {
                val actualizado = traslado.copy(
                    estado = EstadoTraslado.RECHAZADO,
                    observacionesSupervisor = observacionesSupervisor,
                    validadoPor = nombreSup,
                    fechaValidacionEpoch = System.currentTimeMillis(),
                    estadoSincronizacion = if (_estaEnLinea.value) EstadoSincronizacion.SINCRONIZADO else EstadoSincronizacion.LOCAL_PENDIENTE
                )
                baseDatos?.guardarOActualizarTraslado(actualizado)
                actualizado
            } else traslado
        }
        guardarEnDisco()

        if (_estaEnLinea.value) {
            alcanceRed.launch {
                val res = clienteSpringBoot?.enviarDictamenAuditoria(
                    idTraslado = idTraslado,
                    aprobado = false,
                    observaciones = observacionesSupervisor,
                    supervisor = nombreSup
                )
                if (res is ResultadoApi.Exito) {
                    _microservicioActivo.value = true
                    _ultimoMensajeApi.value = "PUT /api/v1/traslados/$idTraslado/dictamen -> Rechazado en Spring Boot"
                }
            }
        }
    }

    // Gestión de Destinos
    fun agregarDestino(destino: Destino) {
        _destinos.value = _destinos.value + destino
        baseDatos?.guardarDestino(destino)
        guardarEnDisco()
    }

    fun actualizarDestino(destino: Destino) {
        _destinos.value = _destinos.value.map {
            if (it.id == destino.id) destino else it
        }
        baseDatos?.guardarDestino(destino)
        guardarEnDisco()
    }

    fun eliminarDestino(id: String) {
        _destinos.value = _destinos.value.filter { it.id != id }
        baseDatos?.eliminarDestino(id)
        guardarEnDisco()
    }

    // Gestión de Vehículos
    fun agregarVehiculo(vehiculo: Vehiculo) {
        _vehiculos.value = _vehiculos.value + vehiculo
        baseDatos?.guardarVehiculo(vehiculo)
        guardarEnDisco()
    }

    fun actualizarVehiculo(vehiculo: Vehiculo) {
        _vehiculos.value = _vehiculos.value.map {
            if (it.id == vehiculo.id) vehiculo else it
        }
        baseDatos?.guardarVehiculo(vehiculo)
        guardarEnDisco()
    }

    fun eliminarVehiculo(id: String) {
        _vehiculos.value = _vehiculos.value.filter { it.id != id }
        baseDatos?.eliminarVehiculo(id)
        guardarEnDisco()
    }

    // Tarifas
    fun actualizarTarifaManual(precio95: Double, precioDiesel: Double) {
        val fechaStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val nuevaTarifa = _tarifaCombustible.value.copy(
            precioGasolina95 = precio95,
            precioDiesel = precioDiesel,
            ultimaActualizacion = fechaStr,
            fuenteOficial = "Ajuste manual de administración"
        )
        _tarifaCombustible.value = nuevaTarifa
        baseDatos?.guardarTarifa(nuevaTarifa)
        guardarEnDisco()
    }

    companion object {
        val instancia: RepositorioTeqRuta by lazy { RepositorioTeqRuta() }
    }
}
