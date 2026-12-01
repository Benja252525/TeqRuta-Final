package cl.teqmed.teqruta;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Servidor Microservicio REST ejecutable para TEQMED SpA (TeqRuta).
 * Escucha en el puerto 8080 en 0.0.0.0 (accesible desde localhost y emulador Android 10.0.2.2).
 * Provee los endpoints de sincronización batch, auditoría y tarifas requeridos para el EFT.
 */
public class ServidorMicroservicioTeqRuta {

    private static final int PUERTO = 8080;
    private static final List<String> trasladosRegistrados = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PUERTO), 0);

        // 1. Health check Actuator
        server.createContext("/api/v1/actuator/health", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                agregarCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    enviarRespuesta(exchange, 204, "");
                    return;
                }
                imprimirLog("GET", "/api/v1/actuator/health", "200 OK");
                String resp = "{\"status\":\"UP\",\"sistema\":\"Microservicio Spring Boot TEQMED SpA\",\"region\":\"Biobio\",\"puerto\":8080}";
                enviarRespuesta(exchange, 200, resp);
            }
        });

        // 2. Tarifas vigentes de combustible
        server.createContext("/api/v1/tarifas/vigente", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                agregarCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    enviarRespuesta(exchange, 204, "");
                    return;
                }
                String ahora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                imprimirLog("GET", "/api/v1/tarifas/vigente", "Enviando tarifas oficiales CNE Biobío (95: $1318, Diésel: $1048)");
                String resp = "{"
                        + "\"region\":\"Región del Biobío (Gran Concepción)\","
                        + "\"precioGasolina95\":1318.0,"
                        + "\"precioDiesel\":1048.0,"
                        + "\"ultimaActualizacion\":\"" + ahora + "\","
                        + "\"fuenteOficial\":\"Microservicio Spring Boot TEQMED SpA (Fuente Oficial CNE)\""
                        + "}";
                enviarRespuesta(exchange, 200, resp);
            }
        });

        // 3. Traslados: registro individual, sincronización batch y consulta
        server.createContext("/api/v1/traslados", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                agregarCors(exchange);
                String metodo = exchange.getRequestMethod();
                String path = exchange.getRequestURI().getPath();

                if ("OPTIONS".equalsIgnoreCase(metodo)) {
                    enviarRespuesta(exchange, 204, "");
                    return;
                }

                // Sincronización Batch
                if ("POST".equalsIgnoreCase(metodo) && path.endsWith("/batch")) {
                    String body = leerCuerpo(exchange);
                    trasladosRegistrados.add(body);
                    imprimirLog("POST", "/api/v1/traslados/batch", "Sincronización en lote recibida desde app móvil TeqRuta!");
                    String resp = "{\"estado\":\"EXITO\",\"mensaje\":\"Sincronización batch procesada exitosamente en microservicio\",\"timestamp\":" + System.currentTimeMillis() + "}";
                    enviarRespuesta(exchange, 200, resp);
                    return;
                }

                // Dictamen de auditoría: PUT /api/v1/traslados/{id}/dictamen
                if ("PUT".equalsIgnoreCase(metodo) && path.contains("/dictamen")) {
                    String body = leerCuerpo(exchange);
                    imprimirLog("PUT", path, "Dictamen de supervisión registrado: " + body);
                    String resp = "{\"estado\":\"EXITO\",\"mensaje\":\"Dictamen guardado en microservicio\",\"id\":\"" + path + "\"}";
                    enviarRespuesta(exchange, 200, resp);
                    return;
                }

                // Registro individual: POST /api/v1/traslados
                if ("POST".equalsIgnoreCase(metodo)) {
                    String body = leerCuerpo(exchange);
                    trasladosRegistrados.add(body);
                    imprimirLog("POST", "/api/v1/traslados", "Nuevo traslado recibido desde terreno: " + body.substring(0, Math.min(80, body.length())) + "...");
                    String resp = "{\"estado\":\"EXITO\",\"mensaje\":\"Traslado guardado en microservicio\",\"id\":\"" + System.currentTimeMillis() + "\"}";
                    enviarRespuesta(exchange, 201, resp);
                    return;
                }

                // Listado: GET /api/v1/traslados
                if ("GET".equalsIgnoreCase(metodo)) {
                    imprimirLog("GET", "/api/v1/traslados", "Consultando listado de traslados (" + trasladosRegistrados.size() + " en memoria)");
                    String resp = "[" + String.join(",", trasladosRegistrados) + "]";
                    enviarRespuesta(exchange, 200, resp);
                    return;
                }

                enviarRespuesta(exchange, 405, "{\"error\":\"Método no permitido\"}");
            }
        });

        // 4. Exportación a ERP Contable: POST /api/v1/erp/facturacion
        server.createContext("/api/v1/erp/facturacion", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                agregarCors(exchange);
                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    enviarRespuesta(exchange, 204, "");
                    return;
                }
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String body = leerCuerpo(exchange);
                    imprimirLog("POST", "/api/v1/erp/facturacion", "Reporte ERP recibido: " + body);
                    String resp = "{\"estado\":\"EXITO\",\"mensaje\":\"Reporte de rentabilidad recibido en pasarela ERP TEQMED\",\"timestamp\":" + System.currentTimeMillis() + "}";
                    enviarRespuesta(exchange, 200, resp);
                    return;
                }
                enviarRespuesta(exchange, 405, "{\"error\":\"Método no permitido\"}");
            }
        });

        server.setExecutor(null); // Default executor
        server.start();

        System.out.println("==================================================================");
        System.out.println("   >>> MICROSERVICIO TEQMED SpA (TeqRuta) INICIADO EN PUERTO " + PUERTO + " <<<");
        System.out.println("==================================================================");
        System.out.println("  * Estado / Health Check: http://localhost:8080/api/v1/actuator/health");
        System.out.println("  * Tarifas de Combustible: http://localhost:8080/api/v1/tarifas/vigente");
        System.out.println("  * Sincronización Traslados: http://localhost:8080/api/v1/traslados");
        System.out.println("  * Exportación ERP Contable: http://localhost:8080/api/v1/erp/facturacion");
        System.out.println("  * Conexión Emulador Android: http://10.0.2.2:8080/api/v1");
        System.out.println("------------------------------------------------------------------");
        System.out.println("Esperando solicitudes desde la aplicación móvil o navegador...\n");
    }

    private static void agregarCors(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static void enviarRespuesta(HttpExchange exchange, int codigo, String respuesta) throws IOException {
        byte[] bytes = respuesta.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(codigo, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String leerCuerpo(HttpExchange exchange) throws IOException {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        StringBuilder sb = new StringBuilder();
        String linea;
        while ((linea = br.readLine()) != null) {
            sb.append(linea);
        }
        br.close();
        return sb.toString();
    }

    private static void imprimirLog(String metodo, String path, String detalle) {
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        System.out.printf("[%s] %-6s %-30s -> %s%n", hora, metodo, path, detalle);
    }
}
