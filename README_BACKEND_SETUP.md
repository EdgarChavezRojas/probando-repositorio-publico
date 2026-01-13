# Guía para levantar el backend de AppRRHH

Esta guía detalla todos los pasos necesarios para ejecutar el backend de AppRRHH, incluyendo la configuración de los contenedores Docker (Postgres y Redis), variables de entorno, certificados y ejecución de la aplicación.

---

## 1. Requisitos previos

- **Java 17 o superior** (recomendado OpenJDK 17)
- **Maven 3.8+**
- **Docker y Docker Compose**
- (Opcional) **pgAdmin** o **DBeaver** para administrar la base de datos

---

## 2. Variables de entorno necesarias

Configura las siguientes variables de entorno en tu sistema o en un archivo `.env` (si usas Docker Compose extendido):

- `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/rrhh`
- `SPRING_DATASOURCE_USERNAME=postgres`
- `SPRING_DATASOURCE_PASSWORD=root`
- `REDIS_HOST=localhost`
- `REDIS_PORT=6379`
- `REDIS_PASSWORD=` (vacío si no usas contraseña)
- `SERVER_PORT=9001` (puerto de la app, puedes cambiarlo)
- `SPRING_LIQUIBASE_CHANGELOG=classpath:changelog-master.xml`
- `SPRING_LIQUIBASE_ENABLED=true`
- `LIQUIBASE_DEFAULT_SCHEMA=public`
- `LIQUIBASE_DROP_FIRST=false`
- `LIQUIBASE_CLEAR_CHECKSUMS=false`
- `SERVER_SSL_ENABLED=false`
- `SERVER_SSL_KEYSTORE=classpath:Certs/keystore.p12`
- `SERVER_SSL_KEYSTORE_TYPE=PKCS12`
- `SERVER_SSL_KEYSTORE_PASSWORD=changeit`
- `SERVER_SSL_KEY_ALIAS=rrhh`
- `SERVER_HTTP_PORT=8080`
- `SECURITY_REQUIRE_SSL=false`
- `SERVER_FORWARD_HEADERS_STRATEGY=framework`
- `HIBERNATE_TIMEZONE=UTC`
- `SPRING_THREADS_VIRTUAL_ENABLED=true`
- `MANAGEMENT_EXPOSURE=health,info`
- `MANAGEMENT_HEALTH_DETAILS=when_authorized`
- `MANAGEMENT_HEALTH_RABBIT_ENABLED=false`
- `WEBSOCKET_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:4200,https://tu-dominio.com`
- `ALERTS_ENABLED=true`
- `ADMIN_EMAIL=admin@tu-empresa.com`
- `ENVERS_AUDIT_TABLE_SUFFIX=_auditoria`
- `ENVERS_REVISION_FIELD_NAME=revision`
- `ENVERS_REVISION_TYPE_FIELD_NAME=tipo_revision`
- `FIREBASE_SERVICE_ACCOUNT_KEY=`
- `FIREBASE_SERVICE_ACCOUNT_FILE=`
- `CORS_ALLOWED_ORIGINS=`
- `CORS_ALLOWED_METHODS=GET,POST,PUT,PATCH,DELETE,OPTIONS`
- `CORS_ALLOWED_HEADERS=Authorization,Content-Type,X-Request-Id,Idempotency-Key`
- `CORS_ALLOW_CREDENTIALS=false`
- `SPRING_MAIL_HOST=smtp.gmail.com`
- `SPRING_MAIL_PORT=587`
- `SPRING_MAIL_USERNAME=`
- `SPRING_MAIL_PASSWORD=`
- `SPRING_MAIL_SMTP_AUTH=true`
- `SPRING_MAIL_STARTTLS=true`
- `SPRING_MAIL_CONNECTION_TIMEOUT=5000`
- `SPRING_MAIL_TIMEOUT=10000`
- `SPRING_MAIL_WRITETIMEOUT=10000`
- `SPRING_MAIL_DEBUG=false`
- `SPRING_MAIL_SSL_TRUST=smtp.gmail.com`
- `SPRING_MAIL_CONNECTION_POOL_SIZE=10`
- `SPRING_MAIL_CONNECTION_POOL_TIMEOUT=30000`
- `REDIS_TIMEOUT=2000ms`
- `AUTH_RATE_LIMIT_MAX=5`
- `AUTH_RATE_LIMIT_WINDOW=1`
- `API_RATE_LIMIT_MAX=100`
- `API_RATE_LIMIT_WINDOW=1`
- `OAUTH2_GOOGLE_CLIENT_ID=`
- `OAUTH2_GOOGLE_CLIENT_SECRET=`
- `OAUTH2_GOOGLE_SCOPE=openid,email,profile`
- `LOG_LEVEL_SECURITY=DEBUG`
- `LOG_LEVEL_HIBERNATE_SQL=DEBUG`
- `LOG_LEVEL_HIBERNATE_BINDER=TRACE`
- `LOG_LEVEL_WEB=INFO`

