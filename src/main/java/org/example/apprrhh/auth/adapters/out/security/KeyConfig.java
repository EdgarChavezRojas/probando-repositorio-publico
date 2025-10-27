package org.example.apprrhh.auth.adapters.out.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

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


    @Value("${jwt.certs.public-path:classpath:Certs/public.pem}")
    private String publicKeyPath;

    @Value("${jwt.certs.private-path:classpath:Certs/private.pem}")
    private String privateKeyPath;

    @Bean
    public RSAPublicKey jwtPublicKey() throws Exception {
        Resource resource = resourceLoader.getResource(publicKeyPath);
        boolean triedFile = false;
        if (!resource.exists()) {
            // Intentar con prefijo file: para rutas absolutas en Windows u otras rutas de FS
            String fileResourcePath = String.format("file:%s", publicKeyPath);
            resource = resourceLoader.getResource(fileResourcePath);
            triedFile = true;
        }
        if (!resource.exists()) {
            String msg = """
                No se pudo encontrar el recurso de clave pública en: %s
                Intenta usar 'classpath:Certs/public.pem' o 'file:C:/ruta/a/public.pem'
                """.formatted(publicKeyPath);
            log.error(msg);
            throw new IllegalStateException(msg);
        }

        String key = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();

        // Formatos esperados: -----BEGIN PUBLIC KEY----- (SubjectPublicKeyInfo)
        if (!key.contains("-----BEGIN PUBLIC KEY-----")) {
            String hint = """
                La clave pública no contiene el encabezado '-----BEGIN PUBLIC KEY-----'.
                Si tienes una clave en formato RSA PKCS#1 (-----BEGIN RSA PUBLIC KEY-----), conviértela a SubjectPublicKeyInfo con OpenSSL:
                  openssl rsa -in private.pem -pubout -out public.pem
                O genera la pública desde la privada PKCS#8 así:
                  openssl pkey -in private_pkcs8.pem -pubout -out public.pem
                Luego coloca el archivo en classpath o usa 'file:' en la propiedad jwt.certs.public-path
                """;
            log.error(hint);
            throw new IllegalStateException(hint);
        }

        String publicKeyPEM = key
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
        byte[] decoded = Base64.getDecoder().decode(publicKeyPEM);
        RSAPublicKey pub = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decoded));

        try {
            String usedPath = resource.getURI().toString();
            log.info("Loaded public key from {} (tried file fallback={})", usedPath, triedFile);
        } catch (Exception e) {
            log.info("Loaded public key (resource exists) - tried file fallback={}", triedFile);
        }
        log.info("Public key modulus bit-length: {}", pub.getModulus().bitLength());

        return pub;
    }

    @Bean
    public RSAPrivateKey jwtPrivateKey() throws Exception {
        Resource resource = resourceLoader.getResource(privateKeyPath);
        boolean triedFile = false;
        if (!resource.exists()) {
            // Usar String.format para mayor claridad y evitar concatenación directa
            String fileResourcePath = String.format("file:%s", privateKeyPath);
            resource = resourceLoader.getResource(fileResourcePath);
            triedFile = true;
        }
        if (!resource.exists()) {
            String msg = """
                No se pudo encontrar el recurso de clave privada en: %s
                Intenta usar 'classpath:Certs/private.pem' o 'file:C:/ruta/a/private.pem'
                """.formatted(privateKeyPath);
            log.error(msg);
            throw new IllegalStateException(msg);
        }

        String key = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();

        // Esperamos PKCS#8: -----BEGIN PRIVATE KEY-----
        if (key.contains("-----BEGIN PRIVATE KEY-----")) {
            String privateKeyPEM = key
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] decoded = Base64.getDecoder().decode(privateKeyPEM);
            RSAPrivateKey priv = (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decoded));

            try {
                String usedPath = resource.getURI().toString();
                log.info("Loaded private key from {} (tried file fallback={})", usedPath, triedFile);
            } catch (Exception e) {
                log.info("Loaded private key (resource exists) - tried file fallback={}", triedFile);
            }
            log.info("Private key modulus bit-length: {}", priv.getModulus().bitLength());
            return priv;
        }

        // Si el archivo es PKCS#1 (-----BEGIN RSA PRIVATE KEY-----) damos una guía de conversión
        if (key.contains("-----BEGIN RSA PRIVATE KEY-----")) {
            String hint = """
                La clave privada está en formato PKCS#1 (-----BEGIN RSA PRIVATE KEY-----).
                JJWT / KeyFactory espera PKCS#8 (-----BEGIN PRIVATE KEY-----). Conviértela con OpenSSL:
                  openssl pkcs8 -topk8 -inform PEM -in private_pkcs1.pem -outform PEM -nocrypt -out private_pkcs8.pem
                Luego usa private_pkcs8.pem como jwt.certs.private-path
                """;
            log.error(hint);
            throw new IllegalStateException(hint);
        }

        String hint = "Formato de clave privada no reconocido. Asegúrate de que el fichero contenga '-----BEGIN PRIVATE KEY-----' (PKCS#8) o conviértelo con OpenSSL.";
        log.error(hint);
        throw new IllegalStateException(hint);
    }
}
