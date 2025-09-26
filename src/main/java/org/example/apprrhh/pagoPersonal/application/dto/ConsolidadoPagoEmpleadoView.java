package org.example.apprrhh.pagoPersonal.application.dto;


import java.math.BigDecimal;

/**
 * Se utiliza una interfaz (view) en vez de un DTO tradicional para proyecciones JPA/Hibernate,
 * ya que Hibernate 6 y Spring Boot 3.3 presentan incompatibilidades al instanciar DTOs con el operador 'new' en JPQL.
 * Las interfaces permiten mapear los resultados directamente por nombre de los getters, evitando errores de constructor.
 *
 * Los métodos deben coincidir con los alias generados en el query JPQL para que JPA/Hibernate pueda mapear correctamente los resultados.
 */
public interface ConsolidadoPagoEmpleadoView {
    Long getIdEmpleado();
    Long getCantidadPagos();
    BigDecimal getTotalPagado();
    BigDecimal getPromedioPago();
}
