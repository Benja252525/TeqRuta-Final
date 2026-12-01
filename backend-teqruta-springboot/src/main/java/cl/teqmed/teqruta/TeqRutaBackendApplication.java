package cl.teqmed.teqruta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservicio Backend Spring Boot para TEQMED SpA (TeqRuta).
 * Atiende las solicitudes REST de la aplicación móvil Android:
 * - Sincronización batch de traslados en terreno.
 * - Validación y dictamen de auditoría por supervisores.
 * - Centralización de tarifas vigentes de combustible en Biobío.
 */
@SpringBootApplication
public class TeqRutaBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(TeqRutaBackendApplication.class, args);
        System.out.println(">>> Microservicio Spring Boot TeqRuta iniciado exitosamente en puerto 8080 <<<");
    }
}
