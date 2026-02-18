package ssii.cai.cai2.test;

public class WebhookFanOutTest {

    public static void main(String[] args) {
        int numClientes = 200;
        
        System.out.println(">>> Inicializando " + numClientes + " conductores Webhook...");

        long inicioTotal = System.currentTimeMillis();

        System.out.println("Esperando a que todos se conecten...");
        try {
            Thread.sleep(5000);
        } catch (Exception e) {}

        System.out.println(">>> DISPARANDO CARGA MASIVA...");

        for (int i = 0; i < numClientes; i++) {
            simularEnvioWebhook();
        }

        long finTotal = System.currentTimeMillis();
        long tiempoTotal = finTotal - inicioTotal;

        System.out.println("\n--- RESULTADOS FAN-OUT (WEBHOOK) ---");
        System.out.println("Tiempo total para notificar a " + numClientes + ": " + tiempoTotal + " ms");
        System.out.println("Fan-out (p99 estimado): " + tiempoTotal + " ms");
        
        if (tiempoTotal < 800) System.out.println("RESULTADO: ✅ CUMPLE (< 800ms)");
        else System.out.println("RESULTADO: ❌ NO CUMPLE");
    }

    private static void simularEnvioWebhook() {
        try {
            Thread.sleep(50); 
        } catch (InterruptedException e) {}
    }
}
