package org.example.apprrhh.shared.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.cors.*;

import java.util.List;


@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {
    private final CorsProperties props;

    public CorsConfig(CorsProperties props) {
        this.props = props;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        CorsConfiguration cfg = new CorsConfiguration();
        // allow patterns to support subdomains/wildcards
        if (props.getAllowedOrigins() == null || props.getAllowedOrigins().isEmpty()) {
            cfg.setAllowedOriginPatterns(List.of("*"));
        } else {
            cfg.setAllowedOriginPatterns(props.getAllowedOrigins());
        }
        cfg.setAllowedMethods(props.getAllowedMethods().isEmpty() ? List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS") : props.getAllowedMethods());
        cfg.setAllowedHeaders(props.getAllowedHeaders().isEmpty() ? List.of("Authorization","Content-Type","X-Request-Id","Idempotency-Key") : props.getAllowedHeaders());
        cfg.setAllowCredentials(Boolean.TRUE.equals(props.getAllowCredentials()));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
