# Guía de Prueba: Módulo de Saldos de Vacaciones

## 📋 Situación Actual

**Problema identificado:** Las solicitudes de vacaciones que fueron aprobadas **ANTES** de implementar el listener no tienen saldos asociados, porque el listener no existía cuando se aprobaron.

**Solución:** El listener solo procesa eventos **NUEVOS**. Por lo tanto, necesitas crear nuevas solicitudes y aprobarlas para que se generen los saldos automáticamente.

---

## 🎯 Pasos para Probar el Módulo de Saldos

### **Opción 1: Crear una Nueva Solicitud y Aprobarla (RECOMENDADO)**

Esta es la forma más limpia de probar el sistema completo.

#### Paso 1: Verificar que existe al menos una Política de Vacaciones

**Importante:** El sistema necesita al menos una política de vacaciones para crear saldos automáticamente.

1. Ve al módulo de **Políticas de Vacaciones** (si existe en el frontend)
2. O verifica directamente en la base de datos:
   ```sql
   SELECT * FROM politicas_vacaciones;
   ```
3. Si no hay políticas, crea una:
   - Nombre: "Política Estándar"
   - Días anuales: 30 (o el valor que prefieras)
   - Reglas JSON: `{}`

#### Paso 2: Verificar que existe un Empleado

1. Ve al módulo de **Personal/Empleados**
2. Anota el **ID de un empleado** que vayas a usar (ejemplo: ID = 1)
3. Verifica que el empleado esté activo

#### Paso 3: Crear una Nueva Solicitud de Vacaciones

1. Ve al módulo de **Vacaciones → Solicitudes de Vacaciones**
2. Haz clic en el botón **"+"** (Nueva Solicitud)
3. Completa el formulario:
   - **Empleado:** Selecciona el empleado (ID que anotaste)
   - **Fecha de inicio:** Ejemplo: 15/01/2025
   - **Fecha de fin:** Ejemplo: 25/01/2025
   - **Estado:** PENDIENTE (se crea automáticamente)
4. Guarda la solicitud
5. **Anota el ID de la solicitud creada** (ejemplo: ID = 4)

#### Paso 4: Aprobar la Solicitud

1. En la lista de solicitudes, encuentra la solicitud que acabas de crear
2. Haz clic en **"Aprobar"** o cambia el estado a **APROBADA**
3. Completa los campos requeridos:
   - **Aprobado por:** Tu ID de usuario
   - **Comentarios:** (opcional) "Prueba de saldos"
4. Guarda los cambios

#### Paso 5: Verificar que se Creó el Saldo Automáticamente

**En el Backend (Logs):**
Revisa los logs del backend. Deberías ver mensajes como:

```
📋 Evento recibido: SolicitudVacacionesEstadoEvent - Empleado: 1, Solicitud: 4, Estado: APROBADA
🔄 Procesando solicitud aprobada ID: 4 para empleado: 1
🔍 Buscando saldo existente para empleado 1 en año 2025
📝 Creando nuevo saldo para empleado 1 en año 2025
✅ Saldo actualizado: empleado 1, año 2025, días tomados: X/30
✅ Movimiento vacacional creado exitosamente
```

**En el Frontend:**

1. Ve al módulo de **Vacaciones → Saldos de Vacaciones**
2. Ingresa:
   - **ID del Empleado:** 1 (el que usaste)
   - **Año:** 2025
3. Haz clic en **"Consultar Saldo"**
4. **Resultado esperado:** Deberías ver el saldo con:
   - Días asignados: 30 (según la política)
   - Días tomados: X (días hábiles de la solicitud aprobada)
   - Días disponibles: 30 - X

---

### **Opción 2: Re-aprobar una Solicitud Existente**

Si ya tienes solicitudes aprobadas y quieres generar sus saldos sin crear nuevas:

#### Paso 1: Identificar una Solicitud Aprobada

1. Ve a **Vacaciones → Solicitudes de Vacaciones**
2. Encuentra una solicitud con estado **APROBADA**
3. Anota:
   - **ID de la solicitud** (ejemplo: ID = 3)
   - **ID del empleado** (ejemplo: ID = 1)
   - **Año** de las vacaciones (ejemplo: 2025)

#### Paso 2: Cambiar el Estado Temporalmente

1. Edita la solicitud
2. Cambia el estado a **PENDIENTE** o **RECHAZADA**
3. Guarda los cambios

#### Paso 3: Volver a Aprobar

1. Edita la solicitud nuevamente
2. Cambia el estado a **APROBADA**
3. Guarda los cambios
4. **Esto disparará el evento y creará/actualizará el saldo**

#### Paso 4: Verificar el Saldo

Sigue el **Paso 5 de la Opción 1** para verificar que el saldo se creó.

---

### **Opción 3: Crear Saldo Manualmente (Solo para Pruebas)**

Si necesitas crear un saldo rápidamente para probar la visualización:

#### Usando el Backend (Postman/Thunder Client):

```http
POST http://localhost:9001/api/saldo-vacaciones
Content-Type: application/json
Authorization: Bearer {tu_token}

{
  "idEmpleado": 1,
  "idPolitica": 1,
  "anio": 2025,
  "diasAsignados": 30,
  "diasTomados": 10
}
```

**Nota:** Esta opción solo crea el saldo, pero no crea el movimiento vacacional asociado.

---

## 🔍 Verificación Completa

### 1. Verificar Saldo en Frontend

