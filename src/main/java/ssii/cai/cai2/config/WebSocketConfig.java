package ssii.cai.cai2.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import ssii.cai.cai2.handlers.TrafficHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final TrafficHandler trafficHandler;

    public WebSocketConfig(TrafficHandler trafficHandler) {
        this.trafficHandler = trafficHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(trafficHandler, "/ws-trafico")
                .setAllowedOrigins("*");
    }
}