> **Nota:** Si alguna variable no está definida, la aplicación usará el valor por defecto indicado en el archivo `application.properties`. Revisa y ajusta según tus necesidades.

Opcionales para email, Firebase, etc. (ver `application.properties` para más detalles).

---

## 3. Levantar los contenedores Docker

### 3.1. Base de datos Postgres + pgvector

En la carpeta `dockers/` ejecuta:

```sh
docker-compose -f docker-compose-postgres.yml up -d
```

Esto creará un contenedor con:
- Imagen: `pgvector/pgvector:0.8.1-pg17-trixie`
- Usuario: `postgres` / Contraseña: `root`
- Base de datos: `rrhh`
- Puerto: `5432`
- Volumen persistente: `data`

#### Seguridad y autenticación
- El archivo `initdb/pg_hba.conf` está preparado para usar `scram-sha-256`.
- Si necesitas personalizar la autenticación, descomenta los mounts en el `docker-compose-postgres.yml`.

**IMPORTANTE:**
Después de levantar el contenedor, debes conectarte a la base de datos y ejecutar el siguiente comando para habilitar la extensión pgvector:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Puedes hacerlo desde psql, pgAdmin o DBeaver, conectándote a la base de datos `rrhh`.

### 3.2. Redis

En la carpeta `dockers/` ejecuta:

```sh
docker-compose -f docker-compose-redis.yml up -d
```

Esto creará un contenedor con:
- Imagen: `redis:7.2`
- Puerto: `6379`
- Volumen persistente: `redis_data`

---

## 4. Certificados y HTTPS (opcional)

- Los certificados están en `src/main/resources/Certs/`.
- Por defecto, HTTPS está desactivado. Para activarlo, ajusta en `application.properties`:
  - `server.ssl.enabled=true`
  - `server.ssl.key-store=classpath:Certs/keystore.p12`
  - `server.ssl.key-store-password=changeit` (o tu contraseña)

---

## 5. Configuración de la aplicación

- El archivo principal de configuración es `src/main/resources/application.properties`.
- Usa variables de entorno para sobreescribir valores sensibles.
- Puedes crear archivos de propiedades por perfil (`application-dev.properties`, etc.)

---

## 6. Compilar y ejecutar el backend

Desde la raíz del proyecto:

```sh
mvn clean package
java -jar target/rrhh-backend-1.0.0.jar
```

O bien, si usas Spring Boot Devtools:

```sh
mvn spring-boot:run
```

---

## 7. Acceso y pruebas

- API disponible en: `http://localhost:9001` (o el puerto que definas)
- Swagger/OpenAPI: revisa si está habilitado en `/swagger-ui.html` o `/api-docs`
- Base de datos: conecta con `localhost:5432`, usuario `postgres`, contraseña `root`, base `rrhh`
- Redis: conecta con `localhost:6379`

---

## 8. Troubleshooting

- Si tienes errores de autenticación, revisa que las variables de entorno coincidan con las del contenedor.
- Si el puerto 5432 está ocupado, verifica que no haya otro Postgres local corriendo.
- Para limpiar datos, puedes borrar los volúmenes de Docker:
  ```sh
  docker volume rm apprrhh_data apprrhh_redis_data
  ```
- Revisa los logs de los contenedores con:
  ```sh
  docker logs postgres-pgvector
  docker logs redis-rate-limit
  ```

---

## 9. Otros detalles

- El backend usa Liquibase para migraciones automáticas (ver `changelog-master.xml`).
- Si usas autenticación, revisa la configuración de JWT y OAuth2 en el código fuente.
- Para notificaciones push, configura Firebase correctamente.

---

**¡Listo! Con esto deberías poder levantar el backend de AppRRHH en tu entorno local.**
