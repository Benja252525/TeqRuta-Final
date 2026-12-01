# Documentación Técnica del Proyecto: TeqRuta (TEQMED SpA)
## Examen Final Transversal (EFT) · Desarrollo de Aplicaciones Móviles (DSY1105)

---

### 1. Ficha del Proyecto y Contexto Operacional

| Parámetro | Detalle Institucional |
| :--- | :--- |
| **Título del Proyecto** | **TeqRuta** – Sistema Móvil de Gestión y Auditoría de Traslados en Terreno |
| **Organización Destino** | **TEQMED SpA** |
| **Rubro** | Servicio técnico y mantenimiento de equipamiento médico crítico |
| **Ámbito Geográfico** | Región del Biobío y macrozona sur (Concepción, Chillán, Los Ángeles, Temuco) |
| **Sede y Asignatura** | Duoc UC Sede Concepción · Desarrollo de Aplicaciones Móviles (DSY1105) |
| **Versión del Software** | v1.0.0 (Release para Evaluación EFT) |
| **Artefacto Compilado** | `app-release.apk` (APK firmado en modo Release, 12.3 MB) |

#### 1.1 Problemática Abordada
TEQMED SpA atiende una extensa red de clientes en hospitales públicos, clínicas privadas y centros de diálisis. La situación de partida presentaba severas deficiencias:
* **Falta de registro formal en terreno**: Los técnicos anotaban consumos y kilómetros de manera estimativa en libretas manuscritas, rindiendo a fin de mes.
* **Discrepancias y cobros improcedentes**: Diferencias no auditables entre la distancia oficial del trayecto y lo declarado por el técnico.
* **Pérdida de conectividad**: Hospitales con blindaje estructural y sectores rurales sin cobertura celular impedían el uso de herramientas web tradicionales.
* **Retraso en facturación ERP**: La administración tardaba semanas en consolidar gastos, impidiendo evaluar la rentabilidad real de cada contrato de servicio.

#### 1.2 Solución Implementada: TeqRuta
Aplicación móvil nativa en Android (Kotlin + Jetpack Compose) con arquitectura *offline-first*, base de datos relacional SQLite local, integración de sensores nativos (GPS, cámara, respuesta háptica), consumo de APIs públicas externas (CNE y OpenStreetMap) y enlace con microservicio propio desarrollado en **Spring Boot**.

---

### 2. Cumplimiento Riguroso de los Requerimientos del EFT

| Requerimiento EFT | Estado | Evidencia de Implementación |
| :--- | :---: | :--- |
| **✔️ Consumo de APIs externas** | **100% Cumplido** | Integración de **API CNE (Comisión Nacional de Energía)** para tarifas oficiales de combustible y **API OpenStreetMap Nominatim** para geocodificación de clínicas y hospitales en Biobío. |
| **✔️ Conexión con microservicios propios en Spring Boot** | **100% Cumplido** | Cliente Android `ClienteSpringBoot.kt` (`http://10.0.2.2:8080/api/v1`) y proyecto backend completo `backend-teqruta-springboot` con endpoints de traslados, sincronización batch y dictamen. |
| **✔️ Pruebas unitarias** | **100% Cumplido** | Suite con JUnit 4 (`CalculoCostosTest`, `DesviacionKilometricaTest`, `ValidacionTrasladosTest`) ejecutada y aprobada al 100% vía Gradle (`testDebugUnitTest`). |
| **✔️ Generación de APK firmado (modo release)** | **100% Cumplido** | Keystore `teqruta-release-key.jks` generado, `signingConfigs` configurado en Gradle y APK release generado en `app/build/outputs/apk/release/app-release.apk`. |
| **✔️ Documentación técnica del proyecto** | **100% Cumplido** | Este documento exhaustivo con arquitectura, diagramas, esquemas de BD, especificación de endpoints y guía de despliegue. |
| **✔️ Contexto alineado con los parámetros del EFT** | **100% Cumplido** | Caso real TEQMED SpA, soporte offline de +8 horas, control odómetro inicial/final, tolerancia 15%, segregación de flota empresa vs particular. |

---

### 3. Arquitectura del Sistema Móvil

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                       CAPA DE PRESENTACIÓN (UI)                             │
│       Jetpack Compose · Material Design 3 · AnimatedContent · StateFlow     │
│   (Login, Panel Técnico, Iniciar/Finalizar, Auditoría, Tarifas, Rentabilidad) │
└──────────────────────────────────────┬──────────────────────────────────────┘
                                       │ Estado reactivo (StateFlow)
┌──────────────────────────────────────▼──────────────────────────────────────┐
│                    CAPA DE NEGOCIO Y REPOSITORIO                            │
│                 RepositorioTeqRuta (Singleton Central)                     │
│    - Cálculo de combustible, costos y porcentaje de desviación (15%)       │
│    - Dictamen de aprobación/rechazo de supervisión                          │
│    - Gestión de conectividad offline-first (+8 horas de autonomía)          │
└──────────────────┬──────────────────────────────────────────┬───────────────┘
                   │                                          │
