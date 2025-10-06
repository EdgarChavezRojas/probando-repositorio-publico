package org.example.apprrhh.cv.application;


import lombok.RequiredArgsConstructor;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.example.apprrhh.cv.application.dto.CvDTO;
import org.example.apprrhh.cv.application.dto.CvSearchHit;
import org.example.apprrhh.cv.application.mapper.CvMapper;
import org.example.apprrhh.cv.domain.Cv;
import org.example.apprrhh.cv.domain.CvRepository;
import org.example.apprrhh.cvEmbedding.application.CvEmbeddingService;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CvService {

    private final CvRepository cvRepository;
    private final CandidatoRepository candidatoRepository;
    private final CvMapper mapper;
    private final CvEmbeddingService embeddingService;
    private final CvEmbeddingRepository embeddingRepository;

    private static final Path STORAGE_ROOT = Path.of("data", "cvs");

    @Transactional
    public CvDTO crearDesdeUpload(Long idCandidato, MultipartFile file, String modelo) {
        if (idCandidato == null || idCandidato <= 0) throw new IllegalArgumentException("idCandidato inválido");
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Archivo requerido");
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "archivo.pdf";
        original = ValidationUtils.sanitizeXSS(original);
        if (original.contains("..") || original.contains("/") || original.contains("\\")) {
            throw new IllegalArgumentException("Nombre de archivo no permitido");
        }
        if (!original.toLowerCase().endsWith(".pdf")) throw new IllegalArgumentException("El archivo debe ser PDF");

        var candidato = candidatoRepository.findById(idCandidato)
                .orElseThrow(() -> new IllegalArgumentException("Candidato no encontrado"));

        int nuevaVersion = cvRepository.findByCandidatoId(idCandidato).stream()
                .mapToInt(Cv::getVersion)
                .max().orElse(0) + 1;

        Path destino = null;
        try {
            Files.createDirectories(STORAGE_ROOT);
            String storedName = "cv-cand-" + idCandidato + "-v" + nuevaVersion + ".pdf";
            destino = STORAGE_ROOT.resolve(storedName).normalize().toAbsolutePath();
            Path rootAbs = STORAGE_ROOT.toAbsolutePath().normalize();
            if (!destino.startsWith(rootAbs)) {
                throw new IllegalArgumentException("Ruta de destino no permitida");
            }
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            long size = Files.size(destino);
            String hash = calcularSha256(destino);

            if (cvRepository.existsByCandidatoIdAndHashSha256(idCandidato, hash)) {
                try { Files.deleteIfExists(destino); } catch (Exception ignored) {}
                throw new IllegalArgumentException("El mismo archivo (hash) ya existe para este candidato");
            }


            cvRepository.findActivoByCandidatoId(idCandidato).ifPresent(prev -> {
                prev.setActivo(false);
                cvRepository.save(prev);
            });

            Cv entity = Cv.builder()
                    .candidato(candidato)
                    .rutaArchivo(destino.toString())
                    .textoExtraido(null) // extracción diferida si se implementa
                    .fechaCarga(LocalDate.now())
                    .version(nuevaVersion)
                    .activo(true)
                    .fileSizeBytes(size)
                    .hashSha256(hash)
                    .build();
            entity = cvRepository.save(entity);

            embeddingService.generarEmbeddingAsync(entity.getIdCv(), modelo);
            return mapper.toDTO(entity);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            if (destino != null) try { Files.deleteIfExists(destino); } catch (Exception ignored) {}
            throw new IllegalArgumentException("Error almacenando archivo: " + e.getMessage());
        }
    }


    @Transactional(readOnly = true)
    public CvDTO obtener(Long id, boolean includePdf) {
        var dto = cvRepository.findById(id).map(mapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("CV no encontrado"));
        if (includePdf) dto = enrichWithPdf(dto);
        return dto;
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
                .orElseThrow(() -> new IllegalArgumentException("No existe CV activo para el candidato"));
        if (includePdf) dto = enrichWithPdf(dto);
        return dto;
    }




    @Transactional(readOnly = true)
    public List<CvSearchHit> buscarSemantico(String query, String modelo, int k) {
        float[] queryVector = generarVectorDesdeTexto(query);
        return embeddingRepository.searchByModelo(modelo, queryVector, k).stream().map(row -> {
            Long idEmbedding = ((Number) row[0]).longValue();
            Long idCv = ((Number) row[1]).longValue();
            String modeloDb = (String) row[2];
            Integer dim = (Integer) row[3];
            double distance = ((Number) row[4]).doubleValue();
            return new CvSearchHit(
                    idCv,
                    idEmbedding,
                    distance,
                    modeloDb,
                    dim,
                    cvRepository.findById(idCv).map(mapper::toDTO).orElse(null)
            );
        }).toList();
    }
    @Transactional(readOnly = true)
    public Path obtenerRutaArchivo(Long idCv) {
        var cv = cvRepository.findById(idCv).orElseThrow(() -> new IllegalArgumentException("CV no encontrado"));
        return Path.of(cv.getRutaArchivo());
    }
    // =============== Eliminar ==================
    public void eliminar(Long id) {
        var cvOpt = cvRepository.findById(id);
        if (cvOpt.isEmpty()) throw new IllegalArgumentException("CV no encontrado");
        var cv = cvOpt.get();
        // eliminar embeddings y archivo
        embeddingService.eliminarEmbeddingsPorCv(id);
        try { if (cv.getRutaArchivo() != null) Files.deleteIfExists(Path.of(cv.getRutaArchivo())); } catch (Exception ignored) {}
        cvRepository.deleteById(id);
    }

    // =============== Utilidades internas ==================
    private String calcularSha256(Path filePath) {
        try (InputStream in = Files.newInputStream(filePath);
             DigestInputStream dis = new DigestInputStream(in, MessageDigest.getInstance("SHA-256"))) {
            byte[] buffer = new byte[8192];
//            while (dis.read(buffer) != -1) { }
            byte[] digest = dis.getMessageDigest().digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("No se pudo calcular hash: " + e.getMessage());
        }
    }

    private CvDTO enrichWithPdf(CvDTO dto) {
        try {
            var path = Path.of(dto.rutaArchivo());
            byte[] bytes = Files.readAllBytes(path);
            String b64 = Base64.getEncoder().encodeToString(bytes);
            return new CvDTO(
                    dto.idCv(), dto.idCandidato(), dto.rutaArchivo(), dto.textoExtraido(), dto.fechaCarga(),
                    dto.version(), dto.activo(), dto.fileSizeBytes(), dto.hashSha256(), path.getFileName().toString(), b64
            );
        } catch (Exception e) { return dto; }
    }

    private float[] generarVectorDesdeTexto(String texto) {
        float[] vector = new float[768];
        int hash = texto.hashCode();
        for (int i = 0; i < vector.length; i++) vector[i] = (float) ((hash * (i + 1)) % 1000) / 1000f;
        return vector;
    }

    public void reprocesarEmbeddings(Long idCv, String modelo) {
        cvRepository.findById(idCv).orElseThrow(() -> new IllegalArgumentException("CV no encontrado"));
        embeddingService.regenerarEmbeddings(idCv, modelo);
    }

}