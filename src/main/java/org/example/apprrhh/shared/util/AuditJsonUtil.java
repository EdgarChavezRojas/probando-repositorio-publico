package org.example.apprrhh.shared.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.MapperFeature;
import lombok.extern.slf4j.Slf4j;

/**
 * Utilidad para serialización JSON en auditoría
 * Maneja la conversión de objetos a JSON para el tracking de cambios
 * Configurado para evitar referencias cíclicas y limitar profundidad
 */
@Slf4j
public class AuditJsonUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
            .configure(MapperFeature.DEFAULT_VIEW_INCLUSION, false);

    /**
     * Convierte un objeto a JSON string de forma segura
     * ADVERTENCIA: No usar con entidades JPA que tengan relaciones
     * Usar solo con DTOs o datos simples para auditoría
     * @param object Objeto a serializar (preferiblemente DTO o datos simples)
     * @return JSON string o mensaje de error si falla
     */
    public static String toJson(Object object) {
        if (object == null) {
            return null;
        }

        // Para entidades JPA, mejor evitar serialización completa
        if (isJpaEntity(object)) {
            log.warn("Evitando serialización de entidad JPA completa para auditoría: {}",
                    object.getClass().getSimpleName());
            return "ENTIDAD_JPA_NO_SERIALIZABLE";
        }

        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("Error al serializar objeto a JSON para auditoría: {}", e.getMessage());
            return "ERROR_SERIALIZACION: " + e.getMessage();
        }
    }

    /**
     * Detecta si un objeto es una entidad JPA (tiene anotación @Entity o proxies de Hibernate)
     */
    private static boolean isJpaEntity(Object object) {
        if (object == null) return false;

        Class<?> clazz = object.getClass();

        // Verificar si es un proxy de Hibernate
        if (clazz.getName().contains("HibernateProxy") || clazz.getName().contains("$")) {
            return true;
        }

        // Verificar anotación @Entity
        try {
            return clazz.isAnnotationPresent(jakarta.persistence.Entity.class);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Convierte un JSON string a objeto de forma segura
     * @param json JSON string
     * @param clazz Clase destino
     * @return Objeto deserializado o null si falla
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Error al deserializar JSON para auditoría: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Crea un resumen básico de una entidad para auditoría sin serialización completa
     * @param entity Entidad a resumir
     * @return String con información básica de la entidad
     */
    public static String createEntitySummary(Object entity) {
        if (entity == null) return "null";

        try {
            String className = entity.getClass().getSimpleName();
            return String.format("%s[%s]", className, entity.toString());
        } catch (Exception e) {
            return entity.getClass().getSimpleName() + "[toString_error]";
        }
    }
}
