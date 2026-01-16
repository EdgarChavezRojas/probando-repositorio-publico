package org.example.apprrhh.cv.application;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.candidato.domain.Candidato;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.example.apprrhh.cv.application.dto.CvDTO;
import org.example.apprrhh.cv.application.dto.CvSearchHit;
import org.example.apprrhh.cv.application.event.CvCreadoEvent;
import org.example.apprrhh.cv.application.mapper.CvMapper;
import org.example.apprrhh.cv.domain.Cv;
import org.example.apprrhh.cv.domain.CvRepository;
import org.example.apprrhh.cvEmbedding.application.CvEmbeddingService;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
import org.example.apprrhh.shared.application.BaseFileService;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CvService extends BaseFileService {

    private final CvRepository cvRepository;
    private final CandidatoRepository candidatoRepository;
    private final CvMapper mapper;
    private final CvEmbeddingService embeddingService;
    private final CvEmbeddingRepository embeddingRepository;
    private final ApplicationEventPublisher eventPublisher;

    private static final Path STORAGE_ROOT = Path.of("data", "cvs");

    private static final String ERR_CANDIDATO_NO_ENCONTRADO = "Candidato no encontrado";
    private static final String ERR_CV_NO_ENCONTRADO = "CV no encontrado";
    private static final String ERR_CV_ACTIVO_NO_ENCONTRADO = "No existe CV activo para el candidato";
    private static final String ERR_ARCHIVO_YA_EXISTE = "El archivo ya existe para este candidato";
    private static final String ERR_ALMACENANDO_ARCHIVO = "Error almacenando archivo: ";
    private static final String ERR_ACTUALIZANDO_PDF = "Error actualizando el archivo PDF: ";

    @Override
    protected String generarNombreSeguro(Long entityId, int version) {
        return "cv-cand-%d-v%d.pdf".formatted(entityId, version);
    }

    @Override
    protected Path getStorageRoot() {
        return STORAGE_ROOT;
    }

    @Transactional
    public CvDTO crearDesdeUpload(Long idCandidato, MultipartFile file, String modelo) {
        validarParametrosBasicos(idCandidato, file);

        var candidato = candidatoRepository.findById(idCandidato)
                .orElseThrow(() -> new IllegalArgumentException(ERR_CANDIDATO_NO_ENCONTRADO));

        int nuevaVersion = obtenerNuevaVersion(idCandidato);
        Path destino = null;

        try {
            String safeFileName = generarNombreSeguro(idCandidato, nuevaVersion);
            destino = crearRutaSegura(getStorageRoot(), safeFileName);

            copiarArchivoSeguro(file, destino);
            String hash = calcularSha256(destino);

            verificarHashUnico(idCandidato, hash, destino);
            desactivarCvAnterior(idCandidato);

            Cv entity = crearEntidadCv(candidato, destino, nuevaVersion, hash, file.getOriginalFilename());
            CvDTO dto = mapper.toDTO(entity);
            // Publicar evento para generar embedding después del commit
            eventPublisher.publishEvent(new CvCreadoEvent(this, dto.idCv(), modelo));
            return dto;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            limpiarArchivo(destino);
            throw new IllegalArgumentException(ERR_ALMACENANDO_ARCHIVO + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public CvDTO obtener(Long id, boolean includePdf) {
        var dto = cvRepository.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException(ERR_CV_NO_ENCONTRADO));
        return includePdf ? enrichWithPdf(dto) : dto;
    }

    @Transactional(readOnly = true)
    public List<CvDTO> listarPorCandidato(Long idCandidato, boolean includePdf) {
        var list = cvRepository.findByCandidatoId(idCandidato).stream().map(mapper::toDTO).toList();
        return includePdf ? list.stream().map(this::enrichWithPdf).toList() : list;
    }

    @Transactional(readOnly = true)
    public CvDTO obtenerActivoPorCandidato(Long idCandidato, boolean includePdf) {
        var dto = cvRepository.findActivoByCandidatoId(idCandidato)
                .map(mapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException(ERR_CV_ACTIVO_NO_ENCONTRADO));
        return includePdf ? enrichWithPdf(dto) : dto;
    }

    @Transactional(readOnly = true)
    public List<CvSearchHit> buscarSemantico(String query, String modelo, int k) {
        // Si modelo es null, usar un valor por defecto
        String modeloFinal = (modelo != null && !modelo.isBlank()) ? modelo : "default";
        float[] queryVector = generarVectorDesdeTexto(query);
        return embeddingRepository.searchByModelo(modeloFinal, queryVector, k).stream()
                .map(this::mapearSearchHit)
                .toList();
    }

    @Transactional(readOnly = true)
    public Path obtenerRutaArchivo(Long idCv) {
        var cv = cvRepository.findById(idCv)
                .orElseThrow(() -> new IllegalArgumentException(ERR_CV_NO_ENCONTRADO));
        return Path.of(cv.getRutaArchivo());
    }

    @Transactional
    public void eliminar(Long id) {
        var cv = cvRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(ERR_CV_NO_ENCONTRADO));

        embeddingService.eliminarEmbeddingsPorCv(id);
        limpiarArchivo(Path.of(cv.getRutaArchivo()));
        cvRepository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public void reprocesarEmbeddings(Long idCv, String modelo) {
        cvRepository.findById(idCv)
                .orElseThrow(() -> new IllegalArgumentException(ERR_CV_NO_ENCONTRADO));
        embeddingService.regenerarEmbeddings(idCv, modelo);
    }

    @Transactional
    public CvDTO actualizarConArchivo(Long idCv, MultipartFile file) {
        var cv = cvRepository.findById(idCv)
                .orElseThrow(() -> new IllegalArgumentException(ERR_CV_NO_ENCONTRADO));
        Candidato candidato = cv.getCandidato();
        int version = cv.getVersion();
        Path destino = Path.of(cv.getRutaArchivo());
        String originalName = file != null && !file.isEmpty() ? file.getOriginalFilename() : destino.getFileName().toString();
        try {
            if (file != null && !file.isEmpty()) {
                limpiarArchivo(destino);
                copiarArchivoSeguro(file, destino);
            }
            String hash = calcularSha256(destino);
            Cv actualizado = crearEntidadCv(
                candidato,
                destino,
                version,
                hash,
                originalName
            );
            actualizado.setIdCv(cv.getIdCv());
            actualizado.setActivo(true);
            actualizado.setFechaCarga(LocalDate.now());
            cvRepository.save(actualizado);
            return mapper.toDTO(actualizado);
        } catch (Exception e) {
            throw new IllegalArgumentException(ERR_ACTUALIZANDO_PDF + e.getMessage());
        }
    }

    // =============== Métodos privados específicos de CV ==================

    private int obtenerNuevaVersion(Long idCandidato) {
        return cvRepository.findByCandidatoId(idCandidato).stream()
                .mapToInt(Cv::getVersion)
                .max().orElse(0) + 1;
    }

    private void verificarHashUnico(Long idCandidato, String hash, Path destino) {
        if (cvRepository.existsByCandidatoIdAndHashSha256(idCandidato, hash)) {
            limpiarArchivo(destino);
            throw new IllegalArgumentException(ERR_ARCHIVO_YA_EXISTE);
        }
    }

    private void desactivarCvAnterior(Long idCandidato) {
        cvRepository.findActivoByCandidatoId(idCandidato).ifPresent(cv -> {
            cv.setActivo(false);
            cvRepository.save(cv);
        });
    }

    private Cv crearEntidadCv(Candidato candidato, Path destino, int version, String hash, String originalName) throws IOException {
        return cvRepository.save(Cv.builder()
                .candidato(candidato)
                .rutaArchivo(destino.toString())
                .textoExtraido(ValidationUtils.sanitizeXSS(originalName))
                .fechaCarga(LocalDate.now())
                .version(version)
                .activo(true)
                .fileSizeBytes(Files.size(destino))
                .hashSha256(hash)
                .build());
    }

    private CvSearchHit mapearSearchHit(Object[] row) {
        return new CvSearchHit(
                ((Number) row[1]).longValue(),    // idCv
                ((Number) row[0]).longValue(),    // idEmbedding
                ((Number) row[4]).doubleValue(),  // distance
                (String) row[2],                  // modelo
                (Integer) row[3],                 // dimension
                cvRepository.findById(((Number) row[1]).longValue()).map(mapper::toDTO).orElse(null)
        );
    }

    private CvDTO enrichWithPdf(CvDTO dto) {
        try {
            Path path = Path.of(dto.rutaArchivo());
            byte[] bytes = Files.readAllBytes(path);
            String b64 = Base64.getEncoder().encodeToString(bytes);
            return new CvDTO(dto.idCv(), dto.idCandidato(), dto.rutaArchivo(), dto.textoExtraido(),
                    dto.fechaCarga(), dto.version(), dto.activo(), dto.fileSizeBytes(), dto.hashSha256(),
                    path.getFileName().toString(), b64);
        } catch (Exception e) {
            return dto;
        }
    }

    private float[] generarVectorDesdeTexto(String texto) {
        float[] vector = new float[768];
        int hash = texto.hashCode();
        for (int i = 0; i < vector.length; i++) {
            vector[i] = ((hash * (i + 1)) % 1000) / 1000f;
        }
        return vector;
    }
}
