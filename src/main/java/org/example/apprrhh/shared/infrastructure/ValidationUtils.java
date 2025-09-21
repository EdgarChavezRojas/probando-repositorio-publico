package org.example.apprrhh.shared.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public class ValidationUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private ValidationUtils() {

    }

    /** ✅ Valida que el monto sea positivo */
    public static void validarMontoPositivo(BigDecimal monto, String campo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser mayor a 0");
        }
    }

    /** ✅ Valida que la fecha no sea futura */
    public static void validarFechaNoFutura(LocalDate fecha, String campo) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha '" + campo + "' no puede ser nula");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha '" + campo + "' no puede estar en el futuro");
        }
    }

    /** ✅ Valida que la fecha no sea futura */
    public static void validarFechaNoFutura(LocalDateTime fecha, String campo) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha '" + campo + "' no puede ser nula");
        }
        if (fecha.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha '" + campo + "' no puede estar en el futuro");
        }
    }

    /** ✅ Valida que la fecha de inicio sea antes que la de fin */
    public static void validarRangoFechas(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null) {
            throw new IllegalArgumentException("Las fechas no pueden ser nulas");
        }
        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la de fin");
        }
    }

    /** ✅ Valida que el texto no sea vacío o nulo */
    public static void validarTextoNoVacio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede estar vacío");
        }
    }

    /** ✅ Valida JSON válido */
    public static void validarJson(String json, String campo) {
        try {
            if (json == null || json.isBlank()) {
                throw new IllegalArgumentException("El campo '" + campo + "' no puede estar vacío");
            }
            objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("El campo '" + campo + "' no contiene un JSON válido");
        }
    }

    /** ✅ Valida que un ID sea válido */
    public static void validarId(Long id, String campo) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un ID válido (mayor a 0)");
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
            throw new IllegalArgumentException("El campo '" + campo + "' debe estar entre " + min + " y " + max);
        }
    }

    /** Valida y convierte un String a un Enum específico */
    public static <E extends Enum<E>> E validarEnum(Class<E> enumClass, String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede estar vacío");
        }
        try {
            return Enum.valueOf(enumClass, valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Valor inválido para '" + campo + "': " + valor);
        }
    }

    public static void validarRangoInt(Integer valor, int min, int max, String campo) {
        if (valor == null) return;
        if (valor < min || valor > max) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe estar entre " + min + " y " + max);
        }
    }

    public static void minLength(String value, int min, String message) {
        if (value == null || value.length() < min) {
            throw new IllegalArgumentException(message);
        }
    }
}