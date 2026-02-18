package ssii.cai.cai2.clients;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import com.sun.net.httpserver.HttpServer;



public class WebhookDriverClient {

    public static void main(String[] args) throws IOException {

        int port = 9090;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/alerta-webhook", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                if ("POST".equals(exchange.getRequestMethod())) {
                    long tLlegada = System.currentTimeMillis();
                    
                    byte[] requestBody = exchange.getRequestBody().readAllBytes();
                    String body = new String(requestBody);

                    try {
                        String[] partes = body.split(";", 2);
                        if (partes.length == 2) {
                            long tEnvio = Long.parseLong(partes[0]);
                            long latencia = tLlegada - tEnvio;
                            
                            System.out.println("\n[CONDUCTOR-WEBHOOK] Alerta recibida: " + partes[1]);
                            System.out.println(" >> Latencia: " + latencia + " ms.");
                        }
                    } catch (Exception e) {
                        System.err.println("Error parseando: " + e.getMessage());
                    }

                    String response = "Recibido";
                    exchange.sendResponseHeaders(200, response.length());
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes());
                    }
                }
            }
        });

        server.setExecutor(null); 
        server.start();
        System.out.println("Conductor (webhook) conectado.");
    }

}
