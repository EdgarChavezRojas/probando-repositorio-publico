package org.example.apprrhh.prediccionRotacion.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionDTO;
import org.example.apprrhh.prediccionRotacion.application.dto.PrediccionRotacionRequest;
import org.example.apprrhh.prediccionRotacion.application.mapper.PrediccionRotacionMapper;
import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacion;
import org.example.apprrhh.prediccionRotacion.domain.PrediccionRotacionRepository;
import org.example.apprrhh.prediccionRotacion.infrastructure.PrediccionRotacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PrediccionRotacionServiceTest {
    @Mock
    private PrediccionRotacionRepository repository;
    @Mock
    private PrediccionRotacionMapper mapper;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private ModeloIARepository modeloIARepository;
    @Mock
    private ObjectMapper objectMapper;
    @InjectMocks
    private PrediccionRotacionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrear_ok() throws Exception {
        PrediccionRotacionRequest request = mock(PrediccionRotacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idModelo()).thenReturn(2L);
        when(request.probabilidad()).thenReturn(0.5);
        when(request.fechaPred()).thenReturn(LocalDateTime.now());
        when(request.explicabilidadJson()).thenReturn("{\"a\":1}");
        Empleado empleado = mock(Empleado.class);
        ModeloIA modelo = mock(ModeloIA.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(modeloIARepository.findById(2L)).thenReturn(Optional.of(modelo));
        when(empleadoRepository.existsById(1L)).thenReturn(true);
        when(modelo.getFechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.findByEmpleado(eq(1L), any(Pageable.class))).thenReturn(new PageImpl<>(Collections.emptyList()));
        PrediccionRotacion entity = mock(PrediccionRotacion.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        PrediccionRotacionDTO dto = mock(PrediccionRotacionDTO.class);
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(objectMapper.writeValueAsString(anyString())).thenReturn("{\"a\":1}");
        PrediccionRotacionDTO result = service.crear(request);
        assertEquals(dto, result);
    }

    @Test
    void testActualizar_ok() throws Exception {
        Long id = 1L;
        PrediccionRotacionRequest request = mock(PrediccionRotacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idModelo()).thenReturn(2L);
        when(request.probabilidad()).thenReturn(0.7);
        when(request.fechaPred()).thenReturn(LocalDateTime.now());
        when(request.explicabilidadJson()).thenReturn("{\"b\":2}");
        PrediccionRotacion existente = mock(PrediccionRotacion.class);
        Empleado empleado = mock(Empleado.class);
        ModeloIA modelo = mock(ModeloIA.class);
        when(existente.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(existente.getModeloIA()).thenReturn(modelo);
        when(modelo.getIdModelo()).thenReturn(2L);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(modeloIARepository.findById(2L)).thenReturn(Optional.of(modelo));
        when(empleadoRepository.existsById(1L)).thenReturn(true);
        when(modelo.getFechaEntrenamiento()).thenReturn(LocalDateTime.now());
        when(repository.findByEmpleado(eq(1L), any(Pageable.class))).thenReturn(new PageImpl<>(Collections.emptyList()));
        when(repository.save(existente)).thenReturn(existente);
        PrediccionRotacionDTO dto = mock(PrediccionRotacionDTO.class);
        when(mapper.toDTO(existente)).thenReturn(dto);
        when(objectMapper.writeValueAsString(anyString())).thenReturn("{\"b\":2}");
        PrediccionRotacionDTO result = service.actualizar(id, request);
        assertEquals(dto, result);
    }

    @Test
    void testEliminar_ok() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testEliminar_noExiste() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThrows(PrediccionRotacionException.class, () -> service.eliminar(1L));
    }

    @Test
    void testObtenerExplicabilidad_ok() throws Exception {
        PrediccionRotacion pred = mock(PrediccionRotacion.class);
        when(repository.findById(1L)).thenReturn(Optional.of(pred));
        when(pred.getExplicabilidadJson()).thenReturn("{\"a\":1}");
        Map<String, Double> explicabilidad = Map.of("a", 1.0);
        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenReturn(explicabilidad);
        Map<String, Double> result = service.obtenerExplicabilidad(1L);
        assertEquals(explicabilidad, result);
    }

    @Test
    void testObtenerExplicabilidad_vacio() {
        PrediccionRotacion pred = mock(PrediccionRotacion.class);
        when(repository.findById(1L)).thenReturn(Optional.of(pred));
        when(pred.getExplicabilidadJson()).thenReturn("");
        Map<String, Double> result = service.obtenerExplicabilidad(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void testListarPorEmpleado() {
        Pageable pageable = mock(Pageable.class);
        PrediccionRotacion entity = mock(PrediccionRotacion.class);
        PrediccionRotacionDTO dto = mock(PrediccionRotacionDTO.class);
        Page<PrediccionRotacion> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PrediccionRotacionDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorModelo() {
        Pageable pageable = mock(Pageable.class);
        PrediccionRotacion entity = mock(PrediccionRotacion.class);
        PrediccionRotacionDTO dto = mock(PrediccionRotacionDTO.class);
        Page<PrediccionRotacion> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByModeloIA_IdModelo(2L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PrediccionRotacionDTO> result = service.listarPorModelo(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testPromedioPorModelo() {
        when(repository.promedioProbabilidadPorModelo(2L)).thenReturn(0.8);
        Double result = service.promedioPorModelo(2L);
        assertEquals(0.8, result);
    }

    @Test
    void testConsolidadoRiesgoPorEmpleado() {
        Object[] row = new Object[]{1L, "Juan", 0.7};
        when(repository.consolidadoRiesgoPorEmpleado()).thenReturn(Collections.singletonList(row));
        List<Map<String, Object>> result = service.consolidadoRiesgoPorEmpleado();
        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().get("idEmpleado"));
        assertEquals("Juan", result.getFirst().get("nombre"));
        assertEquals(0.7, result.getFirst().get("riesgoPromedio"));
    }

    @Test
    void testDistribucionPorModelo() {
        Object[] row = new Object[]{2L, 0.8, 1.0, 0.5};
        when(repository.obtenerDistribucionPorModelo()).thenReturn(Collections.singletonList(row));
        List<Map<String, Object>> result = service.distribucionPorModelo();
        assertEquals(1, result.size());
        assertEquals(2L, result.getFirst().get("idModelo"));
        assertEquals(0.8, result.getFirst().get("promedio"));
        assertEquals(1.0, result.getFirst().get("max"));
        assertEquals(0.5, result.getFirst().get("min"));
    }

    @Test
    void testEmpleadosEnRiesgo() {
        Pageable pageable = mock(Pageable.class);
        PrediccionRotacion entity = mock(PrediccionRotacion.class);
        PrediccionRotacionDTO dto = mock(PrediccionRotacionDTO.class);
        Page<PrediccionRotacion> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findEmpleadosEnRiesgo(0.7, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PrediccionRotacionDTO> result = service.empleadosEnRiesgo(0.7, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testBuscarPorRangoFechas() {
        Pageable pageable = mock(Pageable.class);
        PrediccionRotacion entity = mock(PrediccionRotacion.class);
        PrediccionRotacionDTO dto = mock(PrediccionRotacionDTO.class);
        Page<PrediccionRotacion> page = new PageImpl<>(Collections.singletonList(entity));
        LocalDateTime desde = LocalDateTime.now().minusDays(1);
        LocalDateTime hasta = LocalDateTime.now();
        when(repository.findByFechaPredBetween(1L, desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PrediccionRotacionDTO> result = service.buscarPorRangoFechas(1L, desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
