package com.example.teqruta.datos

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.teqruta.modelo.*

/**
 * Base de datos relacional SQLite local para TEQMED SpA (TeqRuta).
 * Implementa almacenamiento persistente de nivel industrial en el dispositivo,
 * asegurando cumplimiento de la restricción de hasta 8 horas sin conexión
 * sin pérdida de datos, operaciones transaccionales y soporte relacional completo.
 */
class BaseDatosTeqRuta(contexto: Context) : SQLiteOpenHelper(
    contexto,
    NOMBRE_BASE_DATOS,
    null,
    VERSION_BASE_DATOS
) {

    companion object {
        const val NOMBRE_BASE_DATOS = "teqruta.db"
        const val VERSION_BASE_DATOS = 2

        // Tabla Traslados
        const val TABLA_TRASLADOS = "traslados"
        const val COL_T_ID = "id"
        const val COL_T_ID_TECNICO = "id_tecnico"
        const val COL_T_NOMBRE_TECNICO = "nombre_tecnico"
        const val COL_T_ID_VEHICULO = "id_vehiculo"
        const val COL_T_PATENTE_VEHICULO = "patente_vehiculo"
        const val COL_T_TIPO_VEHICULO = "tipo_vehiculo"
        const val COL_T_TIPO_COMBUSTIBLE = "tipo_combustible"
        const val COL_T_RENDIMIENTO = "rendimiento_km_l"
        const val COL_T_PUNTO_PARTIDA = "punto_partida"
        const val COL_T_ID_DESTINO = "id_destino"
        const val COL_T_NOMBRE_DESTINO = "nombre_destino"
        const val COL_T_TIPO_INST_DESTINO = "tipo_institucion_destino"
        const val COL_T_CIUDAD_DESTINO = "ciudad_destino"
        const val COL_T_DIRECCION_DESTINO = "direccion_destino"
        const val COL_T_DISTANCIA_OFICIAL = "distancia_oficial_km"
        const val COL_T_PEAJE_OFICIAL_DESTINO = "peaje_oficial_estimado"
        const val COL_T_ODOMETRO_INICIAL = "odometro_inicial"
        const val COL_T_ODOMETRO_FINAL = "odometro_final"
        const val COL_T_HORA_INICIO_EPOCH = "hora_inicio_epoch"
        const val COL_T_HORA_FIN_EPOCH = "hora_fin_epoch"
        const val COL_T_DISTANCIA_DECLARADA = "distancia_declarada_km"
        const val COL_T_GASTO_PEAJES = "gasto_peajes"
        const val COL_T_PRECIO_COMBUSTIBLE_LITRO = "precio_combustible_litro"
        const val COL_T_COSTO_COMBUSTIBLE = "costo_combustible_calculado"
        const val COL_T_COSTO_TOTAL = "costo_total_calculado"
        const val COL_T_ESTADO = "estado"
        const val COL_T_ESTADO_SINC = "estado_sincronizacion"
        const val COL_T_OBS_TECNICO = "observaciones_tecnico"
        const val COL_T_OBS_SUPERVISOR = "observaciones_supervisor"
        const val COL_T_VALIDADO_POR = "validado_por"
        const val COL_T_FECHA_VALIDACION_EPOCH = "fecha_validacion_epoch"
        const val COL_T_NUM_COMPROBANTE = "numero_comprobante_peaje"
        const val COL_T_MOTIVO_DESVIACION = "motivo_desviacion"
        const val COL_T_FOTO_URI = "foto_comprobante_uri"
        const val COL_T_COORDENADAS_GPS = "coordenadas_gps"

        // Tabla Destinos
        const val TABLA_DESTINOS = "destinos"
        const val COL_D_ID = "id"
        const val COL_D_NOMBRE = "nombre"
        const val COL_D_TIPO_INST = "tipo_institucion"
        const val COL_D_CIUDAD = "ciudad"
        const val COL_D_DIRECCION = "direccion"
        const val COL_D_DISTANCIA_BASE = "distancia_oficial_base"
        const val COL_D_PEAJE_ESTIMADO = "peaje_oficial_estimado"

        // Tabla Vehiculos
        const val TABLA_VEHICULOS = "vehiculos"
        const val COL_V_ID = "id"
        const val COL_V_PATENTE = "patente"
        const val COL_V_MARCA_MODELO = "marca_modelo"
        const val COL_V_TIPO = "tipo"
        const val COL_V_TIPO_COMBUSTIBLE = "tipo_combustible"
        const val COL_V_RENDIMIENTO = "rendimiento_km_l"
        const val COL_V_TECNICO_PROPIETARIO = "tecnico_propietario"

        // Tabla Tarifas
        const val TABLA_TARIFAS = "tarifas_combustible"
        const val COL_TAR_ID = "id"
        const val COL_TAR_REGION = "region"
        const val COL_TAR_G95 = "gasolina95"
        const val COL_TAR_DIESEL = "diesel"
        const val COL_TAR_FECHA_STR = "ultima_actualizacion"
        const val COL_TAR_FUENTE = "fuente_oficial"

        // Tabla Usuarios
        const val TABLA_USUARIOS = "usuarios"
        const val COL_U_ID = "id"
        const val COL_U_NOMBRE = "nombre"
        const val COL_U_CORREO = "correo"
        const val COL_U_ROL = "rol"
        const val COL_U_VEHICULO_ASIGNADO = "vehiculo_asignado_id"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Tabla Traslados
        val sqlTraslados = """
            CREATE TABLE $TABLA_TRASLADOS (
                $COL_T_ID TEXT PRIMARY KEY,
                $COL_T_ID_TECNICO TEXT NOT NULL,
                $COL_T_NOMBRE_TECNICO TEXT NOT NULL,
                $COL_T_ID_VEHICULO TEXT NOT NULL,
                $COL_T_PATENTE_VEHICULO TEXT NOT NULL,
                $COL_T_TIPO_VEHICULO TEXT NOT NULL,
                $COL_T_TIPO_COMBUSTIBLE TEXT NOT NULL,
                $COL_T_RENDIMIENTO REAL NOT NULL,
                $COL_T_PUNTO_PARTIDA TEXT NOT NULL,
                $COL_T_ID_DESTINO TEXT NOT NULL,
                $COL_T_NOMBRE_DESTINO TEXT NOT NULL,
                $COL_T_TIPO_INST_DESTINO TEXT NOT NULL,
                $COL_T_CIUDAD_DESTINO TEXT NOT NULL,
                $COL_T_DIRECCION_DESTINO TEXT NOT NULL,
                $COL_T_DISTANCIA_OFICIAL REAL NOT NULL,
                $COL_T_PEAJE_OFICIAL_DESTINO REAL NOT NULL,
                $COL_T_ODOMETRO_INICIAL REAL NOT NULL,
                $COL_T_ODOMETRO_FINAL REAL,
                $COL_T_HORA_INICIO_EPOCH INTEGER NOT NULL,
                $COL_T_HORA_FIN_EPOCH INTEGER,
                $COL_T_DISTANCIA_DECLARADA REAL NOT NULL,
                $COL_T_GASTO_PEAJES REAL NOT NULL,
                $COL_T_PRECIO_COMBUSTIBLE_LITRO REAL NOT NULL,
                $COL_T_COSTO_COMBUSTIBLE REAL NOT NULL,
                $COL_T_COSTO_TOTAL REAL NOT NULL,
                $COL_T_ESTADO TEXT NOT NULL,
                $COL_T_ESTADO_SINC TEXT NOT NULL,
                $COL_T_OBS_TECNICO TEXT NOT NULL,
                $COL_T_OBS_SUPERVISOR TEXT,
                $COL_T_VALIDADO_POR TEXT,
                $COL_T_FECHA_VALIDACION_EPOCH INTEGER,
                $COL_T_NUM_COMPROBANTE TEXT,
                $COL_T_MOTIVO_DESVIACION TEXT,
                $COL_T_FOTO_URI TEXT,
                $COL_T_COORDENADAS_GPS TEXT
            )
        """.trimIndent()
        db.execSQL(sqlTraslados)

        // 2. Tabla Destinos
        val sqlDestinos = """
            CREATE TABLE $TABLA_DESTINOS (
                $COL_D_ID TEXT PRIMARY KEY,
                $COL_D_NOMBRE TEXT NOT NULL,
                $COL_D_TIPO_INST TEXT NOT NULL,
                $COL_D_CIUDAD TEXT NOT NULL,
                $COL_D_DIRECCION TEXT NOT NULL,
                $COL_D_DISTANCIA_BASE REAL NOT NULL,
                $COL_D_PEAJE_ESTIMADO REAL NOT NULL
            )
        """.trimIndent()
        db.execSQL(sqlDestinos)

        // 3. Tabla Vehículos
        val sqlVehiculos = """
            CREATE TABLE $TABLA_VEHICULOS (
                $COL_V_ID TEXT PRIMARY KEY,
                $COL_V_PATENTE TEXT NOT NULL,
                $COL_V_MARCA_MODELO TEXT NOT NULL,
                $COL_V_TIPO TEXT NOT NULL,
                $COL_V_TIPO_COMBUSTIBLE TEXT NOT NULL,
                $COL_V_RENDIMIENTO REAL NOT NULL,
                $COL_V_TECNICO_PROPIETARIO TEXT
            )
        """.trimIndent()
        db.execSQL(sqlVehiculos)

        // 4. Tabla Tarifas
        val sqlTarifas = """
            CREATE TABLE $TABLA_TARIFAS (
                $COL_TAR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TAR_REGION TEXT NOT NULL,
                $COL_TAR_G95 REAL NOT NULL,
                $COL_TAR_DIESEL REAL NOT NULL,
                $COL_TAR_FECHA_STR TEXT NOT NULL,
                $COL_TAR_FUENTE TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(sqlTarifas)

        // 5. Tabla Usuarios
        val sqlUsuarios = """
            CREATE TABLE $TABLA_USUARIOS (
                $COL_U_ID TEXT PRIMARY KEY,
                $COL_U_NOMBRE TEXT NOT NULL,
                $COL_U_CORREO TEXT NOT NULL,
                $COL_U_ROL TEXT NOT NULL,
                $COL_U_VEHICULO_ASIGNADO TEXT
            )
        """.trimIndent()
        db.execSQL(sqlUsuarios)
    }

    override fun onUpgrade(db: SQLiteDatabase, versionAntigua: Int, versionNueva: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_TRASLADOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_DESTINOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_VEHICULOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_TARIFAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_USUARIOS")
        onCreate(db)
    }

    // ==========================================
    // OPERACIONES DE TRASLADOS (CRUD + SYNC)
    // ==========================================

    fun guardarOActualizarTraslado(traslado: Traslado) {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_T_ID, traslado.id)
            put(COL_T_ID_TECNICO, traslado.idTecnico)
            put(COL_T_NOMBRE_TECNICO, traslado.nombreTecnico)
            put(COL_T_ID_VEHICULO, traslado.idVehiculo)
            put(COL_T_PATENTE_VEHICULO, traslado.patenteVehiculo)
            put(COL_T_TIPO_VEHICULO, traslado.tipoVehiculo.name)
            put(COL_T_TIPO_COMBUSTIBLE, traslado.tipoCombustible.name)
            put(COL_T_RENDIMIENTO, traslado.rendimientoKmPorLitro)
            put(COL_T_PUNTO_PARTIDA, traslado.puntoPartida)
            put(COL_T_ID_DESTINO, traslado.destino.id)
            put(COL_T_NOMBRE_DESTINO, traslado.destino.nombre)
            put(COL_T_TIPO_INST_DESTINO, traslado.destino.tipoInstitucion)
            put(COL_T_CIUDAD_DESTINO, traslado.destino.ciudad)
            put(COL_T_DIRECCION_DESTINO, traslado.destino.direccion)
            put(COL_T_DISTANCIA_OFICIAL, traslado.distanciaOficialKm)
            put(COL_T_PEAJE_OFICIAL_DESTINO, traslado.destino.peajeOficialEstimadoIda)
            put(COL_T_ODOMETRO_INICIAL, traslado.odometroInicialKm)
            put(COL_T_ODOMETRO_FINAL, traslado.odometroFinalKm)
            put(COL_T_HORA_INICIO_EPOCH, traslado.horaInicioEpoch)
            put(COL_T_HORA_FIN_EPOCH, traslado.horaFinEpoch)
            put(COL_T_DISTANCIA_DECLARADA, traslado.distanciaDeclaradaKm)
            put(COL_T_GASTO_PEAJES, traslado.gastoPeajes)
            put(COL_T_PRECIO_COMBUSTIBLE_LITRO, traslado.precioCombustiblePorLitro)
            put(COL_T_COSTO_COMBUSTIBLE, traslado.costoCombustibleCalculado)
            put(COL_T_COSTO_TOTAL, traslado.costoTotalCalculado)
            put(COL_T_ESTADO, traslado.estado.name)
            put(COL_T_ESTADO_SINC, traslado.estadoSincronizacion.name)
            put(COL_T_OBS_TECNICO, traslado.observacionesTecnico)
            put(COL_T_OBS_SUPERVISOR, traslado.observacionesSupervisor)
            put(COL_T_VALIDADO_POR, traslado.validadoPor)
            put(COL_T_FECHA_VALIDACION_EPOCH, traslado.fechaValidacionEpoch)
            put(COL_T_NUM_COMPROBANTE, traslado.numeroComprobantePeaje)
            put(COL_T_MOTIVO_DESVIACION, traslado.motivoDesviacion)
            put(COL_T_FOTO_URI, traslado.fotoComprobanteUri)
            put(COL_T_COORDENADAS_GPS, traslado.coordenadasGps)
        }
        db.insertWithOnConflict(TABLA_TRASLADOS, null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun guardarTrasladosEnLote(traslados: List<Traslado>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            traslados.forEach { guardarOActualizarTraslado(it) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerTodosLosTraslados(): List<Traslado> {
        val lista = mutableListOf<Traslado>()
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLA_TRASLADOS,
            null,
            null,
            null,
            null,
            null,
            "$COL_T_HORA_INICIO_EPOCH DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearCursorATraslado(it))
            }
        }
        return lista
    }

    fun obtenerTrasladosPendientesSincronizar(): List<Traslado> {
        val lista = mutableListOf<Traslado>()
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLA_TRASLADOS,
            null,
            "$COL_T_ESTADO_SINC = ?",
            arrayOf(EstadoSincronizacion.LOCAL_PENDIENTE.name),
            null,
            null,
            "$COL_T_HORA_INICIO_EPOCH ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearCursorATraslado(it))
            }
        }
        return lista
    }

    fun marcarTrasladosComoSincronizados(ids: List<String>) {
        if (ids.isEmpty()) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            val valores = ContentValues().apply {
                put(COL_T_ESTADO_SINC, EstadoSincronizacion.SINCRONIZADO.name)
            }
            ids.forEach { id ->
                db.update(TABLA_TRASLADOS, valores, "$COL_T_ID = ?", arrayOf(id))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun mapearCursorATraslado(c: Cursor): Traslado {
        val destino = Destino(
            id = c.getString(c.getColumnIndexOrThrow(COL_T_ID_DESTINO)),
            nombre = c.getString(c.getColumnIndexOrThrow(COL_T_NOMBRE_DESTINO)),
            tipoInstitucion = c.getString(c.getColumnIndexOrThrow(COL_T_TIPO_INST_DESTINO)),
            ciudad = c.getString(c.getColumnIndexOrThrow(COL_T_CIUDAD_DESTINO)),
            direccion = c.getString(c.getColumnIndexOrThrow(COL_T_DIRECCION_DESTINO)),
            distanciaOficialKmDesdeBase = c.getDouble(c.getColumnIndexOrThrow(COL_T_DISTANCIA_OFICIAL)),
            peajeOficialEstimadoIda = c.getDouble(c.getColumnIndexOrThrow(COL_T_PEAJE_OFICIAL_DESTINO))
        )

        val horaFinEpochLong = if (c.isNull(c.getColumnIndexOrThrow(COL_T_HORA_FIN_EPOCH))) null else c.getLong(c.getColumnIndexOrThrow(COL_T_HORA_FIN_EPOCH))
        val odometroFinalLong = if (c.isNull(c.getColumnIndexOrThrow(COL_T_ODOMETRO_FINAL))) null else c.getDouble(c.getColumnIndexOrThrow(COL_T_ODOMETRO_FINAL))
        val fechaValEpochLong = if (c.isNull(c.getColumnIndexOrThrow(COL_T_FECHA_VALIDACION_EPOCH))) null else c.getLong(c.getColumnIndexOrThrow(COL_T_FECHA_VALIDACION_EPOCH))

        return Traslado(
            id = c.getString(c.getColumnIndexOrThrow(COL_T_ID)),
            idTecnico = c.getString(c.getColumnIndexOrThrow(COL_T_ID_TECNICO)),
            nombreTecnico = c.getString(c.getColumnIndexOrThrow(COL_T_NOMBRE_TECNICO)),
            idVehiculo = c.getString(c.getColumnIndexOrThrow(COL_T_ID_VEHICULO)),
            patenteVehiculo = c.getString(c.getColumnIndexOrThrow(COL_T_PATENTE_VEHICULO)),
            tipoVehiculo = runCatching { TipoVehiculo.valueOf(c.getString(c.getColumnIndexOrThrow(COL_T_TIPO_VEHICULO))) }.getOrDefault(TipoVehiculo.EMPRESA),
            tipoCombustible = runCatching { TipoCombustible.valueOf(c.getString(c.getColumnIndexOrThrow(COL_T_TIPO_COMBUSTIBLE))) }.getOrDefault(TipoCombustible.DIESEL),
            rendimientoKmPorLitro = c.getDouble(c.getColumnIndexOrThrow(COL_T_RENDIMIENTO)),
            puntoPartida = c.getString(c.getColumnIndexOrThrow(COL_T_PUNTO_PARTIDA)),
            destino = destino,
            odometroInicialKm = c.getDouble(c.getColumnIndexOrThrow(COL_T_ODOMETRO_INICIAL)),
            odometroFinalKm = odometroFinalLong,
            horaInicioEpoch = c.getLong(c.getColumnIndexOrThrow(COL_T_HORA_INICIO_EPOCH)),
            horaFinEpoch = horaFinEpochLong,
            distanciaDeclaradaKm = c.getDouble(c.getColumnIndexOrThrow(COL_T_DISTANCIA_DECLARADA)),
            distanciaOficialKm = c.getDouble(c.getColumnIndexOrThrow(COL_T_DISTANCIA_OFICIAL)),
            gastoPeajes = c.getDouble(c.getColumnIndexOrThrow(COL_T_GASTO_PEAJES)),
            precioCombustiblePorLitro = c.getDouble(c.getColumnIndexOrThrow(COL_T_PRECIO_COMBUSTIBLE_LITRO)),
            costoCombustibleCalculado = c.getDouble(c.getColumnIndexOrThrow(COL_T_COSTO_COMBUSTIBLE)),
            costoTotalCalculado = c.getDouble(c.getColumnIndexOrThrow(COL_T_COSTO_TOTAL)),
            estado = runCatching { EstadoTraslado.valueOf(c.getString(c.getColumnIndexOrThrow(COL_T_ESTADO))) }.getOrDefault(EstadoTraslado.EN_CURSO),
            estadoSincronizacion = runCatching { EstadoSincronizacion.valueOf(c.getString(c.getColumnIndexOrThrow(COL_T_ESTADO_SINC))) }.getOrDefault(EstadoSincronizacion.LOCAL_PENDIENTE),
            observacionesTecnico = c.getString(c.getColumnIndexOrThrow(COL_T_OBS_TECNICO)),
            observacionesSupervisor = if (c.isNull(c.getColumnIndexOrThrow(COL_T_OBS_SUPERVISOR))) null else c.getString(c.getColumnIndexOrThrow(COL_T_OBS_SUPERVISOR)),
            validadoPor = if (c.isNull(c.getColumnIndexOrThrow(COL_T_VALIDADO_POR))) null else c.getString(c.getColumnIndexOrThrow(COL_T_VALIDADO_POR)),
            fechaValidacionEpoch = fechaValEpochLong,
            numeroComprobantePeaje = if (c.isNull(c.getColumnIndexOrThrow(COL_T_NUM_COMPROBANTE))) null else c.getString(c.getColumnIndexOrThrow(COL_T_NUM_COMPROBANTE)),
            motivoDesviacion = if (c.isNull(c.getColumnIndexOrThrow(COL_T_MOTIVO_DESVIACION))) null else c.getString(c.getColumnIndexOrThrow(COL_T_MOTIVO_DESVIACION)),
            fotoComprobanteUri = if (c.isNull(c.getColumnIndexOrThrow(COL_T_FOTO_URI))) null else c.getString(c.getColumnIndexOrThrow(COL_T_FOTO_URI)),
            coordenadasGps = if (c.isNull(c.getColumnIndexOrThrow(COL_T_COORDENADAS_GPS))) null else c.getString(c.getColumnIndexOrThrow(COL_T_COORDENADAS_GPS))
        )
    }

    // ==========================================
    // OPERACIONES DE DESTINOS
    // ==========================================

    fun guardarDestino(destino: Destino) {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_D_ID, destino.id)
            put(COL_D_NOMBRE, destino.nombre)
            put(COL_D_TIPO_INST, destino.tipoInstitucion)
            put(COL_D_CIUDAD, destino.ciudad)
            put(COL_D_DIRECCION, destino.direccion)
            put(COL_D_DISTANCIA_BASE, destino.distanciaOficialKmDesdeBase)
            put(COL_D_PEAJE_ESTIMADO, destino.peajeOficialEstimadoIda)
        }
        db.insertWithOnConflict(TABLA_DESTINOS, null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun guardarDestinosEnLote(destinos: List<Destino>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            destinos.forEach { guardarDestino(it) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun eliminarDestino(id: String) {
        writableDatabase.delete(TABLA_DESTINOS, "$COL_D_ID = ?", arrayOf(id))
    }

    fun obtenerTodosLosDestinos(): List<Destino> {
        val lista = mutableListOf<Destino>()
        val db = readableDatabase
        val cursor = db.query(TABLA_DESTINOS, null, null, null, null, null, "$COL_D_NOMBRE ASC")
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Destino(
                        id = it.getString(it.getColumnIndexOrThrow(COL_D_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(COL_D_NOMBRE)),
                        tipoInstitucion = it.getString(it.getColumnIndexOrThrow(COL_D_TIPO_INST)),
                        ciudad = it.getString(it.getColumnIndexOrThrow(COL_D_CIUDAD)),
                        direccion = it.getString(it.getColumnIndexOrThrow(COL_D_DIRECCION)),
                        distanciaOficialKmDesdeBase = it.getDouble(it.getColumnIndexOrThrow(COL_D_DISTANCIA_BASE)),
                        peajeOficialEstimadoIda = it.getDouble(it.getColumnIndexOrThrow(COL_D_PEAJE_ESTIMADO))
                    )
                )
            }
        }
        return lista
    }

    // ==========================================
    // OPERACIONES DE VEHICULOS
    // ==========================================

    fun guardarVehiculo(vehiculo: Vehiculo) {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_V_ID, vehiculo.id)
            put(COL_V_PATENTE, vehiculo.patente)
            put(COL_V_MARCA_MODELO, vehiculo.marcaModelo)
            put(COL_V_TIPO, vehiculo.tipo.name)
            put(COL_V_TIPO_COMBUSTIBLE, vehiculo.tipoCombustible.name)
            put(COL_V_RENDIMIENTO, vehiculo.rendimientoKmPorLitro)
            put(COL_V_TECNICO_PROPIETARIO, vehiculo.nombreTecnicoPropietario)
        }
        db.insertWithOnConflict(TABLA_VEHICULOS, null, valores, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun guardarVehiculosEnLote(vehiculos: List<Vehiculo>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            vehiculos.forEach { guardarVehiculo(it) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun eliminarVehiculo(id: String) {
        writableDatabase.delete(TABLA_VEHICULOS, "$COL_V_ID = ?", arrayOf(id))
    }

    fun obtenerTodosLosVehiculos(): List<Vehiculo> {
        val lista = mutableListOf<Vehiculo>()
        val db = readableDatabase
        val cursor = db.query(TABLA_VEHICULOS, null, null, null, null, null, "$COL_V_PATENTE ASC")
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Vehiculo(
                        id = it.getString(it.getColumnIndexOrThrow(COL_V_ID)),
                        patente = it.getString(it.getColumnIndexOrThrow(COL_V_PATENTE)),
                        marcaModelo = it.getString(it.getColumnIndexOrThrow(COL_V_MARCA_MODELO)),
                        tipo = runCatching { TipoVehiculo.valueOf(it.getString(it.getColumnIndexOrThrow(COL_V_TIPO))) }.getOrDefault(TipoVehiculo.EMPRESA),
                        tipoCombustible = runCatching { TipoCombustible.valueOf(it.getString(it.getColumnIndexOrThrow(COL_V_TIPO_COMBUSTIBLE))) }.getOrDefault(TipoCombustible.DIESEL),
                        rendimientoKmPorLitro = it.getDouble(it.getColumnIndexOrThrow(COL_V_RENDIMIENTO)),
                        nombreTecnicoPropietario = if (it.isNull(it.getColumnIndexOrThrow(COL_V_TECNICO_PROPIETARIO))) null else it.getString(it.getColumnIndexOrThrow(COL_V_TECNICO_PROPIETARIO))
                    )
                )
            }
        }
        return lista
    }

    // ==========================================
    // OPERACIONES DE TARIFAS DE COMBUSTIBLE
    // ==========================================

    fun guardarTarifa(tarifa: TarifaCombustible) {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_TAR_REGION, tarifa.region)
            put(COL_TAR_G95, tarifa.precioGasolina95)
            put(COL_TAR_DIESEL, tarifa.precioDiesel)
            put(COL_TAR_FECHA_STR, tarifa.ultimaActualizacion)
            put(COL_TAR_FUENTE, tarifa.fuenteOficial)
        }
        db.insert(TABLA_TARIFAS, null, valores)
    }

    fun obtenerUltimaTarifa(): TarifaCombustible? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_TARIFAS,
            null,
            null,
            null,
            null,
            null,
            "$COL_TAR_ID DESC",
            "1"
        )
        cursor.use {
            if (it.moveToFirst()) {
                return TarifaCombustible(
                    region = it.getString(it.getColumnIndexOrThrow(COL_TAR_REGION)),
                    precioGasolina95 = it.getDouble(it.getColumnIndexOrThrow(COL_TAR_G95)),
                    precioDiesel = it.getDouble(it.getColumnIndexOrThrow(COL_TAR_DIESEL)),
                    ultimaActualizacion = it.getString(it.getColumnIndexOrThrow(COL_TAR_FECHA_STR)),
                    fuenteOficial = it.getString(it.getColumnIndexOrThrow(COL_TAR_FUENTE))
                )
            }
        }
        return null
    }

    // ==========================================
    // OPERACIONES DE USUARIOS
    // ==========================================

    fun guardarUsuariosEnLote(usuarios: List<Usuario>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            usuarios.forEach { u ->
                val valores = ContentValues().apply {
                    put(COL_U_ID, u.id)
                    put(COL_U_NOMBRE, u.nombre)
                    put(COL_U_CORREO, u.correo)
                    put(COL_U_ROL, u.rol.name)
                    put(COL_U_VEHICULO_ASIGNADO, u.idVehiculoAsignado)
                }
                db.insertWithOnConflict(TABLA_USUARIOS, null, valores, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerTodosLosUsuarios(): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        val db = readableDatabase
        val cursor = db.query(TABLA_USUARIOS, null, null, null, null, null, "$COL_U_NOMBRE ASC")
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Usuario(
                        id = it.getString(it.getColumnIndexOrThrow(COL_U_ID)),
                        nombre = it.getString(it.getColumnIndexOrThrow(COL_U_NOMBRE)),
                        correo = it.getString(it.getColumnIndexOrThrow(COL_U_CORREO)),
                        rol = runCatching { RolUsuario.valueOf(it.getString(it.getColumnIndexOrThrow(COL_U_ROL))) }.getOrDefault(RolUsuario.TECNICO),
                        idVehiculoAsignado = if (it.isNull(it.getColumnIndexOrThrow(COL_U_VEHICULO_ASIGNADO))) null else it.getString(it.getColumnIndexOrThrow(COL_U_VEHICULO_ASIGNADO))
                    )
                )
            }
        }
        return lista
    }

    /**
     * Retorna la cantidad total de registros almacenados en la base de datos local SQLite.
     */
    fun contarTotalRegistrosLocales(): Int {
        val db = readableDatabase
        var total = 0
        arrayOf(TABLA_TRASLADOS, TABLA_DESTINOS, TABLA_VEHICULOS, TABLA_TARIFAS, TABLA_USUARIOS).forEach { tabla ->
            val c = db.rawQuery("SELECT COUNT(*) FROM $tabla", null)
            c.use {
                if (it.moveToFirst()) total += it.getInt(0)
            }
        }
        return total
    }
}
