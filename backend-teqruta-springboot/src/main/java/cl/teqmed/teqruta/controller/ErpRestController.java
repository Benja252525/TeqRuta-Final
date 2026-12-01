package cl.teqmed.teqruta.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/erp")
@CrossOrigin(origins = "*")
public class ErpRestController {

    @PostMapping("/facturacion")
    public ResponseEntity<Map<String, Object>> recibirReporteErp(@RequestBody Map<String, Object> reporte) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("estado", "EXITO");
        resp.put("mensaje", "Reporte de rentabilidad recibido en pasarela ERP TEQMED");
        resp.put("datosRecibidos", reporte);
        resp.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(resp);
    }
}
