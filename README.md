# RRHH Backend

Sistema de gestión de recursos humanos para empresas, desarrollado en Java con Spring Boot. Permite administrar empleados, planillas, egresos, ingresos, antigüedad, evaluaciones de desempeño, reportes en PDF y más.

## Objetivo
Automatizar y centralizar la gestión de procesos de RRHH, facilitando la administración de empleados, generación de reportes, control de antigüedad, egresos, ingresos y evaluaciones, todo bajo una arquitectura hexagonal y buenas prácticas de DDD.

## Características principales
- Gestión de empleados y grupos.
- Administración de planillas y boletas de ingreso/egreso.
- Control de antigüedad y cálculo de bonificaciones.
- Evaluaciones de desempeño.
- Exportación de reportes en PDF.
- Endpoints RESTful seguros y documentados.
- Arquitectura hexagonal y DDD.
- Integración con base de datos PostgreSQL.

## Tecnologías utilizadas
- Java 17+
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Lombok
- MapStruct
- Apache PDFBox (para generación de PDFs)
- Swagger/OpenAPI (documentación de endpoints)
- Maven

## Requisitos previos
- Java JDK 17 o superior
- Maven
- PostgreSQL (o el motor de base de datos configurado en `application.properties`)
- Git

## Instalación y configuración

1. **Clona el repositorio:**
   ```
   git clone https://github.com/tu-usuario/tu-repo.git
   cd tu-repo
   ```

2. **Configura la base de datos:**
   - Edita el archivo `src/main/resources/application.properties` y coloca tus credenciales de PostgreSQL:
     ```
     spring.datasource.url=jdbc:postgresql://localhost:5432/rrhh
     spring.datasource.username=tu_usuario
     spring.datasource.password=tu_contraseña
     ```

3. **Instala dependencias y compila el proyecto:**
   ```
   mvn clean install
   ```

4. **Ejecuta la aplicación:**
   ```
   mvn spring-boot:run
   ```
   o ejecuta el JAR generado en `/target`:
   ```
   java -jar target/rrhh-backend-1.0.0.jar
   ```

5. **Accede a la API:**
   - Los endpoints estarán disponibles en `http://localhost:9001/api/`
   - La documentación Swagger estará en `http://localhost:9001/swagger-ui.html` o `/swagger-ui/index.html`

## Estructura del proyecto
- `src/main/java/org/example/apprrhh/` - Código fuente principal.
- `src/main/resources/` - Archivos de configuración y recursos.
- `data/` - Archivos PDF de currículums y descripciones de puesto.
- `test/` - Pruebas unitarias y de integración.
- `target/` - Archivos generados por Maven (no subir a GitHub).

## Principales endpoints
- `/api/empleados` - Gestión de empleados.
- `/api/grupo-planilla` - Gestión de grupos de planilla.
- `/api/egresos` - Gestión de egresos de empleados.
- `/api/ingresos` - Gestión de ingresos de empleados.
- `/api/historial-antiguedad` - Control de antigüedad.
- `/api/evaluacion-desempeno` - Evaluaciones de desempeño.
- `/api/boletas-ingresos` y `/api/boletas-egresos` - Boletas.
- `/api/egresos/reporte/{periodo}` - Exportación de reportes en PDF.

## Seguridad
- Autenticación por JWT (configurable).
- Endpoints protegidos por roles.

## Buenas prácticas y arquitectura
- DDD (Domain Driven Design).
- Arquitectura hexagonal (puertos y adaptadores).
- Uso de DTOs para evitar problemas de serialización.
- Repositorios y servicios desacoplados.

## Contribuir
1. Haz un fork del repositorio.
2. Crea una rama para tu feature o fix.
3. Haz tus cambios y crea un pull request.

## Licencia
Este proyecto está bajo la licencia MIT.

