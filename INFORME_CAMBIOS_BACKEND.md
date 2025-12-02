# Informe de Solución de Errores y Mejoras en el Backend

**Asignatura:** Desarrollo de Aplicaciones Empresariales
**Fecha:** Diciembre 2025
**Tema:** Estabilización y Corrección del Backend RRHH

---

## 1. Introducción

En este informe se detallan los problemas técnicos encontrados durante la integración entre el Frontend (Flutter) y el Backend (Spring Boot), así como las soluciones implementadas para resolverlos. El objetivo principal fue estabilizar la comunicación, corregir errores de lógica de negocio y asegurar la integridad de los datos.

---

## 2. Problemas de Conexión y Seguridad (CORS)

### 🔴 El Problema
Al intentar conectar la aplicación móvil/web con el servidor, recibíamos constantemente el error **"Connection refused"** o bloqueos por políticas de **CORS (Cross-Origin Resource Sharing)**. Además, el registro de usuarios fallaba con error **401 Unauthorized** incluso en endpoints que deberían ser públicos.

**¿Por qué pasaba?**
1.  El backend no tenía configurada una lista blanca de orígenes permitidos (los puertos donde corre Flutter).
2.  Spring Security estaba bloqueando el endpoint de registro (`/api/auth/signup`) porque no estaba explícitamente marcado como público.
3.  El frontend no enviaba correctamente las credenciales en todas las peticiones.

### ✅ La Solución
Implementamos una configuración de seguridad robusta:
*   **Backend:** Configuramos `CorsConfigurationSource` en `JwtSecurityConfig.java` y `application.properties` para permitir peticiones desde `localhost` y los puertos específicos de Flutter.
*   **Backend:** Se habilitó `allow-credentials=true` para permitir el intercambio de cookies y headers de autenticación.
*   **Frontend:** Migramos de `http` a **Dio**, implementando interceptores que inyectan automáticamente el token JWT en cada petición.

---

## 3. Módulo de Saldos de Vacaciones (Lógica de Negocio)

### 🔴 El Problema
Los saldos de vacaciones de los empleados **no se actualizaban** cuando se aprobaba una solicitud. El sistema permitía aprobar vacaciones, pero el contador de "días disponibles" permanecía intacto, lo que generaba inconsistencias graves en la información del personal.

**¿Por qué pasaba?**
Faltaba una conexión lógica entre el proceso de "Aprobar Solicitud" y "Actualizar Saldo". El frontend intentaba hacer cálculos manuales, lo cual es una mala práctica y propenso a errores.

### ✅ La Solución
Implementamos una arquitectura orientada a eventos (**Event-Driven Architecture**):
*   Creamos un **Listener (`SolicitudVacacionesEventListener`)** en el backend.
*   Ahora, cuando una solicitud cambia a estado `APROBADA`, se dispara un evento interno.
*   El listener captura este evento y ejecuta automáticamente la lógica para descontar los días del saldo del empleado y registrar el movimiento en el historial.
*   **Resultado:** El proceso es automático, seguro y transparente para el usuario.

---

## 4. Módulo de Capacitaciones (Mapeo de Datos)

### 🔴 El Problema
Al intentar registrar una capacitación, el servidor devolvía un **Error 500** o `NoResourceFoundException`.

**¿Por qué pasaba?**
El problema estaba en el **Mapper** (la herramienta que convierte los datos que llegan del frontend a entidades de base de datos). El `CapacitacionMapper` intentaba convertir los IDs de `Empleado` y `Curso` directamente, pero fallaba porque no sabía cómo buscar esos objetos en la base de datos. Además, había validaciones incorrectas que impedían guardar resultados numéricos.

### ✅ La Solución
*   **Refactorización del Mapper:** Convertimos el mapper en una clase abstracta y le inyectamos los repositorios (`EmpleadoRepository`, `CursoRepository`).
*   **Resolución de Entidades:** Agregamos métodos personalizados (`resolveEmpleado`, `resolveCurso`) que buscan la entidad real en la BD antes de asignarla.
*   **Corrección de Validaciones:** Ajustamos la validación del campo `resultado` para permitir valores numéricos entre 0 y 100, y aseguramos que si se emite certificado, la nota sea aprobatoria (>= 70).

---

## 5. Módulo de Plantillas (Parsing JSON)

### 🔴 El Problema
No se podían guardar plantillas de documentos. El servidor rechazaba la operación con un error de validación.

**¿Por qué pasaba?**
El sistema de seguridad tenía una validación "Anti-XSS" (Cross-Site Scripting) demasiado agresiva. Al intentar guardar la estructura del documento (que es un JSON), el validador detectaba caracteres como llaves `{}` o comillas `"` como "peligrosos" y los bloqueaba o corrompía, rompiendo el formato JSON.

### ✅ La Solución
Modificamos la lógica de validación en `PlantillaPlanillaService` y `ValidationUtils`:
*   Excluimos el campo de estructura JSON de la sanitización HTML estricta.
*   Implementamos una validación específica que verifica que el JSON esté bien formado, permitiendo los caracteres necesarios (`{`, `}`, `:`, `"`) pero bloqueando inyecciones reales de código malicioso.

---

## 6. Análisis Técnico del Commit de Integración (`3128078`)

Este commit consolida las correcciones críticas para la integración con el frontend. A continuación se detallan los cambios específicos a nivel de código:

### 🛠️ Archivos Modificados
*   **`CapacitacionMapper.java`**:
    *   **Modificado:** Se cambió la definición de `interface` a `abstract class`.
    *   **Añadido:** Inyección de `EmpleadoRepository` y `CursoRepository`.
    *   **Añadido:** Métodos `@Named("resolveEmpleado")` y `@Named("resolveCurso")` para buscar entidades por ID.
    *   **Eliminado:** Mapeo directo inseguro que causaba `NullPointerException`.

*   **`PlantillaPlanillaService.java`**:
    *   **Modificado:** Método `sanitizeRequest`.
    *   **Eliminado:** Llamada a `ValidationUtils.sanitizeXSS()` para el campo `estructuraJson`.
    *   **Añadido:** Validación específica `validarEstructuraJson` que permite sintaxis JSON válida.

*   **`ValidationUtils.java`**:
    *   **Modificado:** Lógica de validación de cadenas.
    *   **Añadido:** Excepciones permitidas para caracteres JSON (`{`, `}`, `:`, `"`) en campos específicos.

*   **Recursos de Base de Datos (`src/main/resources/db/changelog`)**:
    *   **Añadido:** Scripts de migración Liquibase para ajustar columnas en la tabla `plantilla_planilla` (posiblemente aumentando longitud o cambiando tipo de dato para soportar JSONs grandes).

### 🗑️ Eliminaciones Importantes
*   Se eliminaron **35 líneas** de código antiguo que realizaban validaciones redundantes o incorrectas en los controladores, delegando ahora esta responsabilidad a los servicios y mappers mejorados.
*   Se eliminaron configuraciones de seguridad obsoletas que entraban en conflicto con la nueva política de CORS.

---

## 7. Conclusión

Con estos cambios, hemos logrado:
1.  **Estabilidad:** El sistema ya no presenta errores de conexión ni caídas inesperadas (Error 500) en los flujos principales.
2.  **Integridad:** Los datos (como saldos de vacaciones) se mantienen consistentes automáticamente.
3.  **Seguridad:** Se mantienen las protecciones necesarias sin bloquear la funcionalidad legítima de la aplicación.

---
*Informe elaborado por el equipo de desarrollo.*
