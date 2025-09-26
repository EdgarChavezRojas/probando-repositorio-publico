package org.example.apprrhh.curriculumEmpleado.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleado.application.dto.CurriculumEmpleadoDTO;
import org.example.apprrhh.curriculumEmpleado.application.mapper.CurriculumEmpleadoMapper;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.example.apprrhh.curriculumEmpleado.infrastructure.CurriculumEmpleadoException;
import org.example.apprrhh.curriculumEmpleadoEmbedding.application.CurriculumEmpleadoEmbeddingService;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.security.MessageDigest;
import java.io.InputStream;


@Service
@RequiredArgsConstructor
public class CurriculumEmpleadoService {

    private final CurriculumEmpleadoRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final CurriculumEmpleadoMapper mapper;
    private final CurriculumEmpleadoEmbeddingService embeddingService;
    private static final Path STORAGE_ROOT = Path.of("data", "curriculums");

    @Transactional(readOnly = true)
    public CurriculumEmpleadoDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<CurriculumEmpleadoDTO> listarPorEmpleado(Long idEmpleado) {
        return repository.findByEmpleadoId(idEmpleado).stream().map(mapper::toDTO).toList();
    }


    @Transactional
    public void eliminar(Long id) {
        var cvOpt = repository.findById(id);
        if (cvOpt.isEmpty()) {
            throw new CurriculumEmpleadoException("El CV no existe");
        }
        var cv = cvOpt.get();

        embeddingService.eliminarEmbeddingsPorCv(id);

        try {
            if (cv.getRutaArchivo() != null) {
                Files.deleteIfExists(Path.of(cv.getRutaArchivo()));
            }
        } catch (Exception ignored) { }
        repository.deleteById(id);
    }



    @Transactional(readOnly = true)
    public CurriculumEmpleadoDTO obtenerActivoPorEmpleado(Long idEmpleado, boolean includePdf) {
        var dto = repository.findActivoByEmpleadoId(idEmpleado)
                .map(mapper::toDTO)
                .orElseThrow(() -> new CurriculumEmpleadoException("No existe CV activo para el empleado"));
        if (includePdf) dto = enrichWithPdf(dto);
        return dto;
    }


    @Transactional
    public CurriculumEmpleadoDTO crearDesdeUpload(Long idEmpleado, MultipartFile file, String modelo) {
        if (idEmpleado == null || idEmpleado <= 0) {
            throw new CurriculumEmpleadoException("idEmpleado inválido");
        }
        if (file == null || file.isEmpty()) {
            throw new CurriculumEmpleadoException("El archivo es obligatorio");
        }
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "archivo.pdf";
        if (!original.toLowerCase().endsWith(".pdf")) {
            throw new CurriculumEmpleadoException("El archivo debe ser PDF");
        }
        var empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new CurriculumEmpleadoException("Empleado no encontrado"));

        int nuevaVersion = repository.findByEmpleadoId(idEmpleado).stream()
                .mapToInt(CurriculumEmpleado::getVersion)
                .max().orElse(0) + 1;

        Path destino = null;
        try {
            destino = guardarArchivoSeguro(file);
            long size = Files.size(destino);
            String hash = calcularSha256(destino);

            if (repository.existsByEmpleadoIdAndHashSha256(idEmpleado, hash)) {
                try { Files.deleteIfExists(destino); } catch (Exception ignored) {}
                throw new CurriculumEmpleadoException("El mismo archivo (hash) ya fue cargado previamente para este empleado");
            }
            repository.findActivoByEmpleadoId(idEmpleado).ifPresent(cv -> { cv.setActivo(false); repository.save(cv); });

            String modeloSanitizado = modelo != null ? ValidationUtils.sanitizeXSS(modelo) : null;

            CurriculumEmpleado entity = CurriculumEmpleado.builder()
                .empleado(empleado)
                .rutaArchivo(destino.toString())
                .textoExtraido(null)
                .fechaCarga(LocalDate.now())
                .version(nuevaVersion)
                .activo(true)
                .fileSizeBytes(size)
                .hashSha256(hash)
                .build();
            entity = repository.save(entity);

            embeddingService.generarEmbeddingAsync(entity.getIdCvEmp(), modeloSanitizado);
            return mapper.toDTO(entity);
        } catch (CurriculumEmpleadoException e) {
            throw e;
        } catch (Exception e) {
            if (destino != null) { try { Files.deleteIfExists(destino); } catch (Exception ignored) {} }
            throw new CurriculumEmpleadoException("Error almacenando archivo: " + e.getMessage());
        }
    }



    @Transactional(readOnly = true)
    public CurriculumEmpleadoDTO obtener(Long id, boolean includePdf) {
        var dto = repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
        if (includePdf) {
            dto = enrichWithPdf(dto);
        }
        return dto;
    }
    @Transactional(readOnly = true)
    public List<CurriculumEmpleadoDTO> listarPorEmpleado(Long idEmpleado, boolean includePdf) {
        var list = repository.findByEmpleadoId(idEmpleado).stream().map(mapper::toDTO).toList();
        if (!includePdf) return list;
        return list.stream().map(this::enrichWithPdf).toList();
    }

    private CurriculumEmpleadoDTO enrichWithPdf(CurriculumEmpleadoDTO dto) {
        try {
            var path = Path.of(dto.rutaArchivo());
            byte[] bytes = Files.readAllBytes(path);
            String b64 = Base64.getEncoder().encodeToString(bytes);
            return new CurriculumEmpleadoDTO(
                    dto.idCvEmp(),
                    dto.idEmpleado(),
                    dto.rutaArchivo(),
                    dto.textoExtraido(),
                    dto.fechaCarga(),
                    dto.version(),
                    dto.activo(),
                    dto.fileSizeBytes(),
                    dto.hashSha256(),
                    b64
            );
        } catch (Exception e) {
            return new CurriculumEmpleadoDTO(
                    dto.idCvEmp(),
                    dto.idEmpleado(),
                    dto.rutaArchivo(),
                    dto.textoExtraido(),
                    dto.fechaCarga(),
                    dto.version(),
                    dto.activo(),
                    dto.fileSizeBytes(),
                    dto.hashSha256(),
                    null
            );
        }
    }

    public void reprocesarEmbeddings(Long idCvEmp, String modelo) {
        repository.findById(idCvEmp).orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
        embeddingService.regenerarEmbeddings(idCvEmp, modelo);
    }

    public Path obtenerRutaArchivo(Long idCvEmp) {
        var cv = repository.findById(idCvEmp)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
        return Path.of(cv.getRutaArchivo());
    }
    private String calcularSha256(Path filePath) {
        try (InputStream in = Files.newInputStream(filePath)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
            byte[] hashBytes = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new CurriculumEmpleadoException("No se pudo calcular hash SHA-256: " + e.getMessage());
        }
    }
    /**
     * Guarda el archivo PDF en STORAGE_ROOT usando Files.createTempFile.
     * El path destino nunca depende de input del usuario ni de concatenaciones.
     */
    private Path guardarArchivoSeguro(MultipartFile file) {
        try {
            Files.createDirectories(STORAGE_ROOT.toAbsolutePath());
            Path destino = Files.createTempFile(STORAGE_ROOT.toAbsolutePath(), "cv-", ".pdf");
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return destino;
        } catch (Exception e) {
            throw new CurriculumEmpleadoException("Error guardando archivo: " + e.getMessage());
        }
    }
}