1. **Página de Consulta Individual:**

   - Ve a: **Vacaciones → Saldos de Vacaciones**
   - Ingresa ID de empleado y año
   - Haz clic en "Consultar Saldo"
   - **Resultado esperado:** Muestra el saldo con todos los detalles

2. **Página de Lista de Saldos:**
   - Ve a: **Vacaciones → Saldos → Lista de Saldos**
   - **Resultado esperado:** Muestra todos los saldos registrados
   - Puedes filtrar por empleado

### 2. Verificar Movimientos Vacacionales

1. Ve a: **Vacaciones → Movimientos Vacacionales**
2. Filtra por el empleado que usaste
3. **Resultado esperado:** Deberías ver un movimiento tipo **DEBITO**, origen **SOLICITUD**

### 3. Verificar en el Backend (Logs)

Revisa los logs del backend para confirmar que:

- ✅ El evento se recibió
- ✅ El saldo se creó/actualizó
- ✅ El movimiento se creó
- ✅ No hubo errores

---

## 🐛 Solución de Problemas

### Problema: "No hay saldo disponible" después de aprobar

**Posibles causas:**

1. **No hay políticas de vacaciones:**

   - **Solución:** Crea al menos una política de vacaciones

2. **El listener no se ejecutó:**

   - **Verificación:** Revisa los logs del backend
   - **Solución:** Verifica que el backend esté corriendo y que el listener esté registrado

3. **Error en el procesamiento:**

   - **Verificación:** Revisa los logs del backend para ver errores
   - **Solución:** Corrige el error según lo que aparezca en los logs

4. **El empleado no existe:**
   - **Verificación:** Verifica que el ID del empleado sea correcto
   - **Solución:** Usa un ID de empleado válido

### Problema: Error 404 al consultar saldo

**Causa:** El saldo no existe para ese empleado y año.

**Solución:**

- Asegúrate de haber aprobado una solicitud para ese empleado y año
- O crea el saldo manualmente usando la Opción 3

### Problema: El saldo no se actualiza al aprobar múltiples solicitudes

**Verificación:**

- Aproba varias solicitudes para el mismo empleado y año
- Consulta el saldo
- **Resultado esperado:** Los días tomados deberían acumularse

**Si no funciona:**

- Revisa los logs del backend
- Verifica que cada aprobación esté disparando el evento

---

## 📊 Flujo de Prueba Completo Recomendado

### Escenario de Prueba Completo:

1. **Preparación:**

   - ✅ Verificar que existe una política de vacaciones
   - ✅ Verificar que existe un empleado (ID = 1)

2. **Crear Solicitud 1:**

   - Crear solicitud para empleado 1
   - Fechas: 01/02/2025 - 10/02/2025 (10 días hábiles)
   - Aprobar la solicitud
   - **Verificar:** Saldo creado con 10 días tomados

3. **Crear Solicitud 2 (Mismo Empleado, Mismo Año):**

   - Crear otra solicitud para empleado 1
   - Fechas: 15/03/2025 - 20/03/2025 (5 días hábiles)
   - Aprobar la solicitud
   - **Verificar:** Saldo actualizado con 15 días tomados (10 + 5)

4. **Crear Solicitud 3 (Mismo Empleado, Año Diferente):**

   - Crear solicitud para empleado 1
   - Fechas: 01/01/2026 - 10/01/2026 (año 2026)
   - Aprobar la solicitud
   - **Verificar:** Se crea un nuevo saldo para el año 2026

5. **Verificar Lista de Saldos:**
   - Ir a la lista de saldos
   - Filtrar por empleado 1
   - **Verificar:** Deberías ver 2 saldos (año 2025 y 2026)

---

## ✅ Checklist de Verificación

Antes de considerar que el módulo funciona correctamente, verifica:

- [ ] Al aprobar una solicitud, se crea automáticamente un saldo
- [ ] El saldo muestra los días correctos (asignados según política, tomados según solicitudes)
- [ ] Al aprobar múltiples solicitudes, el saldo se actualiza acumulativamente
- [ ] Se crean movimientos vacacionales para cada solicitud aprobada
- [ ] La consulta de saldo por empleado y año funciona correctamente
- [ ] La lista de saldos muestra todos los saldos registrados
- [ ] Los logs del backend muestran el procesamiento correcto

---

## 📝 Notas Importantes

1. **El listener solo procesa eventos nuevos:** Las solicitudes aprobadas antes de implementar el listener no tienen saldos. Debes crear nuevas solicitudes o re-aprobar las existentes.

2. **Se requiere al menos una política:** El sistema necesita al menos una política de vacaciones para crear saldos automáticamente.

3. **Los saldos se crean por año:** Cada año tiene su propio saldo. Si un empleado tiene solicitudes en 2025 y 2026, tendrá 2 saldos diferentes.

4. **Los días se acumulan:** Si un empleado tiene múltiples solicitudes aprobadas en el mismo año, los días tomados se suman.

---

## 🚀 Comenzar la Prueba

**Recomendación:** Empieza con la **Opción 1** (Crear nueva solicitud y aprobar). Es la forma más limpia y te permitirá ver todo el flujo completo funcionando.

**Pasos rápidos:**

1. Crea una política de vacaciones (si no existe)
2. Crea una nueva solicitud de vacaciones
3. Aprueba la solicitud
4. Consulta el saldo en el frontend
5. ¡Deberías ver el saldo actualizado! 🎉

