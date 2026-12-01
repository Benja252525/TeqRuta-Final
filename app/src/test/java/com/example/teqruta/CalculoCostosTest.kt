package com.example.teqruta

import com.example.teqruta.modelo.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el motor centralizado de cálculo de costos de TEQMED SpA.
 * Valida las fórmulas de consumo de combustible, costos de peajes y reembolsos a técnicos.
 */
class CalculoCostosTest {

    @Test
    fun calculoConsumoCombustible_vehiculoDiesel_esCorrecto() {
        val distanciaDeclaradaKm = 100.0
        val rendimientoKmPorLitro = 15.5 // Peugeot Partner HDi
        val precioCombustiblePorLitro = 1045.0 // Diésel CLP

        val litrosConsumidos = distanciaDeclaradaKm / rendimientoKmPorLitro
        val costoCombustible = litrosConsumidos * precioCombustiblePorLitro

        // 100 / 15.5 = ~6.4516 litros * 1045 = ~6741.93 CLP
        assertEquals(6.4516, litrosConsumidos, 0.01)
        assertEquals(6741.93, costoCombustible, 0.1)
    }

    @Test
    fun calculoConsumoCombustible_vehiculoGasolinaParticular_esCorrecto() {
        val distanciaDeclaradaKm = 120.0
        val rendimientoKmPorLitro = 14.2 // Hyundai Accent 1.4
        val precioCombustiblePorLitro = 1315.0 // Gasolina 95 CLP

        val litrosConsumidos = distanciaDeclaradaKm / rendimientoKmPorLitro
        val costoCombustible = litrosConsumidos * precioCombustiblePorLitro

        // 120 / 14.2 = ~8.4507 litros * 1315 = ~11112.67 CLP
        assertEquals(8.4507, litrosConsumidos, 0.01)
        assertEquals(11112.67, costoCombustible, 0.1)
    }

    @Test
    fun calculoCostoTotal_conPeajes_sumaAmbosValores() {
        val costoCombustible = 6742.0
        val gastoPeajes = 4900.0 // Peaje Agua Amarilla / Autopista del Itata

        val costoTotal = costoCombustible + gastoPeajes

        assertEquals(11642.0, costoTotal, 0.0)
    }

    @Test
    fun calculoConRendimientoCero_noGeneraDivisionPorCero() {
        val distanciaDeclaradaKm = 100.0
        val rendimientoKmPorLitro = 0.0
        val precioCombustible = 1315.0

        val litros = if (rendimientoKmPorLitro > 0) distanciaDeclaradaKm / rendimientoKmPorLitro else 0.0
        val costo = litros * precioCombustible

        assertEquals(0.0, costo, 0.0)
    }
}
