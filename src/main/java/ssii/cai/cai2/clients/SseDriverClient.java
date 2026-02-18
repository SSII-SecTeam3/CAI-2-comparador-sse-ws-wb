package ssii.cai.cai2.clients;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.TimeUnit;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class SseDriverClient {

    private static String lastEventId = null;
    private static boolean enTunel = false;

    public static void main(String[] args) {
        
        while (true) {
            conectarYEscuchar();
            
            System.out.println("[SISTEMA] Conexión perdida. Reintentando en 10 segundos...\n");
            esperar(10);
        }
    }

    private static void conectarYEscuchar() {
        HttpClient client = HttpClient.newHttpClient();
        String url = "http://localhost:8080/stream-sse";

        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder().uri(URI.create(url));

            if (lastEventId != null) {
                System.out.println(">> RECONECTANDO...");
                requestBuilder.header("Last-Event-ID", lastEventId);
            } else {
                System.out.println(">> CONECTANDO por primera vez...");
            }

            HttpResponse<InputStream> response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofInputStream());
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    
                    if (enTunel) {
                        enTunel = false; 
                        throw new IOException("\n--- SIMULANDO CORTE DE COBERTURA (10 segundos) ---");
                    }
                    procesarLinea(line);
                }
            }

        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private static void procesarLinea(String line) {
        if (line.startsWith("id:")) {
            lastEventId = line.substring(3).trim();
        } 
        else if (line.startsWith("data:")) {
            long tLlegada = System.currentTimeMillis();
            
            String rawData = line.substring(5).trim();

            try {
                String[] partes = rawData.split(";", 2);

                if (partes.length == 2) {
                    String mensaje = partes[0];
                    long tEnvio = Long.parseLong(partes[1]);
                    
                    long latencia = tLlegada - tEnvio;

                    System.out.println(" [RECIBIDO] ID " + lastEventId + ": " + mensaje);
                    System.out.println("   >> Latencia: " + latencia + " ms");

                    if (mensaje.contains("TUNEL")) {
                        enTunel = true; 
                    }
                } else {
                    System.out.println(" [RECIBIDO] ID " + lastEventId + ": " + rawData);
                }
            } catch (NumberFormatException e) {
                System.out.println(" [RECIBIDO] ID " + lastEventId + ": " + rawData + " (Sin timestamp válido)");
            }
        }
    }

    private static void esperar(int segundos) {
        try { TimeUnit.SECONDS.sleep(segundos); } catch (InterruptedException e) {}
    }
}