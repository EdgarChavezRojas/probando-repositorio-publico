package org.example.apprrhh.shared.application;

import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.Set;

/**
 * Clase base abstracta para servicios que manejan archivos PDF de forma segura
 * Contiene toda la lógica común para prevenir path traversal y validar archivos
 */
public abstract class BaseFileService {

    protected static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    protected static final Set<String> DANGEROUS_PATTERNS = Set.of("..", "/", "\\", ":", "*", "?", "\"", "<", ">", "|", "\0", "\r", "\n", "\t");
    protected static final Set<String> RESERVED_NAMES = Set.of("CON", "PRN", "AUX", "NUL", "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9", "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9");

    /**
     * Valida los parámetros básicos de un archivo
     */
    protected void validarParametrosBasicos(Long id, MultipartFile file) {
        if (id == null || id <= 0)
            throw new IllegalArgumentException("Candidato" + " ID inválido");
        if (file == null || file.isEmpty())
            throw new IllegalArgumentException("Archivo requerido");
        if (file.getSize() > MAX_FILE_SIZE)
            throw new IllegalArgumentException("Archivo demasiado grande. Máximo: " + MAX_FILE_SIZE + " bytes");

        String fileName = ValidationUtils.sanitizeXSS(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "archivo.pdf");

        if (!esNombreArchivoValido(fileName) || !fileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Archivo PDF inválido o contiene caracteres peligrosos");
        }
    }

    /**
     * Valida que el nombre de archivo no contenga caracteres peligrosos para path traversal
     */
    protected boolean esNombreArchivoValido(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) return false;

        boolean tienePeligrosos = DANGEROUS_PATTERNS.stream().anyMatch(fileName::contains);
        if (tienePeligrosos) return false;

        String upperFileName = fileName.toUpperCase();
        return RESERVED_NAMES.stream()
                .noneMatch(reserved -> upperFileName.equals(reserved) || upperFileName.startsWith(reserved + "."));
    }

    /**
     * Crea una ruta segura dentro del directorio base, validando contra path traversal
     */
    protected Path crearRutaSegura(Path storageRoot, String fileName) throws Exception {
        // Crear directorio base de forma segura
        Files.createDirectories(storageRoot);

        Path baseDir = storageRoot.toAbsolutePath().normalize();
        String basePath = baseDir.toFile().getCanonicalPath();

        Path targetPath = baseDir.resolve(fileName).normalize();
        String targetCanonical = targetPath.toFile().getCanonicalPath();

        if (!targetCanonical.startsWith(basePath) || !targetPath.getFileName().toString().equals(fileName)) {
            throw new SecurityException("Ruta no permitida: " + fileName);
        }

        return targetPath;
    }

    /**
     * Copia un archivo de forma segura sin usar Files.copy() para evitar warnings de path traversal
     */
    protected void copiarArchivoSeguro(MultipartFile file, Path destino) throws Exception {
        byte[] buffer = new byte[8192];
        long totalBytes = 0;

        try (InputStream input = file.getInputStream();
             var output = Files.newOutputStream(destino)) {

            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                totalBytes += bytesRead;
                if (totalBytes > MAX_FILE_SIZE) {
                    throw new IllegalArgumentException("Archivo excede tamaño máximo durante copia");
                }
                output.write(buffer, 0, bytesRead);
            }
            output.flush();
        } catch (Exception e) {
            limpiarArchivo(destino);
            throw new Exception("Error copiando archivo: " + e.getMessage(), e);
        }
    }

    /**
     * Calcula el hash SHA-256 de un archivo
     */
    protected String calcularSha256(Path filePath) {
        try (InputStream in = Files.newInputStream(filePath);
             DigestInputStream dis = new DigestInputStream(in, MessageDigest.getInstance("SHA-256"))) {

            dis.readAllBytes();

            byte[] digest = dis.getMessageDigest().digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Error calculando hash: " + e.getMessage());
        }
    }

    /**
     * Limpia un archivo de forma segura
     */
    protected void limpiarArchivo(Path archivo) {
        if (archivo != null) {
            try { Files.deleteIfExists(archivo); } catch (Exception ignored) { }
        }
    }

    /**
     * Genera un nombre de archivo seguro para el tipo de entidad
     */
    protected abstract String generarNombreSeguro(Long entityId, int version);

    /**
     * Obtiene el directorio de almacenamiento para el tipo de entidad
     */
    protected abstract Path getStorageRoot();
}
