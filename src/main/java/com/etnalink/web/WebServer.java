package com.etnalink.web;

import com.etnalink.controller.EtnaLink;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Server HTTP minimale per avviare la demo web di EtnaLink.
 */
public class WebServer {

    private static final Map<String, String> MIME_TYPES = Map.of(
            ".html", "text/html; charset=UTF-8",
            ".css", "text/css; charset=UTF-8",
            ".js", "application/javascript; charset=UTF-8",
            ".png", "image/png",
            ".svg", "image/svg+xml; charset=UTF-8",
            ".ico", "image/x-icon"
    );

    private final HttpServer server;

    public WebServer(int port) throws IOException {
        EtnaLink etnaLink = EtnaLink.getInstance();
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.server.setExecutor(Executors.newSingleThreadExecutor());
        this.server.createContext("/", WebServer::serveStatic);
        ApiHandlers.register(this.server, etnaLink);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    private static void serveStatic(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ApiHandlers.sendJson(exchange, 405, WebMapper.mapOf("error", "Metodo non consentito."));
            return;
        }
        String rawPath = exchange.getRequestURI().getPath();
        String clean = (rawPath == null || "/".equals(rawPath) || rawPath.isEmpty())
                ? "index.html"
                : (rawPath.startsWith("/") ? rawPath.substring(1) : rawPath);

        if (clean.contains("..") || clean.contains("\\") || clean.contains("\0") || clean.startsWith("/")) {
            ApiHandlers.sendJson(exchange, 400, WebMapper.mapOf("error", "Percorso non valido."));
            return;
        }

        int dot = clean.lastIndexOf('.');
        String ext = dot >= 0 ? clean.substring(dot).toLowerCase() : "";
        String contentType = MIME_TYPES.get(ext);
        if (contentType == null) {
            ApiHandlers.sendJson(exchange, 404, WebMapper.mapOf("error", "Risorsa non trovata."));
            return;
        }

        byte[] bytes = readStaticBytes(clean);
        if (bytes == null) {
            ApiHandlers.sendJson(exchange, 404, WebMapper.mapOf("error", "File non trovato: " + clean));
            return;
        }

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static byte[] readStaticBytes(String cleanPath) throws IOException {
        try (InputStream is = WebServer.class.getResourceAsStream("/web/" + cleanPath)) {
            if (is != null) {
                return is.readAllBytes();
            }
        }
        Path base = Paths.get("src", "main", "resources", "web").toAbsolutePath().normalize();
        Path file = base.resolve(cleanPath).normalize();
        if (file.startsWith(base) && Files.isRegularFile(file)) {
            return Files.readAllBytes(file);
        }
        return null;
    }

    public static void main(String[] args) throws IOException {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        }

        EtnaLink etnaLink = EtnaLink.getInstance();
        etnaLink.inizializzaDatiDiBase();
        Path tempDocRoot = ApiHandlers.inizializzaDatiDemo(etnaLink);
        if (tempDocRoot != null) {
            Runtime.getRuntime().addShutdownHook(new Thread(() ->
                    etnaLink.getDocumentazioneLineaController().getRepository().eliminaDirectory("")
            ));
        }

        WebServer demo = new WebServer(port);
        demo.start();
        System.out.println("EtnaLink WebApp avviata su http://localhost:" + port);
        System.out.println("Account demo: admin@etnalink.it / Admin2026! | ispettore@etnalink.it / Isp2026!");
        System.out.println("Account demo: viaggiatore@etnalink.it / Viag2026! | anna@etnalink.it / Anna2026!");
        System.out.println("Autisti CF:   VRDGPP75C12C351Y | BNCCRM82D15C351Z");
    }
}
