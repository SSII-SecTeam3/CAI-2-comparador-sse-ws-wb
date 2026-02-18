package ssii.cai.cai2.clients;

import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.concurrent.ExecutionException;

public class WebSocketDriverClient {

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        StandardWebSocketClient client = new StandardWebSocketClient();

        WebSocketHandler clientHandler = new TextWebSocketHandler() {
            @Override
            protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                long tLlegada = System.currentTimeMillis();
                String payload = message.getPayload();
                
                try {
                    String[] partes = payload.split(";", 2);
                    if (partes.length < 2) return;

                    long tEnvio = Long.parseLong(partes[0]);
                    String contenido = partes[1];

                    long latencia = tLlegada - tEnvio;

                    System.out.println("\n[CONDUCTOR-WEBSOCKET] Alerta recibida: " + contenido);
                    System.out.println(" >> Latencia: " + latencia + " ms");
                } catch (NumberFormatException e) {
                    System.err.println("Error al parsear timestamp: " + e.getMessage());
                }
            }
        };
        
        client.execute(clientHandler, "ws://localhost:8080/ws-trafico").get();
        
        System.out.println("Conductor (websocket) conectado.");

        while (true) {
            Thread.sleep(1000);
        } 
    }
}
