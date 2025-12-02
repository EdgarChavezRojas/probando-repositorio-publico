# Corrección de Validación en CapacitacionService

## ✅ Problema Identificado

En el método `validarRequest` del `CapacitacionService`, la validación del campo `resultado` estaba incorrecta:

```java
// ❌ ANTES (INCORRECTO)
ValidationUtils.isTrue(request.resultado() == null,
        "El resultado debe estar entre 0 y 100");
```

Esta validación estaba verificando que el resultado fuera `null`, lo cual es incorrecto porque:

1. El `CapacitacionRequest` tiene `@NotBlank` en el campo `resultado`, por lo que nunca debería ser null
2. La validación debería verificar que el resultado esté entre 0 y 100, no que sea null
3. Esto causaba que las validaciones fallaran incorrectamente

## ✅ Solución Implementada

Se corrigió la validación para que:

1. **Valide que el resultado no sea nulo o vacío** (aunque ya está validado por `@NotBlank`, es una capa adicional de seguridad)
2. **Valide que el resultado sea un número válido** (parseando el String a Double)
3. **Valide que el resultado esté entre 0 y 100** usando `ValidationUtils.validarRango()`
4. **Valide que si certificado es true, el resultado debe ser >= 70** (regla de negocio)

### Código Corregido

```java
private void validarRequest(CapacitacionRequest request) {
    ValidationUtils.notNull(request, "El request no puede ser nulo");
    ValidationUtils.notNull(request.idEmpleado(), "El empleado es obligatorio");
    ValidationUtils.notNull(request.idCurso(), "El curso es obligatorio");

    // Validar que el resultado no sea nulo o vacío
    ValidationUtils.notBlank(request.resultado(), "El resultado es obligatorio");

    // Validar que el resultado sea un número válido y esté entre 0 y 100
    try {
        double resultadoNum = Double.parseDouble(request.resultado().trim());
        ValidationUtils.validarRango(resultadoNum, 0.0, 100.0, "resultado");

        // Validar que si certificado es true, el resultado debe ser >= 70
        if (Boolean.TRUE.equals(request.certificado()) && resultadoNum < 70.0) {
            throw new CapacitacionException("No puede marcar como certificado si el resultado es menor a 70");
        }
    } catch (NumberFormatException e) {
        throw new CapacitacionException("El resultado debe ser un número válido entre 0 y 100");
    }
}
```

## 📋 Archivo Modificado

- `src/main/java/org/example/apprrhh/capacitacion/application/CapacitacionService.java`

## 🔍 Validaciones Implementadas

1. **Resultado no nulo/vacío**: Usa `ValidationUtils.notBlank()`
2. **Resultado es número válido**: Usa `Double.parseDouble()` con manejo de excepciones
3. **Resultado entre 0 y 100**: Usa `ValidationUtils.validarRango(resultadoNum, 0.0, 100.0, "resultado")`
4. **Regla de negocio**: Si `certificado == true`, entonces `resultado >= 70`

## 🔄 Compatibilidad

- ✅ Compatible con el frontend que envía `resultado` como String
- ✅ Compatible con el mapper que convierte String a Double
- ✅ Mantiene las mismas excepciones (`CapacitacionException`)
- ✅ No afecta otros métodos del servicio
- ✅ Las validaciones de Jakarta Bean Validation (`@NotBlank`, `@NotNull`) siguen funcionando

## 🧪 Casos de Prueba

1. ✅ Crear capacitación con resultado válido (0-100) y certificado false
2. ✅ Crear capacitación con resultado >= 70 y certificado true
3. ❌ Crear capacitación con resultado < 70 y certificado true (debe fallar)
4. ❌ Crear capacitación con resultado > 100 (debe fallar)
5. ❌ Crear capacitación con resultado no numérico (debe fallar)
6. ❌ Crear capacitación con resultado null o vacío (debe fallar)

## 📝 Notas

- El frontend envía `resultado` como String (ej: "85.5")
- El mapper convierte el String a Double en la entidad
- La validación ahora es correcta y robusta
- Los mensajes de error son claros y específicos
