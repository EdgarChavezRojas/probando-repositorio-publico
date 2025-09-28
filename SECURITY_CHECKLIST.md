# 🔒 CHECKLIST DE SEGURIDAD PARA PRODUCCIÓN - AppRRHH

## ⚠️ CRÍTICO - NO DESPLEGAR SIN COMPLETAR ESTOS PASOS

### 🚨 **1. GESTIÓN DE SECRETOS (PRIORIDAD MÁXIMA)**
- [ ] **Eliminar secretos hardcodeados**:
  - [ ] Regenerar Google OAuth Client Secret
  - [ ] Rotar password de correo electrónico 
  - [ ] Cambiar keystore password por defecto
  - [ ] Rotar credenciales de base de datos
  - [ ] Mover Firebase service account a variable de entorno

- [ ] **Configurar variables de entorno**:
  ```bash
  # Copiar .env.production.example y completar con valores reales
  cp .env.production.example .env.production
  ```

### 🔐 **2. CONFIGURACIÓN HTTPS**
- [ ] **Certificado SSL válido**:
  - [ ] Obtener certificado de CA confiable (Let's Encrypt, DigiCert, etc.)
  - [ ] Configurar keystore con certificado válido
  - [ ] Verificar que `server.ssl.enabled=true` en producción

- [ ] **Configuración TLS**:
  - [ ] Solo TLS 1.2 y 1.3 habilitados
  - [ ] Redirección automática HTTP → HTTPS
  - [ ] HSTS habilitado con preload

### 🛡️ **3. BASE DE DATOS**
- [ ] **Usuario dedicado**:
  - [ ] Crear usuario específico para la aplicación (no usar postgres/root)
  - [ ] Aplicar principio de menor privilegio
  - [ ] Password fuerte (mínimo 20 caracteres)

- [ ] **Configuración DDL**:
  - [ ] `spring.jpa.hibernate.ddl-auto=validate` en producción
  - [ ] Scripts de migración versionados
  - [ ] Backup automático configurado

### 🌐 **4. NETWORK Y CORS**
- [ ] **CORS restrictivo**:
  - [ ] Solo dominios específicos en `cors.allowed-origins`
  - [ ] Remover `localhost` de CORS en producción
  - [ ] Verificar headers permitidos

- [ ] **Firewall**:
  - [ ] Solo puertos necesarios abiertos (443, 8443)
  - [ ] Restricciones por IP si es posible
  - [ ] WAF configurado (Cloudflare, AWS WAF, etc.)

### 📊 **5. MONITOREO Y LOGGING**
- [ ] **Actuator seguro**:
  - [ ] Solo endpoints esenciales expuestos
  - [ ] Puerto separado para management
  - [ ] Autenticación en endpoints sensibles

- [ ] **Logging**:
  - [ ] Logs de seguridad habilitados
  - [ ] No logear información sensible
  - [ ] Rotación de logs configurada

### 🔑 **6. AUTENTICACIÓN Y AUTORIZACIÓN**
- [ ] **JWT**:
  - [ ] Tiempo de expiración corto (2 horas máximo)
  - [ ] Claves RSA de 2048 bits mínimo
  - [ ] Rotación de claves planificada

- [ ] **Rate Limiting**:
  - [ ] Redis configurado para rate limiting
  - [ ] Límites apropiados para endpoints de auth
  - [ ] Monitoreo de intentos fallidos

## 📋 **VALIDACIÓN PRE-DESPLIEGUE**

### ✅ **Tests de Seguridad**
```bash
# 1. Verificar que no hay secretos en código
git log --all --full-history -- "*.properties" | grep -i "password\|secret\|key"

# 2. Escaneo de vulnerabilidades
mvn clean compile
mvn org.owasp:dependency-check-maven:check

# 3. Test con perfil de producción
SPRING_PROFILES_ACTIVE=prod mvn test
```

### 🔍 **Verificaciones de Runtime**
- [ ] **HTTPS funcionando**: `curl -I https://your-app.com/actuator/health`
- [ ] **Rate limiting activo**: Hacer múltiples requests a `/api/auth/login`
- [ ] **Headers de seguridad**: Verificar CSP, HSTS, X-Frame-Options
- [ ] **OAuth2 funcionando**: Test de login con Google
- [ ] **JWT válido**: Verificar expiración y revocación

## 🚀 **CONFIGURACIÓN DE DESPLIEGUE**



### **Variables de Entorno de Producción**
```bash
# Base de datos
export DATABASE_URL="jdbc:postgresql://prod-db:5432/rrhh_prod"
export DATABASE_USERNAME="rrhh_app_user"
export DATABASE_PASSWORD="your-super-strong-password-here"

# SSL
export SSL_KEYSTORE_PATH="/etc/ssl/certs/app-keystore.p12"
export SSL_KEYSTORE_PASSWORD="your-keystore-password"

# OAuth2 (REGENERAR ESTOS)
export GOOGLE_CLIENT_ID="new-client-id"
export GOOGLE_CLIENT_SECRET="new-client-secret"

# Otros
export CORS_ALLOWED_ORIGINS="https://app.yourcompany.com"
export SPRING_PROFILES_ACTIVE="prod"
```

## 📈 **MEJORAS POST-DESPLIEGUE**
- [ ] Implementar 2FA para usuarios admin
- [ ] Configurar alertas de seguridad
- [ ] Audit logs a SIEM
- [ ] Pentesting periódico
- [ ] Rotación automática de secretos

## 🆘 **CONTACTOS DE EMERGENCIA**
- DevOps: [contact]
- Security Team: [contact]  
- DBA: [contact]

---
**Fecha de última actualización**: 27/09/2025
**Responsable de seguridad**: [Tu nombre]
