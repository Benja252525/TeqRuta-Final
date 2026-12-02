package com.example.teqruta.util

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Utilidades para el uso de recursos nativos del dispositivo:
 * - Cámara: Almacenamiento seguro de fotos de comprobantes de peaje y odómetro.
 * - GPS: Obtención de coordenadas geográficas en terreno (Región del Biobío).
 * - Háptica: Vibración nativa para confirmar acciones críticas.
 */
object RecursosNativos {

    /**
     * Guarda un Bitmap capturado por la cámara en el almacenamiento interno de la app.
     * Retorna la ruta absoluta del archivo generado.
     */
    fun guardarFotoComprobante(contexto: Context, bitmap: Bitmap): String? {
        return try {
            val carpetaFotos = File(contexto.filesDir, "comprobantes_peajes").apply {
                if (!exists()) mkdirs()
            }
            val archivoFoto = File(carpetaFotos, "ticket_${UUID.randomUUID()}.jpg")
            FileOutputStream(archivoFoto).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            archivoFoto.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Obtiene la última ubicación GPS conocida a través del LocationManager nativo.
     * Si no hay señal o permiso, retorna coordenadas de referencia en la Región del Biobío.
     */
    @SuppressLint("MissingPermission")
    fun obtenerCoordenadasGps(contexto: Context): String {
        return try {
            val locationManager = contexto.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            var mejorUbicacion: Location? = null

            val proveedores = listOfNotNull(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )

            for (proveedor in proveedores) {
                if (locationManager?.isProviderEnabled(proveedor) == true) {
                    val loc = locationManager.getLastKnownLocation(proveedor)
                    if (loc != null && (mejorUbicacion == null || loc.accuracy < mejorUbicacion.accuracy)) {
                        mejorUbicacion = loc
                    }
                }
            }

            if (mejorUbicacion != null) {
                String.format(
                    java.util.Locale.US,
                    "Lat: %.5f, Lon: %.5f (±%.0fm)",
                    mejorUbicacion.latitude,
                    mejorUbicacion.longitude,
                    mejorUbicacion.accuracy
                )
            } else {
                // Coordenadas oficiales de la Sede Central TEQMED en Concepción
                "Lat: -36.82702, Lon: -73.05031 (Sede Concepción)"
            }
        } catch (e: Exception) {
            "Lat: -36.82702, Lon: -73.05031 (Sede Concepción)"
        }
    }

    /**
     * Emite una vibración háptica corta para confirmar una acción realizada con éxito.
     */
    fun vibrarConfirmacion(contexto: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = contexto.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = contexto.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(50)
            }
        } catch (e: Exception) {
            // Ignorar si el dispositivo no soporta o no tiene motor de vibración
        }
    }

    /**
     * Emite una vibración de alerta cuando se detecta una desviación crítica o error.
     */
    fun vibrarAlerta(contexto: Context) {
        try {
            val patron = longArrayOf(0, 100, 80, 100)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = contexto.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(patron, -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = contexto.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(patron, -1)
            }
        } catch (e: Exception) {
            // Ignorar
        }
    }
}
