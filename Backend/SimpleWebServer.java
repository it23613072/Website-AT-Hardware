import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;

public class SimpleWebServer {
    private static final int PORT = 8080;
    private static final String FRONTEND_DIR = "../Frontend";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Handle all requests
        server.createContext("/", new StaticFileHandler());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║         AT Hardware Shop Server Running               ║");
        System.out.println("╠═══════════════════════════════════════════════════════╣");
        System.out.println("║  Server Address: http://localhost:" + PORT + "              ║");
        System.out.println("║  Press Ctrl+C to stop the server                      ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            // Default to index.html
            if (path.equals("/") || path.equals("")) {
                path = "/index.html";
            }
            
            File file = new File(FRONTEND_DIR + path).getCanonicalFile();
            
            if (!file.getPath().startsWith(new File(FRONTEND_DIR).getCanonicalPath())) {
                // Prevent directory traversal
                send404(exchange);
                return;
            }
            
            if (!file.exists()) {
                send404(exchange);
                return;
            }
            
            // Determine content type
            String contentType = getContentType(path);
            
            try {
                byte[] fileContent = Files.readAllBytes(file.toPath());
                
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, fileContent.length);
                
                OutputStream os = exchange.getResponseBody();
                os.write(fileContent);
                os.close();
                
                System.out.println("✓ Served: " + path + " (" + fileContent.length + " bytes)");
            } catch (IOException e) {
                send500(exchange, e);
            }
        }
        
        private void send404(HttpExchange exchange) throws IOException {
            String response = "<html><body><h1>404 - Not Found</h1></body></html>";
            exchange.sendResponseHeaders(404, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
        
        private void send500(HttpExchange exchange, Exception e) throws IOException {
            String response = "<html><body><h1>500 - Internal Server Error</h1><p>" + e.getMessage() + "</p></body></html>";
            exchange.sendResponseHeaders(500, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
        
        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html; charset=UTF-8";
            if (path.endsWith(".css")) return "text/css; charset=UTF-8";
            if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (path.endsWith(".json")) return "application/json; charset=UTF-8";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            if (path.endsWith(".gif")) return "image/gif";
            if (path.endsWith(".svg")) return "image/svg+xml";
            if (path.endsWith(".ico")) return "image/x-icon";
            if (path.endsWith(".woff")) return "font/woff";
            if (path.endsWith(".woff2")) return "font/woff2";
            if (path.endsWith(".ttf")) return "font/ttf";
            if (path.endsWith(".eot")) return "application/vnd.ms-fontobject";
            return "text/plain";
        }
    }
}
