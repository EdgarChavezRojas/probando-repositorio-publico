package org.example.apprrhh.curriculumEmpleado.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleado.application.dto.CurriculumEmpleadoDTO;
import org.example.apprrhh.curriculumEmpleado.application.mapper.CurriculumEmpleadoMapper;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.example.apprrhh.curriculumEmpleado.infrastructure.CurriculumEmpleadoException;
import org.example.apprrhh.curriculumEmpleadoEmbedding.application.CurriculumEmpleadoEmbeddingService;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.shared.application.BaseFileService;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CurriculumEmpleadoService extends BaseFileService {

    private final CurriculumEmpleadoRepository repository;
    private final EmpleadoRepository empleadoRepository;
    private final CurriculumEmpleadoMapper mapper;
    private final CurriculumEmpleadoEmbeddingService embeddingService;

    private static final Path STORAGE_ROOT = Path.of("data", "curriculums");

    @Override
    protected String generarNombreSeguro(Long entityId, int version) {
        return "cv-emp-" + entityId + "-v" + version + ".pdf";
    }

    @Override
    protected Path getStorageRoot() {
        return STORAGE_ROOT;
    }

    @Transactional
    public CurriculumEmpleadoDTO crearDesdeUpload(Long idEmpleado, MultipartFile file, String modelo) {
        try {
            validarParametrosBasicos(idEmpleado, file);
        } catch (IllegalArgumentException e) {
            throw new CurriculumEmpleadoException(e.getMessage());
        }

        var empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new CurriculumEmpleadoException("Empleado no encontrado"));

        int nuevaVersion = obtenerNuevaVersion(idEmpleado);
        Path destino = null;

        try {
            String safeFileName = generarNombreSeguro(idEmpleado, nuevaVersion);
            destino = crearRutaSegura(getStorageRoot(), safeFileName);

            copiarArchivoSeguro(file, destino);
            String hash = calcularSha256(destino);

            verificarHashUnico(idEmpleado, hash, destino);
            desactivarCvAnterior(idEmpleado);

            CurriculumEmpleado entity = crearEntidadCv(empleado, destino, nuevaVersion, hash, file.getOriginalFilename());
            embeddingService.generarEmbeddingAsync(entity.getIdCvEmp(), ValidationUtils.sanitizeXSS(modelo));

            return mapper.toDTO(entity);
        } catch (CurriculumEmpleadoException e) {
            throw e;
        } catch (Exception e) {
            limpiarArchivo(destino);
            throw new CurriculumEmpleadoException("Error almacenando archivo: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public CurriculumEmpleadoDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
    }

    @Transactional(readOnly = true)
    public CurriculumEmpleadoDTO obtener(Long id, boolean includePdf) {
        var dto = repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
        return includePdf ? enrichWithPdf(dto) : dto;
    }

    @Transactional(readOnly = true)
    public List<CurriculumEmpleadoDTO> listarPorEmpleado(Long idEmpleado) {
        return repository.findByEmpleadoId(idEmpleado).stream().map(mapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CurriculumEmpleadoDTO> listarPorEmpleado(Long idEmpleado, boolean includePdf) {
        var list = repository.findByEmpleadoId(idEmpleado).stream().map(mapper::toDTO).toList();
        return includePdf ? list.stream().map(this::enrichWithPdf).toList() : list;
    }

    @Transactional(readOnly = true)
    public CurriculumEmpleadoDTO obtenerActivoPorEmpleado(Long idEmpleado, boolean includePdf) {
        var dto = repository.findActivoByEmpleadoId(idEmpleado)
                .map(mapper::toDTO)
                .orElseThrow(() -> new CurriculumEmpleadoException("No existe CV activo para el empleado"));
        return includePdf ? enrichWithPdf(dto) : dto;
    }

    @Transactional
    public void eliminar(Long id) {
        var cv = repository.findById(id)
                .orElseThrow(() -> new CurriculumEmpleadoException("El CV no existe"));

        embeddingService.eliminarEmbeddingsPorCv(id);
        limpiarArchivo(Path.of(cv.getRutaArchivo()));
        repository.deleteById(id);
    }

    public void reprocesarEmbeddings(Long idCvEmp, String modelo) {
        repository.findById(idCvEmp)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
        embeddingService.regenerarEmbeddings(idCvEmp, modelo);
    }

    @Transactional(readOnly = true)
    public Path obtenerRutaArchivo(Long idCvEmp) {
        var cv = repository.findById(idCvEmp)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
        return Path.of(cv.getRutaArchivo());
    }


    @Transactional
    public CurriculumEmpleadoDTO actualizarConArchivo(Long idCvEmp, MultipartFile file) {
        var cv = repository.findById(idCvEmp)
                .orElseThrow(() -> new CurriculumEmpleadoException("CV no encontrado"));
        Empleado empleado = cv.getEmpleado();
        int version = cv.getVersion();
        Path destino = Path.of(cv.getRutaArchivo());
        String originalName = file != null && !file.isEmpty() ? file.getOriginalFilename() : destino.getFileName().toString();
        try {
            if (file != null && !file.isEmpty()) {
                limpiarArchivo(destino);
                copiarArchivoSeguro(file, destino);
            }
            String hash = calcularSha256(destino);
            CurriculumEmpleado actualizado = crearEntidadCv(
                empleado,
                destino,
                version,
                hash,
                originalName
            );
            actualizado.setIdCvEmp(cv.getIdCvEmp());
            actualizado.setActivo(true);
            actualizado.setFechaCarga(LocalDate.now());
            repository.save(actualizado);
            return mapper.toDTO(actualizado);
        } catch (Exception e) {
            throw new CurriculumEmpleadoException("Error actualizando el archivo PDF: " + e.getMessage());
        }
    }

    // =============== Métodos privados específicos de CurriculumEmpleado ==================

    private int obtenerNuevaVersion(Long idEmpleado) {
        return repository.findByEmpleadoId(idEmpleado).stream()
                .mapToInt(CurriculumEmpleado::getVersion)
                .max().orElse(0) + 1;
    }

    private void verificarHashUnico(Long idEmpleado, String hash, Path destino) {
        if (repository.existsByEmpleadoIdAndHashSha256(idEmpleado, hash)) {
            limpiarArchivo(destino);
            throw new CurriculumEmpleadoException("El archivo ya fue cargado previamente para este empleado");
        }
    }

    private void desactivarCvAnterior(Long idEmpleado) {
        repository.findActivoByEmpleadoId(idEmpleado).ifPresent(cv -> {
            cv.setActivo(false);
            repository.save(cv);
        });
    }

    private CurriculumEmpleado crearEntidadCv(Empleado empleado, Path destino, int version, String hash, String originalName) throws Exception {
        return repository.save(CurriculumEmpleado.builder()
                .empleado(empleado)
                .rutaArchivo(destino.toString())
                .textoExtraido(ValidationUtils.sanitizeXSS(originalName))
                .fechaCarga(LocalDate.now())
                .version(version)
                .activo(true)
                .fileSizeBytes(Files.size(destino))
                .hashSha256(hash)
                .build());
    }

    private CurriculumEmpleadoDTO enrichWithPdf(CurriculumEmpleadoDTO dto) {
        try {
            Path path = Path.of(dto.rutaArchivo());
            byte[] bytes = Files.readAllBytes(path);
            String b64 = Base64.getEncoder().encodeToString(bytes);
            return new CurriculumEmpleadoDTO(dto.idCvEmp(), dto.idEmpleado(), dto.rutaArchivo(),
                    dto.textoExtraido(), dto.fechaCarga(), dto.version(), dto.activo(),
                    dto.fileSizeBytes(), dto.hashSha256(), b64);
        } catch (Exception e) {
            return new CurriculumEmpleadoDTO(dto.idCvEmp(), dto.idEmpleado(), dto.rutaArchivo(),
                    dto.textoExtraido(), dto.fechaCarga(), dto.version(), dto.activo(),
                    dto.fileSizeBytes(), dto.hashSha256(), null);
        }
    }
}
