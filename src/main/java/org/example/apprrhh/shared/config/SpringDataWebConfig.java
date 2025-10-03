package org.example.apprrhh.shared.config;

// Esta clase se implementa para habilitar la serialización estable de objetos paginados (Page) en las respuestas de los endpoints REST.
// Evita el warning de Spring relacionado con la serialización de PageImpl y garantiza una estructura JSON consistente para la paginación.


import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;


@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class SpringDataWebConfig {
    // Habilita la serialización estable para Page a nivel global
}