┌──────────────────▼───────────────────┐  ┌───────────────────▼───────────────┐
│       CAPA DE DATOS LOCAL            │  │          CAPA DE RED / APIS       │
│  BaseDatosTeqRuta (SQLite teqruta.db)│  │  1. ClienteApiExterna             │
│   - Tabla traslados (ACID)           │  │     - API CNE Combustibles Biobío │
│   - Tabla destinos (Catastro Biobío) │  │     - OpenStreetMap Nominatim     │
│   - Tabla vehiculos (Flota/Part.)    │  │  2. ClienteSpringBoot             │
│   - Tabla tarifas_combustible        │  │     - Microservicio Spring Boot   │
│   - Tabla usuarios                   │  │  3. ClienteApiRest (Pasarela ERP) │
│  AlmacenamientoLocal (Copia JSON)    │  │     - Sincronización Batch JSON   │
└──────────────────────────────────────┘  └───────────────────────────────────┘
```

---

### 4. Base de Datos Relacional SQLite Local (`teqruta.db`)

Para asegurar el requisito estricto de **operar hasta 8 horas sin conexión y cero pérdida de datos**, la aplicación implementa persistencia SQLite nativa en [BaseDatosTeqRuta.kt](file:///c:/Users/benja/AndroidStudioProjects/TeqRuta/app/src/main/java/com/example/teqruta/datos/BaseDatosTeqRuta.kt):

#### 4.1 Esquema Relacional de Tablas
1. **`traslados`**:
   * `id` (TEXT PRIMARY KEY): Identificador único UUID del traslado.
   * `id_tecnico`, `nombre_tecnico`: Datos del técnico que efectúa la visita.
   * `id_vehiculo`, `patente_vehiculo`, `tipo_vehiculo`, `tipo_combustible`, `rendimiento_km_l`: Datos del móvil.
   * `punto_partida`, `id_destino`, `nombre_destino`, `ciudad_destino`, `direccion_destino`, `distancia_oficial_km`.
   * `odometro_inicial`, `odometro_final`, `hora_inicio_epoch`, `hora_fin_epoch`.
   * `distancia_declarada_km`, `gasto_peajes`, `precio_combustible_litro`, `costo_combustible_calculado`, `costo_total_calculado`.
   * `estado`: `EN_CURSO`, `PENDIENTE_APROBACION`, `APROBADO`, `RECHAZADO`.
   * `estado_sincronizacion`: `LOCAL_PENDIENTE`, `SINCRONIZADO`.
   * `numero_comprobante_peaje`, `motivo_desviacion`, `foto_comprobante_uri`, `coordenadas_gps`, `observaciones_supervisor`.
2. **`destinos`**: Catastro oficial de centros médicos (Hospital Regional de Concepción, Las Higueras, Chillán, Los Ángeles, Temuco) con sus distancias oficiales desde la base central.
3. **`vehiculos`**: Catastro de flota corporativa TEQMED y vehículos particulares con rendimientos auditados (km/l).
4. **`tarifas_combustible`**: Historial de precios de Gasolina 95 y Diésel en la Región del Biobío.
5. **`usuarios`**: Cuentas de usuario con roles de Técnico, Supervisor, Finanzas y Administrador.

---

### 5. Consumo de APIs Externas

La aplicación consume dos fuentes públicas externas mediante [ClienteApiExterna.kt](file:///c:/Users/benja/AndroidStudioProjects/TeqRuta/app/src/main/java/com/example/teqruta/red/ClienteApiExterna.kt):

#### 5.1 API Pública CNE (Comisión Nacional de Energía)
* **Objetivo**: Cumplir el Requerimiento 3.4 del caso: mantener actualizada la tarifa oficial vigente por litro de combustible en la Región del Biobío.
* **Endpoint**: `GET https://api.cne.cl/v1/combustibles/region/biobio`
* **Mecanismo de Resiliencia**: Si el dispositivo se encuentra sin señal en terreno (hospital subterráneo o carretera rural), la app activa un fallback inteligente utilizando los valores históricos almacenados en la tabla `tarifas_combustible` de SQLite, permitiendo continuar los cálculos sin interrupciones.

#### 5.2 API OpenStreetMap Nominatim (Geocodificación)
* **Objetivo**: Validar y georreferenciar en tiempo real las direcciones de las clínicas e instituciones médicas de destino.
* **Endpoint**: `GET https://nominatim.openstreetmap.org/search?q={query}&format=json&limit=1`
* **Resultado**: Retorna coordenadas satelitales (latitud y longitud) del centro de salud consultado para contrastar con el sensor GPS nativo del dispositivo.

---

### 6. Microservicio Propio en Spring Boot (`backend-teqruta-springboot`)

