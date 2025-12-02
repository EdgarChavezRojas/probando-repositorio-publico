# Cambios Aplicados al CapacitacionMapper

## ✅ Cambios Realizados

Se ha modificado el `CapacitacionMapper` para resolver correctamente las entidades `Empleado` y `Curso` desde los IDs que vienen en el `CapacitacionRequest`.

### Cambios en el Mapper

1. **Convertido de `interface` a `abstract class`**: Esto permite agregar métodos auxiliares con lógica personalizada.

2. **Agregados métodos auxiliares para resolver entidades**:

   - `resolveEmpleado(Long idEmpleado)`: Busca el empleado por ID y lanza excepción si no existe
   - `resolveCurso(Long idCurso)`: Busca el curso por ID y lanza excepción si no existe
   - `parseResultado(String resultado)`: Convierte el String resultado a Double

3. **Inyección de dependencias**: Los repositorios `EmpleadoRepository` y `CursoRepository` se inyectan usando `@Autowired` en métodos setter.

4. **Mapeo actualizado**: Los métodos `toEntity` y `updateFromRequest` ahora usan los métodos auxiliares con `@Named` y `qualifiedByName` para resolver las entidades.

## 📋 Archivo Modificado

- `src/main/java/org/example/apprrhh/capacitacion/application/mapper/CapacitacionMapper.java`

## 🔍 Cómo Funciona

Cuando se llama a `mapper.toEntity(request)`, MapStruct:

1. Toma el `idEmpleado` del request
2. Llama a `resolveEmpleado(idEmpleado)` que busca el empleado en la base de datos
3. Si no existe, lanza `CapacitacionException` con mensaje claro
4. Hace lo mismo para el curso con `resolveCurso(idCurso)`
5. Convierte el `resultado` String a Double usando `parseResultado`

## ⚠️ Nota Importante

El mapper ahora lanzará `CapacitacionException` (no `NoResourceFoundException`) cuando:

- El empleado no existe: "Empleado no encontrado con ID: X"
- El curso no existe: "Curso no encontrado con ID: X"
- El resultado no es un número válido: "El resultado debe ser un número válido: X"

Esto proporcionará mensajes de error más claros y específicos.

## 🧪 Pruebas Recomendadas

1. Intentar crear una capacitación con un empleado que existe
2. Intentar crear una capacitación con un empleado que NO existe (debe dar error claro)
3. Intentar crear una capacitación con un curso que existe
4. Intentar crear una capacitación con un curso que NO existe (debe dar error claro)
5. Verificar que las capacitaciones existentes sigan funcionando correctamente

## 🔄 Compatibilidad

- ✅ No afecta el método `toDTO` (solo lectura)
- ✅ No afecta otros métodos del servicio
- ✅ Mantiene la misma estructura de excepciones (`CapacitacionException`)
- ✅ Compatible con el código existente
