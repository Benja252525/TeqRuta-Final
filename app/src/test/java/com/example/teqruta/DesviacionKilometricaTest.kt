package com.example.teqruta

import com.example.teqruta.modelo.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el algoritmo de detección de discrepancias y desvíos de ruta.
 * Compara el kilometraje declarado vía odómetro contra la distancia oficial del catastro.
 */
class DesviacionKilometricaTest {

    private val destinoChillan = Destino(
        id = "d5",
        nombre = "Hospital Clínico Herminda Martín",
        tipoInstitucion = "Hospital",
        ciudad = "Chillán",
        direccion = "Francisco Ramírez 10",
        distanciaOficialKmDesdeBase = 102.0,
        peajeOficialEstimadoIda = 4900.0
    )

    @Test
    fun trasladoConDesviacionMenorAl15PorCiento_noEsCritica() {
        // Distancia oficial 102 km, declarado 108 km -> Desvío = 5.88%
        val traslado = Traslado(
            id = "t1",
            idTecnico = "u1",
            nombreTecnico = "Juan Pérez",
            idVehiculo = "v1",
            patenteVehiculo = "CJ-WP-82",
            tipoVehiculo = TipoVehiculo.EMPRESA,
            tipoCombustible = TipoCombustible.DIESEL,
            rendimientoKmPorLitro = 15.5,
            destino = destinoChillan,
            odometroInicialKm = 10000.0,
            odometroFinalKm = 10108.0,
            distanciaDeclaradaKm = 108.0,
            distanciaOficialKm = 102.0
        )

        val diferencia = traslado.diferenciaKm
        val porcentajeDesviacion = traslado.porcentajeDesviacion
        val esCritica = traslado.esDesviacionCritica

        assertEquals(6.0, diferencia, 0.01)
        assertEquals(5.88, porcentajeDesviacion, 0.05)
        assertFalse("Desvío del 5.88% no debe ser considerado crítico", esCritica)
    }

    @Test
    fun trasladoConDesviacionSuperiorAl15PorCiento_esDesviacionCritica() {
        // Distancia oficial 102 km, declarado 135 km -> Desvío = 32.35%
        val traslado = Traslado(
            id = "t2",
            idTecnico = "u1",
            nombreTecnico = "Juan Pérez",
            idVehiculo = "v1",
            patenteVehiculo = "CJ-WP-82",
            tipoVehiculo = TipoVehiculo.EMPRESA,
            tipoCombustible = TipoCombustible.DIESEL,
            rendimientoKmPorLitro = 15.5,
            destino = destinoChillan,
            odometroInicialKm = 10000.0,
            odometroFinalKm = 10135.0,
            distanciaDeclaradaKm = 135.0,
            distanciaOficialKm = 102.0
        )

        val porcentaje = traslado.porcentajeDesviacion
        val esCritica = traslado.esDesviacionCritica

        assertEquals(32.35, porcentaje, 0.05)
        assertTrue("Desvío del 32.35% (>15%) debe ser marcado como crítico", esCritica)
    }

    @Test
    fun trasladoConMenosKilometrosQueElOficial_porcentajeEsCeroONegativo() {
        // Declarado 100 km, oficial 102 km -> Diferencia negativa (-2 km)
        val traslado = Traslado(
            id = "t3",
            idTecnico = "u1",
            nombreTecnico = "Juan Pérez",
            idVehiculo = "v1",
            patenteVehiculo = "CJ-WP-82",
            tipoVehiculo = TipoVehiculo.EMPRESA,
            tipoCombustible = TipoCombustible.DIESEL,
            rendimientoKmPorLitro = 15.5,
            destino = destinoChillan,
            odometroInicialKm = 10000.0,
            odometroFinalKm = 10100.0,
            distanciaDeclaradaKm = 100.0,
            distanciaOficialKm = 102.0
        )

        assertEquals(-2.0, traslado.diferenciaKm, 0.01)
        assertEquals(-1.96, traslado.porcentajeDesviacion, 0.05)
        assertFalse(traslado.esDesviacionCritica)
    }
}
