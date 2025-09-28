#!/bin/bash

# 🔒 Security Validation Script para AppRRHH
# Ejecutar antes de cada despliegue a producción

echo "🔍 INICIANDO VALIDACIÓN DE SEGURIDAD..."

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

ERRORS=0
WARNINGS=0

# 1. Verificar que no hay secretos hardcodeados
echo -e "\n📋 1. Verificando secretos hardcodeados..."
if git log --all --full-history -- "*.properties" "*.yml" "*.yaml" | grep -qi "password.*=\|secret.*=\|key.*=.*[a-zA-Z0-9]"; then
    echo -e "${RED}❌ CRÍTICO: Secretos encontrados en historial de Git${NC}"
    echo "   Archivos afectados:"
    git log --all --full-history --name-only -- "*.properties" "*.yml" "*.yaml" | grep -E "\.(properties|yml|yaml)$" | sort -u
    ERRORS=$((ERRORS + 1))
else
    echo -e "${GREEN}✅ No se encontraron secretos hardcodeados${NC}"
fi

# 2. Verificar variables de entorno requeridas
echo -e "\n🔐 2. Verificando variables de entorno..."
REQUIRED_VARS=(
    "DATABASE_PASSWORD"
    "GOOGLE_CLIENT_SECRET"
    "MAIL_PASSWORD"
    "SSL_KEYSTORE_PASSWORD"
    "FIREBASE_SERVICE_ACCOUNT_KEY"
)

for var in "${REQUIRED_VARS[@]}"; do
    if [ -z "${!var}" ]; then
        echo -e "${RED}❌ Variable de entorno faltante: $var${NC}"
        ERRORS=$((ERRORS + 1))
    else
        echo -e "${GREEN}✅ $var configurada${NC}"
    fi
done

# 3. Verificar perfil de producción
echo -e "\n🚀 3. Verificando configuración de producción..."
if [ "$SPRING_PROFILES_ACTIVE" != "prod" ]; then
    echo -e "${RED}❌ CRÍTICO: SPRING_PROFILES_ACTIVE debe ser 'prod'${NC}"
    echo "   Actual: ${SPRING_PROFILES_ACTIVE:-'no definido'}"
    ERRORS=$((ERRORS + 1))
else
    echo -e "${GREEN}✅ Perfil de producción activo${NC}"
fi

# 4. Verificar certificado SSL
echo -e "\n🔒 4. Verificando certificado SSL..."
if [ -n "$SSL_KEYSTORE_PATH" ] && [ -f "$SSL_KEYSTORE_PATH" ]; then
    echo -e "${GREEN}✅ Keystore encontrado: $SSL_KEYSTORE_PATH${NC}"
    # Verificar validez del certificado (requiere keytool)
    if command -v keytool >/dev/null 2>&1; then
        if keytool -list -keystore "$SSL_KEYSTORE_PATH" -storepass "$SSL_KEYSTORE_PASSWORD" >/dev/null 2>&1; then
            echo -e "${GREEN}✅ Keystore válido${NC}"
        else
            echo -e "${RED}❌ Keystore inválido o password incorrecto${NC}"
            ERRORS=$((ERRORS + 1))
        fi
    else
        echo -e "${YELLOW}⚠️  No se puede verificar keystore (keytool no disponible)${NC}"
        WARNINGS=$((WARNINGS + 1))
    fi
else
    echo -e "${RED}❌ Keystore no encontrado: ${SSL_KEYSTORE_PATH:-'no definido'}${NC}"
    ERRORS=$((ERRORS + 1))
fi

# 5. Verificar conexión a base de datos
echo -e "\n🗄️  5. Verificando conexión a base de datos..."
if [ -n "$DATABASE_URL" ]; then
    echo -e "${GREEN}✅ DATABASE_URL configurada${NC}"
    # Test de conexión (requiere psql)
    if command -v psql >/dev/null 2>&1; then
        if echo "SELECT 1;" | psql "$DATABASE_URL" >/dev/null 2>&1; then
            echo -e "${GREEN}✅ Conexión a base de datos exitosa${NC}"
        else
            echo -e "${RED}❌ No se puede conectar a la base de datos${NC}"
            ERRORS=$((ERRORS + 1))
        fi
    else
        echo -e "${YELLOW}⚠️  No se puede probar conexión (psql no disponible)${NC}"
        WARNINGS=$((WARNINGS + 1))
    fi
