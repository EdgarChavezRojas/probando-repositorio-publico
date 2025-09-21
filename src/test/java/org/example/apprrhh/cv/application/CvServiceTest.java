package org.example.apprrhh.cv.application;

import org.example.apprrhh.candidato.domain.Candidato;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.example.apprrhh.cv.application.dto.CvDTO;
import org.example.apprrhh.cv.application.dto.CvSearchHit;
import org.example.apprrhh.cv.application.mapper.CvMapper;
import org.example.apprrhh.cv.domain.Cv;
import org.example.apprrhh.cv.domain.CvRepository;
import org.example.apprrhh.cvEmbedding.application.CvEmbeddingService;
import org.example.apprrhh.cvEmbedding.domain.CvEmbedding;
import org.example.apprrhh.cvEmbedding.domain.CvEmbeddingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CvServiceTest {
    @Mock
    private CvRepository cvRepository;
    @Mock
    private CandidatoRepository candidatoRepository;
    @Mock
    private CvMapper mapper;
    @Mock
    private CvEmbeddingService embeddingService;
    @Mock
    private CvEmbeddingRepository embeddingRepository;
    @InjectMocks
    private CvService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crearDesdeUpload_deberiaCrearCVYGenerarEmbedding() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        Candidato candidato = mock(Candidato.class);
        Cv entity = mock(Cv.class);
        CvDTO dto = mock(CvDTO.class);
        when(file.getOriginalFilename()).thenReturn("cv.pdf");
        when(file.isEmpty()).thenReturn(false);
        when(candidatoRepository.findById(1L)).thenReturn(Optional.of(candidato));
        when(cvRepository.findByCandidatoId(1L)).thenReturn(List.of());
        when(file.getInputStream()).thenReturn(Files.newInputStream(Files.createTempFile("cvtest", ".pdf")));
        when(cvRepository.existsByCandidatoIdAndHashSha256(eq(1L), anyString())).thenReturn(false);
        when(cvRepository.save(any())).thenReturn(entity);
        when(entity.getIdCv()).thenReturn(10L);
        when(mapper.toDTO(entity)).thenReturn(dto);
        doNothing().when(embeddingService).generarEmbeddingAsync(10L, "modelo");
        CvDTO result = service.crearDesdeUpload(1L, file, "modelo");
        assertEquals(dto, result);
        verify(embeddingService).generarEmbeddingAsync(10L, "modelo");
    }

    @Test
    void crearDesdeUpload_deberiaLanzarExcepcionSiArchivoNoEsPDF() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("cv.txt");
        when(file.isEmpty()).thenReturn(false);
        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.crearDesdeUpload(1L, file, "modelo"));
        assertTrue(ex.getMessage().contains("debe ser PDF"));
    }

    @Test
    void crearDesdeUpload_deberiaLanzarExcepcionSiCandidatoNoExiste() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("cv.pdf");
        when(file.isEmpty()).thenReturn(false);
        when(candidatoRepository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.crearDesdeUpload(1L, file, "modelo"));
        assertTrue(ex.getMessage().contains("Candidato no encontrado"));
    }

    @Test
    void crearDesdeUpload_deberiaLanzarExcepcionSiArchivoDuplicado() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        Candidato candidato = mock(Candidato.class);
        when(file.getOriginalFilename()).thenReturn("cv.pdf");
        when(file.isEmpty()).thenReturn(false);
        when(candidatoRepository.findById(1L)).thenReturn(Optional.of(candidato));
        when(cvRepository.findByCandidatoId(1L)).thenReturn(List.of());
        when(file.getInputStream()).thenReturn(Files.newInputStream(Files.createTempFile("cvtest", ".pdf")));
        when(cvRepository.existsByCandidatoIdAndHashSha256(eq(1L), anyString())).thenReturn(true);
        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.crearDesdeUpload(1L, file, "modelo"));
        assertTrue(ex.getMessage().contains("ya existe para este candidato"));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        Cv cv = mock(Cv.class);
        CvDTO dto = mock(CvDTO.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(mapper.toDTO(cv)).thenReturn(dto);
        CvDTO result = service.obtener(1L, false);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(cvRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.obtener(1L, false));
    }

    @Test
    void listarPorCandidato_deberiaRetornarLista() {
        Cv cv = mock(Cv.class);
        CvDTO dto = mock(CvDTO.class);
        when(cvRepository.findByCandidatoId(2L)).thenReturn(List.of(cv));
        when(mapper.toDTO(cv)).thenReturn(dto);
        List<CvDTO> result = service.listarPorCandidato(2L, false);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void obtenerActivoPorCandidato_deberiaRetornarDTO() {
        Cv cv = mock(Cv.class);
        CvDTO dto = mock(CvDTO.class);
        when(cvRepository.findActivoByCandidatoId(1L)).thenReturn(Optional.of(cv));
        when(mapper.toDTO(cv)).thenReturn(dto);
        CvDTO result = service.obtenerActivoPorCandidato(1L, false);
        assertEquals(dto, result);
    }

    @Test
    void obtenerActivoPorCandidato_deberiaLanzarExcepcionSiNoExiste() {
        when(cvRepository.findActivoByCandidatoId(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.obtenerActivoPorCandidato(1L, false));
    }

    @Test
    void reprocesarEmbeddings_deberiaLlamarRegenerarEmbeddings() {
        Cv cv = mock(Cv.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        doNothing().when(embeddingService).regenerarEmbeddings(1L, "modelo");
        service.reprocesarEmbeddings(1L, "modelo");
        verify(embeddingService).regenerarEmbeddings(1L, "modelo");
    }

    @Test
    void reprocesarEmbeddings_deberiaLanzarExcepcionSiNoExiste() {
        when(cvRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.reprocesarEmbeddings(1L, "modelo"));
    }

    @Test
    void eliminar_deberiaEliminarCVyEmbeddings() throws Exception {
        Cv cv = mock(Cv.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getRutaArchivo()).thenReturn(null);
        doNothing().when(embeddingService).eliminarEmbeddingsPorCv(1L);
        doNothing().when(cvRepository).deleteById(1L);
        service.eliminar(1L);
        verify(embeddingService).eliminarEmbeddingsPorCv(1L);
        verify(cvRepository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(cvRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.eliminar(1L));
    }

    @Test
    void buscarSemantico_deberiaRetornarHits() {
        float[] queryVector = new float[768];
        Object[] row = new Object[]{1L, 2L, "modelo", 768, 0.123};
        List<Object[]> rows = new java.util.ArrayList<>();
        rows.add(row);
        when(embeddingRepository.searchByModelo(eq("modelo"), any(float[].class), eq(5))).thenReturn(rows);
        Cv cv = mock(Cv.class);
        CvDTO dto = mock(CvDTO.class);
        when(cvRepository.findById(2L)).thenReturn(Optional.of(cv));
        when(mapper.toDTO(cv)).thenReturn(dto);
        List<CvSearchHit> result = service.buscarSemantico("query", "modelo", 5);
        assertEquals(1, result.size());
        assertEquals(2L, result.getFirst().idCv());
        assertEquals(dto, result.getFirst().cv());
    }

    @Test
    void obtenerRutaArchivo_deberiaRetornarPath() {
        Cv cv = mock(Cv.class);
        when(cvRepository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getRutaArchivo()).thenReturn("/tmp/cv.pdf");
        assertEquals(Path.of("/tmp/cv.pdf"), service.obtenerRutaArchivo(1L));
    }

    @Test
    void obtenerRutaArchivo_deberiaLanzarExcepcionSiNoExiste() {
        when(cvRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.obtenerRutaArchivo(1L));
    }
}
