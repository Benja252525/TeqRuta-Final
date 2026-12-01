package cl.teqmed.teqruta.controller;

import cl.teqmed.teqruta.model.TrasladoEntity;
import cl.teqmed.teqruta.repository.TrasladoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/traslados")
@CrossOrigin(origins = "*")
public class TrasladoRestController {

    private final TrasladoRepository repository;

    public TrasladoRestController(TrasladoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<TrasladoEntity> listarTodos() {
        return repository.findAll();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> registrarTraslado(@RequestBody TrasladoEntity traslado) {
        TrasladoEntity guardado = repository.save(traslado);
        Map<String, Object> resp = new HashMap<>();
        resp.put("estado", "EXITO");
        resp.put("mensaje", "Traslado registrado en Spring Boot");
        resp.put("id", guardado.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> sincronizarBatch(@RequestBody List<TrasladoEntity> traslados) {
        List<TrasladoEntity> guardados = repository.saveAll(traslados);
        Map<String, Object> resp = new HashMap<>();
        resp.put("estado", "EXITO");
        resp.put("cantidad", guardados.size());
        resp.put("mensaje", "Sincronización batch completada exitosamente en microservicio Spring Boot");
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}/dictamen")
    public ResponseEntity<Map<String, Object>> dictaminarTraslado(
            @PathVariable String id,
            @RequestBody Map<String, String> payload) {
        return repository.findById(id).map(t -> {
            t.setEstado(payload.getOrDefault("estado", "APROBADO"));
            t.setObservacionesSupervisor(payload.get("observacionesSupervisor"));
            t.setValidadoPor(payload.get("validadoPor"));
            repository.save(t);

            Map<String, Object> resp = new HashMap<>();
            resp.put("estado", "EXITO");
            resp.put("mensaje", "Dictamen registrado por supervisor");
            return ResponseEntity.ok(resp);
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
