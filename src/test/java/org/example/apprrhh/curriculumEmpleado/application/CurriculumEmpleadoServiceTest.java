package org.example.apprrhh.curriculumEmpleado.application;

import org.example.apprrhh.curriculumEmpleado.application.dto.CurriculumEmpleadoDTO;
import org.example.apprrhh.curriculumEmpleado.application.mapper.CurriculumEmpleadoMapper;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleado;
import org.example.apprrhh.curriculumEmpleado.domain.CurriculumEmpleadoRepository;
import org.example.apprrhh.curriculumEmpleado.infrastructure.CurriculumEmpleadoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.curriculumEmpleadoEmbedding.application.CurriculumEmpleadoEmbeddingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CurriculumEmpleadoServiceTest {
    @Mock
    private CurriculumEmpleadoRepository repository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private CurriculumEmpleadoMapper mapper;
    @Mock
    private CurriculumEmpleadoEmbeddingService embeddingService;
    @InjectMocks
    private CurriculumEmpleadoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoDTO dto = mock(CurriculumEmpleadoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(cv));
        when(mapper.toDTO(cv)).thenReturn(dto);
        assertEquals(dto, service.obtener(1L));
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CurriculumEmpleadoException.class, () -> service.obtener(1L));
    }

    @Test
    void listarPorEmpleado_deberiaRetornarLista() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoDTO dto = mock(CurriculumEmpleadoDTO.class);
        when(repository.findByEmpleadoId(2L)).thenReturn(List.of(cv));
        when(mapper.toDTO(cv)).thenReturn(dto);
        List<CurriculumEmpleadoDTO> result = service.listarPorEmpleado(2L);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void eliminar_deberiaEliminarCVyEmbeddings() throws Exception {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getRutaArchivo()).thenReturn(null);
        doNothing().when(embeddingService).eliminarEmbeddingsPorCv(1L);
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(embeddingService).eliminarEmbeddingsPorCv(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CurriculumEmpleadoException.class, () -> service.eliminar(1L));
    }

    @Test
    void crearDesdeUpload_deberiaCrearCVYGenerarEmbedding() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        Empleado empleado = mock(Empleado.class);
        CurriculumEmpleado entity = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoDTO dto = mock(CurriculumEmpleadoDTO.class);
        when(file.getOriginalFilename()).thenReturn("cv.pdf");
        when(file.isEmpty()).thenReturn(false);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(repository.findByEmpleadoId(1L)).thenReturn(List.of());
        when(file.getInputStream()).thenReturn(Files.newInputStream(Files.createTempFile("cvtest", ".pdf")));
        when(repository.existsByEmpleadoIdAndHashSha256(eq(1L), anyString())).thenReturn(false);
        when(repository.save(any())).thenReturn(entity);
        when(entity.getIdCvEmp()).thenReturn(10L);
        when(mapper.toDTO(entity)).thenReturn(dto);
        doNothing().when(embeddingService).generarEmbeddingAsync(10L, "modelo");
        CurriculumEmpleadoDTO result = service.crearDesdeUpload(1L, file, "modelo");
        assertEquals(dto, result);
        verify(embeddingService).generarEmbeddingAsync(10L, "modelo");
    }

    @Test
    void crearDesdeUpload_deberiaLanzarExcepcionSiArchivoNoEsPDF() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("cv.txt");
        when(file.isEmpty()).thenReturn(false);
        Exception ex = assertThrows(CurriculumEmpleadoException.class, () -> service.crearDesdeUpload(1L, file, "modelo"));
        assertTrue(ex.getMessage().contains("debe ser PDF"));
    }

    @Test
    void crearDesdeUpload_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("cv.pdf");
        when(file.isEmpty()).thenReturn(false);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(CurriculumEmpleadoException.class, () -> service.crearDesdeUpload(1L, file, "modelo"));
        assertTrue(ex.getMessage().contains("Empleado no encontrado"));
    }

    @Test
    void crearDesdeUpload_deberiaLanzarExcepcionSiArchivoDuplicado() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        Empleado empleado = mock(Empleado.class);
        when(file.getOriginalFilename()).thenReturn("cv.pdf");
        when(file.isEmpty()).thenReturn(false);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(repository.findByEmpleadoId(1L)).thenReturn(List.of());
        when(file.getInputStream()).thenReturn(Files.newInputStream(Files.createTempFile("cvtest", ".pdf")));
        when(repository.existsByEmpleadoIdAndHashSha256(eq(1L), anyString())).thenReturn(true);
        Exception ex = assertThrows(CurriculumEmpleadoException.class, () -> service.crearDesdeUpload(1L, file, "modelo"));
        assertTrue(ex.getMessage().contains("ya fue cargado previamente"));
    }

    @Test
    void obtenerActivoPorEmpleado_deberiaRetornarDTO() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        CurriculumEmpleadoDTO dto = mock(CurriculumEmpleadoDTO.class);
        when(repository.findActivoByEmpleadoId(1L)).thenReturn(Optional.of(cv));
        when(mapper.toDTO(cv)).thenReturn(dto);
        assertEquals(dto, service.obtenerActivoPorEmpleado(1L, false));
    }

    @Test
    void obtenerActivoPorEmpleado_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findActivoByEmpleadoId(1L)).thenReturn(Optional.empty());
        assertThrows(CurriculumEmpleadoException.class, () -> service.obtenerActivoPorEmpleado(1L, false));
    }

    @Test
    void reprocesarEmbeddings_deberiaLlamarRegenerarEmbeddings() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(cv));
        doNothing().when(embeddingService).regenerarEmbeddings(1L, "modelo");
        service.reprocesarEmbeddings(1L, "modelo");
        verify(embeddingService).regenerarEmbeddings(1L, "modelo");
    }

    @Test
    void reprocesarEmbeddings_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CurriculumEmpleadoException.class, () -> service.reprocesarEmbeddings(1L, "modelo"));
    }

    @Test
    void obtenerRutaArchivo_deberiaRetornarPath() {
        CurriculumEmpleado cv = mock(CurriculumEmpleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(cv));
        when(cv.getRutaArchivo()).thenReturn("/tmp/cv.pdf");
        assertEquals(Path.of("/tmp/cv.pdf"), service.obtenerRutaArchivo(1L));
    }

    @Test
    void obtenerRutaArchivo_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CurriculumEmpleadoException.class, () -> service.obtenerRutaArchivo(1L));
    }


}
