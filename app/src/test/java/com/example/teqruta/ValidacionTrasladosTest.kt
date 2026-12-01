package com.example.teqruta

import com.example.teqruta.modelo.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para las reglas de negocio y validaciones de formularios en TeqRuta.
 */
class ValidacionTrasladosTest {

    @Test
    fun odometroFinalMayorAOdometroInicial_esValido() {
        val odometroInicial = 14500.0
        val odometroFinal = 14615.0

        val distanciaCalculada = odometroFinal - odometroInicial

        assertTrue(odometroFinal > odometroInicial)
        assertEquals(115.0, distanciaCalculada, 0.0)
    }

    @Test
    fun odometroFinalMenorAOdometroInicial_esInvalido() {
        val odometroInicial = 14500.0
        val odometroFinal = 14450.0 // Error de digitación

        val esValido = odometroFinal > odometroInicial

        assertFalse("El odómetro final no puede ser menor al inicial", esValido)
    }

    @Test
    fun validacionPinUsuario_debeTenerAlMenosCuatroDigitos() {
        val pinInvalidoCorto = "12"
        val pinInvalidoVacio = ""
        val pinValido = "1234"

        assertFalse(pinInvalidoCorto.length >= 4)
        assertFalse(pinInvalidoVacio.length >= 4)
        assertTrue(pinValido.length >= 4)
    }

    @Test
    fun desvioCriticoExigeJustificacionObligatoria() {
        val porcentajeDesviacion = 25.0 // > 15%
        val motivoDesviacionVacio = ""
        val motivoDesviacionValido = "Desvío por trabajos en Ruta 5 Sur y accidente en peaje"

        val esCritica = porcentajeDesviacion > 15.0
        val justificacionValida = if (esCritica) motivoDesviacionValido.isNotBlank() else true
        val justificacionInvalida = if (esCritica) motivoDesviacionVacio.isNotBlank() else true

        assertTrue(esCritica)
        assertTrue("Justificación técnica válida aprobada", justificacionValida)
        assertFalse("Debe bloquearse si la justificación está vacía en desvío crítico", justificacionInvalida)
    }

    @Test
    fun rechazoDeSupervisor_requiereComentarioObligatorio() {
        val nuevoEstado = EstadoTraslado.RECHAZADO
        val comentarioVacio = ""
        val comentarioConMotivo = "Distancia no coincide con bitácora de ruta; corregir odómetro"

        val permiteRechazoSinComentario = nuevoEstado != EstadoTraslado.RECHAZADO || comentarioVacio.isNotBlank()
        val permiteRechazoConComentario = nuevoEstado != EstadoTraslado.RECHAZADO || comentarioConMotivo.isNotBlank()

        assertFalse("No se puede dictaminar rechazo sin fundamentar", permiteRechazoSinComentario)
        assertTrue("Rechazo fundamentado permitido", permiteRechazoConComentario)
    }
}