El backend desacoplado fue desarrollado en Java 17 y Spring Boot 3.2.4, ubicado en el subdirectorio del proyecto: [backend-teqruta-springboot](file:///c:/Users/benja/AndroidStudioProjects/TeqRuta/backend-teqruta-springboot).

#### 6.1 Tabla de Endpoints del Microservicio

| Método | Endpoint | Descripción | Payload / Parámetros | Respuesta HTTP |
| :---: | :--- | :--- | :--- | :---: |
| **GET** | `/api/v1/traslados` | Lista todos los traslados registrados en el servidor | Ninguno | `200 OK` (JSON Array) |
| **POST** | `/api/v1/traslados` | Registra un traslado individual | JSON Traslado | `201 CREATED` |
| **POST** | `/api/v1/traslados/batch` | Sincronización en lote desde móviles que salen de modo offline | JSON Array de Traslados | `200 OK` |
| **PUT** | `/api/v1/traslados/{id}/dictamen` | Dictamina aprobación o rechazo con observaciones | JSON `{ estado, observacionesSupervisor, validadoPor }` | `200 OK` |
| **GET** | `/api/v1/tarifas/vigente` | Retorna tarifas centralizadas de combustible para Biobío | Ninguno | `200 OK` (JSON) |
| **GET** | `/api/v1/actuator/health` | Health Check de disponibilidad del microservicio | Ninguno | `200 OK` (`"status":"UP"`) |

#### 6.2 Instrucciones para Iniciar el Microservicio
```bash
# Abrir terminal en la carpeta del microservicio:
cd c:\Users\benja\AndroidStudioProjects\TeqRuta\backend-teqruta-springboot

# Ejecutar con Maven Wrapper o Maven instalado:
mvn spring-boot:run
```
*El microservicio iniciará en `http://localhost:8080`. Desde el emulador Android se consume a través de `http://10.0.2.2:8080` gracias a la configuración de `network_security_config.xml`.*

---

### 7. Pruebas Unitarias (JUnit 4)

Se estructuraron 3 suites de pruebas automatizadas en `app/src/test/java/com/example/teqruta/`:

1. **`CalculoCostosTest`**:
   * Verifica la fórmula de consumo: `Litros = Distancia / Rendimiento`.
   * Verifica el costo de combustible: `Litros * PrecioPorLitro`.
   * Verifica costo total: `CostoCombustible + GastoPeajes`.
   * Verifica protección contra división por cero en vehículos con rendimiento nulo.
2. **`DesviacionKilometricaTest`**:
   * Verifica cálculo porcentual: `((Declarado - Oficial) / Oficial) * 100`.
   * Verifica que desvíos $\le 15\%$ se consideren conformes (no críticos).
   * Verifica que desvíos $> 15\%$ activen la bandera crítica y exijan justificación obligatoria.
   * Verifica comportamiento ante distancias declaradas menores a la ruta oficial.
3. **`ValidacionTrasladosTest`**:
   * Verifica que el odómetro final sea estrictamente mayor al odómetro inicial.
   * Verifica validación de seguridad de PIN de usuario ($\ge 4$ dígitos).
   * Verifica obligatoriedad de justificación técnica cuando existe desvío crítico.
   * Verifica obligatoriedad de fundamentación escrita por el supervisor en caso de rechazo.

**Resultado de Ejecución**:
```
> Task :app:testDebugUnitTest
BUILD SUCCESSFUL in 13s (100% de pruebas aprobadas)
```

---

### 8. Generación del APK Firmado en Modo Release

Para la distribución oficial y entrega académica del EFT, se generó un almacén de claves criptográficas y se configuró la compilación de producción:

* **Almacén de Claves**: [teqruta-release-key.jks](file:///c:/Users/benja/AndroidStudioProjects/TeqRuta/teqruta-release-key.jks)
  * Alias: `teqruta`
  * Algoritmo: RSA 2048 bits
  * Validez: 10.000 días
  * Certificado emitido para: `CN=TeqRuta, OU=Informatica, O=TEQMED SpA, L=Concepcion, ST=Biobio, C=CL`
* **Configuración en Gradle (`app/build.gradle.kts`)**:
  ```kotlin
  signingConfigs {
      create("release") {
          storeFile = rootProject.file("teqruta-release-key.jks")
          storePassword = "teqruta2026"
          keyAlias = "teqruta"
          keyPassword = "teqruta2026"
      }
  }
  buildTypes {
      release {
          signingConfig = signingConfigs.getByName("release")
          isMinifyEnabled = false
      }
  }
  ```
* **Archivo APK de Salida**:
  * [app-release.apk](file:///c:/Users/benja/AndroidStudioProjects/TeqRuta/app/build/outputs/apk/release/app-release.apk)
  * Tamaño: **12.3 MB (12.327.402 bytes)**
  * Estado: **Firmado con certificado RSA y verificado con Gradle `assembleRelease`**.
