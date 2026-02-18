package ssii.cai.cai2.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ssii.cai.cai2.models.SeeTrafficEvent;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class SseController {

    private final List<SeeTrafficEvent> eventHistory = new CopyOnWriteArrayList<>();
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final AtomicLong counter = new AtomicLong(0);

    @GetMapping("/stream-sse")
    public SseEmitter subscribe(@RequestHeader(value = "Last-Event-ID", required = false) String lastEventId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));

        if (lastEventId != null) {
            try {
                long lastId = Long.parseLong(lastEventId);
                System.out.println("[SERVIDOR] Conductor (sse) reconectado. Último ID conocido: " + lastId);
                
                for (SeeTrafficEvent event : eventHistory) {
                    if (event.getId() > lastId) {
                        try {
                            emitter.send(SseEmitter.event()
                                    .id(String.valueOf(event.getId()))
                                    .data(event.getMessage() + ";" + event.getTimestamp())
                                    .name("trafico-update"));
                            System.out.println(" -> REENVIANDO evento perdido ID: " + event.getId());
                        } catch (IOException e) {
                            emitters.remove(emitter);
                        }
                    }
                }
            } catch (NumberFormatException e) {
                System.err.println("Error parseando Last-Event-ID");
            }
        } else {
            System.out.println("[SERVIDOR] Nueva conexión de conductor (sse).");
        }

        return emitter;
    }

    @PostMapping("/trigger-sse")
    public String triggerSse(@RequestParam String msg) {
        long id = counter.incrementAndGet();
        SeeTrafficEvent event = new SeeTrafficEvent(id, msg);
        eventHistory.add(event);

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .id(String.valueOf(event.getId()))
                        .data(event.getMessage() + ";" + event.getTimestamp())
                        .name("trafico-update"));
            } catch (IOException e) {

                emitters.remove(emitter);
            }
        }
        return "Alerta enviada a conductores conectados (sse).\n" + id;
    }
}