else
    echo -e "${RED}❌ DATABASE_URL no configurada${NC}"
    ERRORS=$((ERRORS + 1))
fi

# 6. Verificar dependencias con vulnerabilidades conocidas
echo -e "\n🔍 6. Escaneando vulnerabilidades en dependencias..."
if mvn org.owasp:dependency-check-maven:check -DskipTests >/dev/null 2>&1; then
    echo -e "${GREEN}✅ Escaneo de vulnerabilidades completado${NC}"
    if [ -f "target/dependency-check-report.html" ]; then
        HIGH_VULNS=$(grep -c "severity.*HIGH" target/dependency-check-report.html 2>/dev/null || echo "0")
        CRITICAL_VULNS=$(grep -c "severity.*CRITICAL" target/dependency-check-report.html 2>/dev/null || echo "0")

        if [ "$CRITICAL_VULNS" -gt 0 ]; then
            echo -e "${RED}❌ $CRITICAL_VULNS vulnerabilidades CRÍTICAS encontradas${NC}"
            ERRORS=$((ERRORS + 1))
        elif [ "$HIGH_VULNS" -gt 0 ]; then
            echo -e "${YELLOW}⚠️  $HIGH_VULNS vulnerabilidades ALTAS encontradas${NC}"
            WARNINGS=$((WARNINGS + 1))
        fi
    fi
else
    echo -e "${YELLOW}⚠️  No se pudo ejecutar escaneo de vulnerabilidades${NC}"
    WARNINGS=$((WARNINGS + 1))
fi

# 7. Verificar configuración de CORS
echo -e "\n🌐 7. Verificando configuración CORS..."
if echo "$CORS_ALLOWED_ORIGINS" | grep -q "localhost"; then
    echo -e "${RED}❌ CRÍTICO: CORS permite localhost en producción${NC}"
    ERRORS=$((ERRORS + 1))
elif [ -n "$CORS_ALLOWED_ORIGINS" ]; then
    echo -e "${GREEN}✅ CORS configurado correctamente${NC}"
else
    echo -e "${YELLOW}⚠️  CORS_ALLOWED_ORIGINS no definido${NC}"
    WARNINGS=$((WARNINGS + 1))
fi

# 8. Verificar que Firebase service account no está en filesystem
echo -e "\n🔥 8. Verificando Firebase security..."
if [ -f "firebase-service-account.json" ]; then
    echo -e "${RED}❌ CRÍTICO: firebase-service-account.json no debe estar en producción${NC}"
    echo "   Usar variable de entorno FIREBASE_SERVICE_ACCOUNT_KEY"
    ERRORS=$((ERRORS + 1))
elif [ -n "$FIREBASE_SERVICE_ACCOUNT_KEY" ]; then
    echo -e "${GREEN}✅ Firebase configurado via variable de entorno${NC}"
else
    echo -e "${YELLOW}⚠️  Firebase no configurado${NC}"
    WARNINGS=$((WARNINGS + 1))
fi

# Resumen
echo -e "\n📊 RESUMEN DE VALIDACIÓN:"
echo -e "   Errores críticos: ${RED}$ERRORS${NC}"
echo -e "   Advertencias: ${YELLOW}$WARNINGS${NC}"

if [ $ERRORS -gt 0 ]; then
    echo -e "\n${RED}🚨 DESPLIEGUE BLOQUEADO${NC}"
    echo -e "   Debe corregir todos los errores críticos antes de continuar."
    exit 1
elif [ $WARNINGS -gt 0 ]; then
    echo -e "\n${YELLOW}⚠️  DESPLIEGUE CON ADVERTENCIAS${NC}"
    echo -e "   Se recomienda revisar las advertencias antes de continuar."
    exit 2
else
    echo -e "\n${GREEN}🎉 VALIDACIÓN EXITOSA${NC}"
    echo -e "   La aplicación está lista para producción."
    exit 0
fi
