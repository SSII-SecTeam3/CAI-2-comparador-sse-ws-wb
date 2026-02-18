package ssii.cai.cai2.test;

import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import ssii.cai.cai2.metrics.MetricsCalculator;

import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WebSocketFanOutTest {
    
    private static final int NUM_CLIENTES = 200;
    private static final MetricsCalculator metrics = new MetricsCalculator();
    
    private static final CountDownLatch connectLatch = new CountDownLatch(NUM_CLIENTES);
    private static final CountDownLatch messageLatch = new CountDownLatch(NUM_CLIENTES);

    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(NUM_CLIENTES);
        
        System.out.println(">>> Inicializando " + NUM_CLIENTES + " conductores WebSocket...");

        for (int i = 0; i < NUM_CLIENTES; i++) {
            pool.submit(() -> {
                try {
                    StandardWebSocketClient client = new StandardWebSocketClient();
                    client.execute(new TextWebSocketHandler() {
                        @Override
                        public void afterConnectionEstablished(WebSocketSession session) {
                            connectLatch.countDown();
                        }

                        @Override
                        protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                            String payload = message.getPayload();
                            try {
                                String[] partes = payload.split(";", 2);
                                if (partes.length == 2) {
                                    long tEnvio = Long.parseLong(partes[0]);
                                    long tLlegada = System.currentTimeMillis();
                                    metrics.registrarLatencia(tLlegada - tEnvio);
                                    messageLatch.countDown();
                                }
                            } catch (Exception e) { e.printStackTrace(); }
                        }
                    }, "ws://localhost:8080/ws-trafico").get();
                } catch (Exception e) {
                    e.printStackTrace();
                    connectLatch.countDown();
                }
            });
        }

        System.out.println("Esperando a que todos conecten...");

        System.out.println(">>> DISPARANDO CARGA MASIVA...");
        try {
            HttpClient.newHttpClient().send(HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/trigger-websocket?msg=TEST_WS"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build(), HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) { e.printStackTrace(); }

        messageLatch.await(5, TimeUnit.SECONDS);
        
        metrics.calcularP99("WEBSOCKET");
        
        pool.shutdownNow();
        System.exit(0);
    }
}