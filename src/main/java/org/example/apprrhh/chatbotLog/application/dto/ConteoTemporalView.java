package org.example.apprrhh.chatbotLog.application.dto;

import java.time.LocalDate;

/**
 * Se utiliza una interfaz (view) en vez de un DTO tradicional para proyecciones JPA/Hibernate,
 * ya que Hibernate 6 y Spring Boot 3.3 presentan incompatibilidades al instanciar DTOs con el operador 'new' en JPQL.
 * Las interfaces permiten mapear los resultados directamente por nombre de los getters, evitando errores de constructor.
 */
public interface ConteoTemporalView {
    LocalDate getFecha();
    Long getCantidad();
}
