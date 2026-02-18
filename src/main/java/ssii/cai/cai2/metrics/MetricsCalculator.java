package ssii.cai.cai2.metrics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MetricsCalculator {
    private final List<Long> latencies = Collections.synchronizedList(new ArrayList<>());

    public void registrarLatencia(long ms) {
        latencies.add(ms);
    }

    public void calcularP99(String tecnologia) {
        synchronized (latencies) {
            if (latencies.isEmpty()) return;
            
            Collections.sort(latencies);
            
            int indexP99 = (int) Math.ceil(latencies.size() * 0.99) - 1;
            if (indexP99 < 0) indexP99 = 0;
            
            Long valorP99 = latencies.get(indexP99);
            
            System.out.println("\n--- RESULTADOS FAN-OUT (" + tecnologia + ") ---");
            System.out.println("> Total Clientes: " + latencies.size());
            System.out.println("> Fan-out p99: " + valorP99 + " ms");
            
            if (valorP99 < 800) System.out.println("RESULTADO: ✅ CUMPLE (< 800ms)");
            else System.out.println("RESULTADO: ❌ NO CUMPLE");
        }
    }
    
    public void reset() { latencies.clear(); }
}
