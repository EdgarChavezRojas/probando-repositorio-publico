package org.example.apprrhh.modeloIA.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.modeloIA.application.dto.ModeloIAEstadisticasDTO;
import org.example.apprrhh.modeloIA.application.dto.ModeloIARequest;
import org.example.apprrhh.modeloIA.application.dto.ModeloIADTO;
import org.example.apprrhh.modeloIA.application.mapper.ModeloIAMapper;
import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.modeloIA.domain.TipoModelo;
import org.example.apprrhh.modeloIA.infrastructure.ModeloIAException;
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
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ModeloIAServiceTest {
    @Mock
    private ModeloIARepository repository;
    @Mock
    private ModeloIAMapper mapper;
    @InjectMocks
    private ModeloIAService service;
    @Mock
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearModelo() throws Exception {
        ModeloIARequest request = mock(ModeloIARequest.class);
        when(request.nombre()).thenReturn("modelo1");
        when(request.version()).thenReturn("v1");
        when(request.tipo()).thenReturn("CLASIFICACION");
        when(request.fechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(request.metricas()).thenReturn(Map.of("accuracy", 0.95));
        when(repository.existsByNombreAndVersion(anyString(), anyString())).thenReturn(false);
        ModeloIA entity = mock(ModeloIA.class);
        when(mapper.toEntity(any(ModeloIARequest.class))).thenReturn(entity);
        when(objectMapper.writeValueAsString(any())).thenReturn("{\"accuracy\":0.95}");
        ModeloIA saved = mock(ModeloIA.class);
        when(repository.save(entity)).thenReturn(saved);
        ModeloIADTO dto = mock(ModeloIADTO.class);
        when(mapper.toDTO(saved)).thenReturn(dto);
        ModeloIADTO result = service.crear(request);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiNombreDuplicado() {
        ModeloIARequest request = mock(ModeloIARequest.class);
        when(request.nombre()).thenReturn("modelo1");
        when(request.version()).thenReturn("v1");
        when(request.tipo()).thenReturn("CLASIFICACION");
        when(request.fechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.existsByNombreAndVersion(anyString(), anyString())).thenReturn(true);
        assertThrows(ModeloIAException.class, () -> service.crear(request));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiErrorSerializandoMetricas() throws Exception {
        ModeloIARequest request = mock(ModeloIARequest.class);
        when(request.nombre()).thenReturn("modelo1");
        when(request.version()).thenReturn("v1");
        when(request.tipo()).thenReturn("CLASIFICACION");
        when(request.fechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(request.metricas()).thenReturn(Map.of("accuracy", 0.95));
        when(repository.existsByNombreAndVersion(anyString(), anyString())).thenReturn(false);
        ModeloIA entity = mock(ModeloIA.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("error"){});
        assertThrows(ModeloIAException.class, () -> service.crear(request));
    }

    @Test
    void actualizar_deberiaActualizarModelo() throws Exception {
        ModeloIARequest request = mock(ModeloIARequest.class);
        when(request.nombre()).thenReturn("modelo1");
        when(request.version()).thenReturn("v1");
        when(request.tipo()).thenReturn("CLASIFICACION");
        when(request.fechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(request.metricas()).thenReturn(Map.of("accuracy", 0.95));
        ModeloIA existente = mock(ModeloIA.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByNombreAndVersion(anyString(), anyString())).thenReturn(false);
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(objectMapper.writeValueAsString(any())).thenReturn("{\"accuracy\":0.95}");
        ModeloIA saved = mock(ModeloIA.class);
        when(repository.save(existente)).thenReturn(saved);
        ModeloIADTO dto = mock(ModeloIADTO.class);
        when(mapper.toDTO(saved)).thenReturn(dto);
        ModeloIADTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        ModeloIARequest request = mock(ModeloIARequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ModeloIAException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void buscarPorId_deberiaRetornarDTO() {
        ModeloIA entity = mock(ModeloIA.class);
        when(entity.getMetricasJson()).thenReturn("{\"accuracy\":0.95}");
        when(entity.getIdModelo()).thenReturn(1L);
        when(entity.getNombre()).thenReturn("modelo1");
        when(entity.getVersion()).thenReturn("v1");
        when(entity.getTipo()).thenReturn(TipoModelo.valueOf("CLASIFICACION"));
        when(entity.getFechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        // No mock de objectMapper.readValue para parsearMetricas, se usará el real
        ModeloIADTO dto = service.buscarPorId(1L);
        assertEquals(1L, dto.idModelo());
        assertEquals("modelo1", dto.nombre());
    }

    @Test
    void buscarPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ModeloIAException.class, () -> service.buscarPorId(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        ModeloIA entity = mock(ModeloIA.class);
        when(entity.getMetricasJson()).thenReturn("{\"accuracy\":0.95}");
        when(entity.getIdModelo()).thenReturn(1L);
        when(entity.getNombre()).thenReturn("modelo1");
        when(entity.getVersion()).thenReturn("v1");
        when(entity.getTipo()).thenReturn(TipoModelo.valueOf("CLASIFICACION"));
        when(entity.getFechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        Page<ModeloIADTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals("modelo1", result.getContent().getFirst().nombre());
    }

    @Test
    void eliminar_deberiaEliminar() {
        when(repository.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThrows(ModeloIAException.class, () -> service.eliminar(1L));
    }

    @Test
    void buscarPorTipo_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        ModeloIA entity = mock(ModeloIA.class);
        when(entity.getMetricasJson()).thenReturn("{\"accuracy\":0.95}");
        when(entity.getIdModelo()).thenReturn(1L);
        when(entity.getNombre()).thenReturn("modelo1");
        when(entity.getVersion()).thenReturn("v1");
        when(entity.getTipo()).thenReturn(TipoModelo.valueOf("CLASIFICACION"));
        when(entity.getFechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.findByTipo(TipoModelo.valueOf("CLASIFICACION"), pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        Page<ModeloIADTO> result = service.buscarPorTipo(TipoModelo.valueOf("CLASIFICACION"), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals("modelo1", result.getContent().getFirst().nombre());
    }

    @Test
    void obtenerVersionesPorNombre_deberiaRetornarLista() {
        ModeloIA entity = mock(ModeloIA.class);
        when(entity.getMetricasJson()).thenReturn("{\"accuracy\":0.95}");
        when(entity.getIdModelo()).thenReturn(1L);
        when(entity.getNombre()).thenReturn("modelo1");
        when(entity.getVersion()).thenReturn("v1");
        when(entity.getTipo()).thenReturn(TipoModelo.valueOf("CLASIFICACION"));
        when(entity.getFechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.findVersionesByNombre("modelo1")).thenReturn(List.of(entity));
        List<ModeloIADTO> result = service.obtenerVersionesPorNombre("modelo1");
        assertEquals(1, result.size());
        assertEquals("modelo1", result.getFirst().nombre());
    }

    @Test
    void obtenerVersionesPorNombre_deberiaLanzarExcepcionSiNombreVacio() {
        assertThrows(ModeloIAException.class, () -> service.obtenerVersionesPorNombre(" "));
    }

    @Test
    void listarRecientes_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        ModeloIA entity = mock(ModeloIA.class);
        when(entity.getMetricasJson()).thenReturn("{\"accuracy\":0.95}");
        when(entity.getIdModelo()).thenReturn(1L);
        when(entity.getNombre()).thenReturn("modelo1");
        when(entity.getVersion()).thenReturn("v1");
        when(entity.getTipo()).thenReturn(TipoModelo.valueOf("CLASIFICACION"));
        when(entity.getFechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.findRecientes(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        Page<ModeloIADTO> result = service.listarRecientes(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals("modelo1", result.getContent().getFirst().nombre());
    }

    @Test
    void obtenerEstadisticas_deberiaRetornarLista() {
        Object[] row = new Object[]{TipoModelo.CLASIFICACION, 5L, 0.9, 0.8};
        java.util.ArrayList<Object[]> rows = new java.util.ArrayList<>();
        rows.add(row);
        when(repository.obtenerEstadisticasGlobales()).thenReturn(rows);
        List<ModeloIAEstadisticasDTO> result = service.obtenerEstadisticas();
        assertEquals(1, result.size());
        assertEquals(TipoModelo.CLASIFICACION, result.getFirst().tipo());
        assertEquals(5L, result.getFirst().totalModelos());
    }

    @Test
    void rollbackVersion_deberiaCrearRollback() {
        ModeloIA versionAnterior = mock(ModeloIA.class);
        when(versionAnterior.getNombre()).thenReturn("modelo1");
        when(versionAnterior.getVersion()).thenReturn("v1");
        when(versionAnterior.getTipo()).thenReturn(TipoModelo.valueOf("CLASIFICACION"));
        when(versionAnterior.getMetricasJson()).thenReturn("{\"accuracy\":0.95}");
        when(repository.findByNombreAndVersion("modelo1", "v1")).thenReturn(Optional.of(versionAnterior));
        ModeloIA rollback = mock(ModeloIA.class);
        when(repository.save(any(ModeloIA.class))).thenReturn(rollback);
        ModeloIADTO dto = mock(ModeloIADTO.class);
        when(mapper.toDTO(rollback)).thenReturn(dto);
        ModeloIADTO result = service.rollbackVersion("modelo1", "v1");
        assertEquals(dto, result);
    }

    @Test
    void rollbackVersion_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findByNombreAndVersion("modelo1", "v1")).thenReturn(Optional.empty());
        assertThrows(ModeloIAException.class, () -> service.rollbackVersion("modelo1", "v1"));
    }
}
