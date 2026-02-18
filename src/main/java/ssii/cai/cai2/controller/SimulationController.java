package ssii.cai.cai2.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ssii.cai.cai2.handlers.TrafficHandler;

@RestController
public class SimulationController {

    private final TrafficHandler trafficHandler;

    public SimulationController(TrafficHandler trafficHandler) {
        this.trafficHandler = trafficHandler;
    }

    @PostMapping("/trigger-websocket")
    public String triggerAlerta(@RequestParam String msg) {
        trafficHandler.broadcastAlert(msg);
        return "Alerta enviada a conductores conectados (websocket).\n";
    }

    @PostMapping("/trigger-webhook")
    public String triggerWebhook(@RequestParam String msg) {
        java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
        long inicioEnvio = System.currentTimeMillis();
        String payload = inicioEnvio + ";" + msg;

        java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create("http://localhost:9090/alerta-webhook"))
                .header("Content-Type", "text/plain")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(payload))
                .build();

        try {
            client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            return "Alerta enviada a conductores conectados (webhook).\n";
        } catch (Exception e) {
            return "ERROR. El conductor (webhook) no está disponible: " + e.getMessage();
        }
    }
}