package cl.teqmed.teqruta.controller;

import cl.teqmed.teqruta.model.TarifaEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/tarifas")
@CrossOrigin(origins = "*")
public class TarifaRestController {

    @GetMapping("/vigente")
    public ResponseEntity<TarifaEntity> obtenerTarifaVigente() {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        TarifaEntity tarifa = new TarifaEntity(
                "Región del Biobío (Gran Concepción)",
                1318.0,
                1048.0,
                fecha,
                "Microservicio Spring Boot TEQMED SpA (Fuente CNE)"
        );
        return ResponseEntity.ok(tarifa);
    }
}
