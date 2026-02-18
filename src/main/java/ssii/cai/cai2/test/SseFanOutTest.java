package ssii.cai.cai2.test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ssii.cai.cai2.metrics.MetricsCalculator;

import java.time.Duration;

public class SseFanOutTest {

    private static final int NUM_CLIENTES = 200; 
    
    private static final MetricsCalculator metrics = new MetricsCalculator();
    
    private static final CountDownLatch readyLatch = new CountDownLatch(NUM_CLIENTES);

    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(NUM_CLIENTES);
        
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        System.out.println(">>> Inicializando " + NUM_CLIENTES + " conductores SSE...");

        for (int i = 0; i < NUM_CLIENTES; i++) {
            pool.submit(() -> {
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create("http://localhost:8080/stream-sse"))
                            .build();

                    client.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                          .thenAccept(resp -> {
                              readyLatch.countDown(); 
                              
                              resp.body().forEach(line -> {
                                  if (line.startsWith("data:")) {
                                      String data = line.substring(5).trim();
                                      try {
                                          String[] partes = data.split(";", 2);
                                          if (partes.length == 2) {
                                              long tEnvio = Long.parseLong(partes[1]);
                                              long tLlegada = System.currentTimeMillis();
                                              
                                              metrics.registrarLatencia(tLlegada - tEnvio);
                                          }
                                      } catch (Exception e) {}
                                  }
                              });
                          });
                } catch (Exception e) { 
                    e.printStackTrace();
                    readyLatch.countDown(); 
                }
            });
        }

        System.out.println("Esperando a que los " + NUM_CLIENTES + " conductores conecten al servidor...");

        Thread.sleep(1000);

        System.out.println(">>> DISPARANDO CARGA MASIVA...");
        try {
            HttpClient.newHttpClient().send(HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/trigger-sse?msg=TEST_FANOUT"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build(), HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) { e.printStackTrace(); }

        Thread.sleep(3000);
        
        metrics.calcularP99("SSE");
        
        pool.shutdownNow();
        System.exit(0);
    }
}