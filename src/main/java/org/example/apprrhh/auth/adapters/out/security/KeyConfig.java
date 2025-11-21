package org.example.apprrhh.auth.adapters.out.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Slf4j
@Component
@RequiredArgsConstructor
public class KeyConfig {
    private final ResourceLoader resourceLoader;


    @Value("${RSA_PUBLIC_KEY_BASE64:}")
    private String publicKey;

    @Value("${RSA_PRIVATE_KEY_BASE64:}")
    private String privateKey;


    @Value("${jwt.certs.public-path:classpath:Certs/public.pem}")
    private String publicKeyPath;

    @Value("${jwt.certs.private-path:classpath:Certs/private.pem}")
    private String privateKeyPath;

    @Bean
    public RSAPublicKey jwtPublicKey() throws Exception {
        byte[] keyBytes;

        if (publicKey != null && !publicKey.isBlank()) {
            log.info(" Cargando Clave Pública desde Variable de Entorno");
            // Esta función arreglará el error "extra data"
            keyBytes = cleanAndDecode(publicKey);
        } else {
            log.info(" Cargando Clave Pública desde Archivo: {}", publicKeyPath);
            String fileContent = loadFromFile(publicKeyPath);
            keyBytes = cleanAndDecode(fileContent);
        }

        return (RSAPublicKey) KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(keyBytes));
    }

    @Bean
    public RSAPrivateKey jwtPrivateKey() throws Exception {
        byte[] keyBytes;

        if (privateKey != null && !privateKey.isBlank()) {
            log.info(" Cargando Clave Privada desde Variable de Entorno");
            keyBytes = cleanAndDecode(privateKey);
        } else {
            log.info(" Cargando Clave Privada desde Archivo: {}", privateKeyPath);
            String fileContent = loadFromFile(privateKeyPath);
            keyBytes = cleanAndDecode(fileContent);
        }

        return (RSAPrivateKey) KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
    }


    /**
     * 1. Intenta decodificar Base64 directo.
     * 2. Si el resultado parece ser texto PEM (comienza con -), lo limpia y vuelve a decodificar.
     */
    private byte[] cleanAndDecode(String input) {
        // Paso 1: Limpieza básica de espacios
        String cleaned = input.replaceAll("\\s+", "");

        try {
            // Intentamos decodificar directamente
            byte[] decoded = Base64.getDecoder().decode(cleaned);


            // Si el usuario subió el Base64 de un archivo PEM completo, el resultado 'decoded'
            // será el texto ASCII del PEM (ej: "-----BEGIN...").
            // Debemos detectar esto y limpiar los encabezados.
            String content = new String(decoded, StandardCharsets.UTF_8);
            if (content.contains("-----BEGIN")) {
                log.info(" Detectado formato PEM anidado. Limpiando encabezados...");
                return decodePemContent(content);
            }

            // Si no tiene encabezados, asumimos que es la llave correcta
            return decoded;

        } catch (IllegalArgumentException e) {
            // Si falló la decodificación inicial, tal vez el input es texto plano PEM sin codificar en Base64
            if (input.contains("-----BEGIN")) {
                return decodePemContent(input);
            }
            throw e;
        }
    }

    private byte[] decodePemContent(String pemContent) {
        String content = pemContent
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----", "")
                .replaceAll("\\s+", ""); // Elimina saltos de línea y espacios

        return Base64.getDecoder().decode(content);
    }

    private String loadFromFile(String path) throws IOException {
        Resource resource = resourceLoader.getResource(path);
        if (!resource.exists()) resource = resourceLoader.getResource("file:%s".formatted(path));
        if (!resource.exists()) throw new IllegalStateException("Key not found: %s".formatted(path));
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }
}
