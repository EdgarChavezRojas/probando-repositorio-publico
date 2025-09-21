package org.example.apprrhh.empleadoFeature.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureDTO;
import org.example.apprrhh.empleadoFeature.application.dto.EmpleadoFeatureRequest;
import org.example.apprrhh.empleadoFeature.application.mapper.EmpleadoFeatureMapper;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeature;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeatureId;
import org.example.apprrhh.empleadoFeature.domain.EmpleadoFeatureRepository;
import org.example.apprrhh.empleadoFeature.infrastructure.EmpleadoFeatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmpleadoFeatureServiceTest {
    @Mock
    private EmpleadoFeatureRepository repository;
    @Mock
    private EmpleadoFeatureMapper mapper;
    @Mock
    private ObjectMapper objectMapper;
    @InjectMocks
    private EmpleadoFeatureService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearCorrectamente() throws Exception {
        EmpleadoFeatureRequest req = mock(EmpleadoFeatureRequest.class);
        EmpleadoFeature entity = mock(EmpleadoFeature.class);
        EmpleadoFeature saved = mock(EmpleadoFeature.class);
        EmpleadoFeatureDTO dto = mock(EmpleadoFeatureDTO.class);
        when(req.ts()).thenReturn(LocalDateTime.now().minusDays(1));
        when(req.valorJson()).thenReturn("{\"key\":\"value\"}");
        when(mapper.toEntity(req)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(objectMapper.readTree(anyString())).thenReturn(null);
        EmpleadoFeatureDTO result = service.crear(req);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiTimestampFuturo() {
        EmpleadoFeatureRequest req = mock(EmpleadoFeatureRequest.class);
        when(req.ts()).thenReturn(LocalDateTime.now().plusDays(1));
        when(req.valorJson()).thenReturn("{\"key\":\"value\"}");
        EmpleadoFeatureException ex = assertThrows(EmpleadoFeatureException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("futuro"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiJsonInvalido() throws Exception {
        EmpleadoFeatureRequest req = mock(EmpleadoFeatureRequest.class);
        when(req.ts()).thenReturn(LocalDateTime.now().minusDays(1));
        when(req.valorJson()).thenReturn("{invalid json}");
        doThrow(new RuntimeException("json error")).when(objectMapper).readTree(anyString());
        EmpleadoFeatureException ex = assertThrows(EmpleadoFeatureException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("JSON no es válido"));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        EmpleadoFeature entity = mock(EmpleadoFeature.class);
        EmpleadoFeatureDTO dto = mock(EmpleadoFeatureDTO.class);
        when(repository.findById(new EmpleadoFeatureId(1L, 2L))).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        EmpleadoFeatureDTO result = service.obtener(1L, 2L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(new EmpleadoFeatureId(1L, 2L))).thenReturn(Optional.empty());
        EmpleadoFeatureException ex = assertThrows(EmpleadoFeatureException.class, () -> service.obtener(1L, 2L));
        assertTrue(ex.getMessage().contains("Feature no encontrada"));
    }

    @Test
    void listar_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoFeature entity = mock(EmpleadoFeature.class);
        EmpleadoFeatureDTO dto = mock(EmpleadoFeatureDTO.class);
        Page<EmpleadoFeature> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoFeatureDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void eliminar_deberiaEliminarCorrectamente() {
        doNothing().when(repository).deleteById(new EmpleadoFeatureId(1L, 2L));
        service.eliminar(1L, 2L);
        verify(repository).deleteById(new EmpleadoFeatureId(1L, 2L));
    }

    @Test
    void obtenerUltimoValor_deberiaRetornarDTO() {
        EmpleadoFeature entity = mock(EmpleadoFeature.class);
        EmpleadoFeatureDTO dto = mock(EmpleadoFeatureDTO.class);
        when(repository.findTopById_IdEmpleadoAndId_IdFeatureOrderByTsDesc(1L, 2L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Optional<EmpleadoFeatureDTO> result = service.obtenerUltimoValor(1L, 2L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void obtenerUltimoValor_deberiaRetornarVacioSiNoExiste() {
        when(repository.findTopById_IdEmpleadoAndId_IdFeatureOrderByTsDesc(1L, 2L)).thenReturn(Optional.empty());
        Optional<EmpleadoFeatureDTO> result = service.obtenerUltimoValor(1L, 2L);
        assertTrue(result.isEmpty());
    }

    @Test
    void filtrarPorEmpleadoYFechas_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoFeature entity = mock(EmpleadoFeature.class);
        EmpleadoFeatureDTO dto = mock(EmpleadoFeatureDTO.class);
        Page<EmpleadoFeature> page = new PageImpl<>(List.of(entity));
        LocalDateTime desde = LocalDateTime.now().minusDays(10);
        LocalDateTime hasta = LocalDateTime.now();
        when(repository.findById_IdEmpleadoAndTsBetween(1L, desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoFeatureDTO> result = service.filtrarPorEmpleadoYFechas(1L, desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoFeature entity = mock(EmpleadoFeature.class);
        EmpleadoFeatureDTO dto = mock(EmpleadoFeatureDTO.class);
        Page<EmpleadoFeature> page = new PageImpl<>(List.of(entity));
        when(repository.findById_IdEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoFeatureDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaLanzarExcepcionSiIdInvalido() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoFeatureException ex = assertThrows(EmpleadoFeatureException.class, () -> service.listarPorEmpleado(0L, pageable));
        assertTrue(ex.getMessage().contains("idEmpleado debe ser válido"));
    }

    @Test
    void listarPorFeature_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoFeature entity = mock(EmpleadoFeature.class);
        EmpleadoFeatureDTO dto = mock(EmpleadoFeatureDTO.class);
        Page<EmpleadoFeature> page = new PageImpl<>(List.of(entity));
        when(repository.findById_IdFeature(2L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EmpleadoFeatureDTO> result = service.listarPorFeature(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorFeature_deberiaLanzarExcepcionSiIdInvalido() {
        Pageable pageable = mock(Pageable.class);
        EmpleadoFeatureException ex = assertThrows(EmpleadoFeatureException.class, () -> service.listarPorFeature(-1L, pageable));
        assertTrue(ex.getMessage().contains("idFeature debe ser válido"));
    }
}

