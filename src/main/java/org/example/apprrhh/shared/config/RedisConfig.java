package org.example.apprrhh.shared.config;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Configuración manual de Redis para rate limiting
 * Se activa solo cuando security.rate-limit.enabled=true Y redis.enabled=true
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = {"security.rate-limit.enabled", "redis.enabled"}, havingValue = "true")
public class RedisConfig {

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;


    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        try {
            RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
            config.setHostName(redisHost);
            config.setPort(redisPort);
            
            if (redisPassword != null && !redisPassword.trim().isEmpty()) {
                config.setPassword(redisPassword);
            }

            LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
            factory.setValidateConnection(true);
            
            log.info("Configurando Redis para rate limiting - Host: {}:{}", redisHost, redisPort);
            return factory;
        } catch (Exception e) {
            log.error("Error al configurar Redis: {}", e.getMessage());
            throw e;
        }
    }

    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory) {
        try {
            RedisTemplate<String, String> template = getStringStringRedisTemplate(connectionFactory);

            template.afterPropertiesSet();
            
            log.info("RedisTemplate configurado correctamente para rate limiting");
            return template;
        } catch (Exception e) {
            log.error("Error al configurar RedisTemplate: {}", e.getMessage());
            throw e;
        }
    }

    @NotNull
    private RedisTemplate<String, String> getStringStringRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Usar StringRedisSerializer para claves y valores
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setHashValueSerializer(stringSerializer);
        return template;
    }
}
