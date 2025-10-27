package org.example.apprrhh.auth.adapters.out.security;

import org.apache.catalina.connector.Connector;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;

@Configuration
public class HttpsTomcatConfig {

    @Bean
    public TomcatServletWebServerFactory servletContainer(Environment env) {
        TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();

        String httpPortStr = env.getProperty("server.http.port");
        boolean sslEnabled = env.getProperty("server.ssl.enabled", Boolean.class, false);
        int httpsPort = env.getProperty("server.port", Integer.class, 8080);

        // Si se configuró un puerto HTTP y SSL está activo, añadir conector HTTP que redirige a HTTPS
        if (httpPortStr != null && !httpPortStr.isBlank() && sslEnabled) {
            try {
                int httpPort = Integer.parseInt(httpPortStr);
                Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
                connector.setScheme("http");
                connector.setPort(httpPort);
                connector.setSecure(false);
                connector.setRedirectPort(httpsPort);
                factory.addAdditionalTomcatConnectors(connector);
            } catch (NumberFormatException ignored) {
                // Ignorar si el puerto no es un número válido
            }
        }
        return factory;
    }
}

