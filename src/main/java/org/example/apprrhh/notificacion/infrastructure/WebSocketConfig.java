package org.example.apprrhh.notificacion.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // El cliente (frontend) se suscribe a estos prefijos
        config.enableSimpleBroker("/topic", "/queue");
        // Prefijo para enviar mensajes desde cliente al servidor
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint WebSocket para conexión desde frontend (Angular/React/Mobile)
        registry.addEndpoint("/ws-notifications")
                .setAllowedOriginPatterns("*")  // ⚠️ En producción restringe el dominio
                .withSockJS();
    }
}