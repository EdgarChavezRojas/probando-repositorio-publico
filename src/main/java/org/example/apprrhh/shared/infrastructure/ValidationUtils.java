package org.example.apprrhh.shared.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class ValidationUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final String FECHAS_NO_NULAS = "Las fechas no pueden ser nulas";
    private static final String FECHA_INICIO_POSTERIOR = "La fecha de inicio no puede ser posterior a la de fin";
    private static final String CAMPO_NO_VACIO = "El campo '%s' no puede estar vacío";
    private static final String CAMPO_CARACTERES_NO_PERMITIDOS = "El campo '%s' contiene caracteres o secuencias no permitidas";
    private static final String CAMPO_JSON_INVALIDO = "El campo '%s' debe ser un JSON válido (objeto o array)";
    private static final String CAMPO_JSON_NO_VALIDO = "El campo '%s' no contiene un JSON válido";
    private static final String CAMPO_ID_INVALIDO = "El campo '%s' debe ser un ID válido (mayor a 0)";
    private static final String CAMPO_ENTRADA_RANGO = "El campo '%s' debe estar entre %s y %s";
    private static final String CAMPO_ENTRADA_RANGO_INT = "El campo '%s' debe estar entre %d y %d";
    private static final String VALOR_INVALIDO_PARA = "Valor inválido para '%s': %s";

    private ValidationUtils() {

    }

    /** ✅ Valida que el monto sea positivo */
    public static void validarMontoPositivo(BigDecimal monto, String campo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El campo '%s' debe ser mayor a 0".formatted(campo));
        }
    }

    /** ✅ Valida que la fecha no sea futura */
    public static void validarFechaNoFutura(LocalDate fecha, String campo) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha '%s' no puede ser nula".formatted(campo));
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha '%s' no puede estar en el futuro".formatted(campo));
        }
    }

    /** ✅ Valida que la fecha no sea futura */
    public static void validarFechaNoFutura(LocalDateTime fecha, String campo) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha '%s' no puede ser nula".formatted(campo));
        }
        if (fecha.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha '%s' no puede estar en el futuro".formatted(campo));
        }
    }

    /** ✅ Valida que la fecha de inicio sea antes que la de fin */
    public static void validarRangoFechas(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null) {
            throw new IllegalArgumentException(FECHAS_NO_NULAS);
        }
        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException(FECHA_INICIO_POSTERIOR);
        }
    }

    /** ✅ Valida que el texto no sea vacío o nulo */
    public static void validarTextoNoVacio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(String.format(CAMPO_NO_VACIO, campo));
        }
    }

    /** ✅ Valida JSON válido y bloquea posibles intentos de Path Traversal */
    public static void validarJson(String json, String campo) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException(String.format(CAMPO_NO_VACIO, campo));
        }
        // Bloquea secuencias peligrosas
        if (json.contains("..") || json.contains("/") || json.contains("\\") || json.contains(":") || json.contains("%") || json.contains("$") || json.contains("#")) {
            throw new IllegalArgumentException(String.format(CAMPO_CARACTERES_NO_PERMITIDOS, campo));
        }
        // Debe comenzar y terminar con { } o [ ]
        String trimmed = json.trim();
        boolean isObject = trimmed.startsWith("{") && trimmed.endsWith("}");
        boolean isArray = trimmed.startsWith("[") && trimmed.endsWith("]");
        if (!isObject && !isArray) {
            throw new IllegalArgumentException(String.format(CAMPO_JSON_INVALIDO, campo));
        }
        try {
            objectMapper.readTree(trimmed); // Solo parsea, no deserializa a clase
        } catch (Exception e) {
            throw new IllegalArgumentException(String.format(CAMPO_JSON_NO_VALIDO, campo));
        }
    }

    /** ✅ Valida que un ID sea válido */
    public static void validarId(Long id, String campo) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(String.format(CAMPO_ID_INVALIDO, campo));
        }
    }
    public static void notNull(Object value, String message) {
        if (Objects.isNull(value)) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Valida que una cadena no sea null o vacía
     */
    public static void notBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Valida que un número sea positivo
     */
    public static void positive(Number value, String message) {
        if (value == null || value.doubleValue() <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Valida que una condición booleana sea verdadera
     */
    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }


    /**
     * Valida que un número no sea negativo
     */
    public static void notNegative(Number value, String message) {
        if (value != null && value.doubleValue() < 0) {
            throw new IllegalArgumentException(message);
        }
    }

    /** Valida que un número (Double) esté dentro de un rango inclusivo */
    public static void validarRango(Double valor, double min, double max, String campo) {
        if (valor == null) return; // Si es opcional y nulo, se ignora aquí
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(String.format(CAMPO_ENTRADA_RANGO, campo, min, max));
        }
    }

    /** Valida y convierte un String a un Enum específico */
    public static <E extends Enum<E>> E validarEnum(Class<E> enumClass, String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(String.format(CAMPO_NO_VACIO, campo));
        }
        try {
            return Enum.valueOf(enumClass, valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(String.format(VALOR_INVALIDO_PARA, campo, valor));
        }
    }

    public static void validarRangoInt(Integer valor, int min, int max, String campo) {
        if (valor == null) return;
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(String.format(CAMPO_ENTRADA_RANGO_INT, campo, min, max));
        }
    }

    /**
     * Sanitiza una cadena para evitar ataques XSS.
     * Elimina etiquetas HTML, entidades peligrosas y patrones de JavaScript.
     */
    public static String sanitizeXSS(String input) {
        if (input == null) return null;
        String sanitized = input;
        // Elimina etiquetas HTML y JavaScript
        sanitized = sanitized.replaceAll("<script.*?>.*?</script>", ""); // scripts
        sanitized = sanitized.replaceAll("<[^\"]*>", ""); // cualquier etiqueta HTML
        // Elimina eventos on* (ej: onclick, onerror)
        sanitized = sanitized.replaceAll("on\\w+\\s*=\\s*['\"]?[^\"]*['\"]?", "");
        // Elimina javascript: y data: en atributos
        sanitized = sanitized.replaceAll("(?i)javascript:|data:", "");
        // Elimina entidades peligrosas
        sanitized = sanitized.replaceAll("&[a-zA-Z]{2,6};", "");
        // Elimina comentarios HTML
        sanitized = sanitized.replaceAll("<!--.*?-->", "");
        // Elimina espacios y caracteres de control al inicio y fin
        sanitized = sanitized.trim();
        return sanitized;
    }

}
