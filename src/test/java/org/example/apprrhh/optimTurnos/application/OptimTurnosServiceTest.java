package org.example.apprrhh.optimTurnos.application;

import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosDTO;
import org.example.apprrhh.optimTurnos.application.dto.OptimTurnosRequest;
import org.example.apprrhh.optimTurnos.application.mapper.OptimTurnosMapper;
import org.example.apprrhh.optimTurnos.domain.OptimTurnos;
import org.example.apprrhh.optimTurnos.domain.OptimTurnosRepository;
import org.example.apprrhh.optimTurnos.infrastructure.OptimTurnosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OptimTurnosServiceTest {
    @Mock OptimTurnosRepository repository;
    @Mock OptimTurnosMapper mapper;
    @Mock ModeloIARepository modeloIARepository;
    OptimTurnosService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new OptimTurnosService(repository, mapper, modeloIARepository);
    }

    @Test
    void crear_deberiaCrearOptimTurnos() {
        OptimTurnosRequest req = mock(OptimTurnosRequest.class);
        OptimTurnos entity = mock(OptimTurnos.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        when(req.periodo()).thenReturn("2024-01");
        when(req.idModelo()).thenReturn(1L);
        when(req.parametrosJson()).thenReturn("{}");
        when(req.resultadoJson()).thenReturn("{}");
        when(repository.existsByPeriodoAndModelo("2024-01", 1L)).thenReturn(false);
        // El mapper puede recibir una copia del request, así que debe aceptar cualquier argumento
        when(mapper.toEntity(any())).thenReturn(entity);
        when(mapper.toDTO(any())).thenReturn(dto);
        when(repository.save(entity)).thenReturn(entity);
        OptimTurnosDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(repository).save(entity);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiYaExiste() {
        OptimTurnosRequest req = mock(OptimTurnosRequest.class);
        when(req.periodo()).thenReturn("2024-01");
        when(req.idModelo()).thenReturn(1L);
        when(req.parametrosJson()).thenReturn("{}");
        when(req.resultadoJson()).thenReturn("{}");
        when(repository.existsByPeriodoAndModelo("2024-01", 1L)).thenReturn(true);
        assertThrows(OptimTurnosException.class, () -> service.crear(req));
    }

    @Test
    void obtener_deberiaRetornarOptimTurnos() {
        OptimTurnos entity = mock(OptimTurnos.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        assertEquals(dto, service.obtener(1L));
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OptimTurnosException.class, () -> service.obtener(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        OptimTurnos entity = mock(OptimTurnos.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OptimTurnos> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<OptimTurnosDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void actualizar_deberiaActualizarOptimTurnos() {
        OptimTurnosRequest req = mock(OptimTurnosRequest.class);
        OptimTurnos existente = mock(OptimTurnos.class);
        ModeloIA modelo = mock(ModeloIA.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(req.idModelo()).thenReturn(2L);
        when(existente.getModelo()).thenReturn(null);
        when(modeloIARepository.findById(2L)).thenReturn(Optional.of(modelo));
        doNothing().when(existente).setModelo(modelo);
        doNothing().when(mapper).updateFromRequest(req, existente);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        OptimTurnosDTO result = service.actualizar(1L, req);
        assertEquals(dto, result);
        verify(existente).setModelo(modelo);
        verify(mapper).updateFromRequest(any(OptimTurnosRequest.class), eq(existente));
        verify(repository).save(existente);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        OptimTurnosRequest req = mock(OptimTurnosRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OptimTurnosException.class, () -> service.actualizar(1L, req));
    }

    @Test
    void eliminar_deberiaEliminarOptimTurnos() {
        OptimTurnos entity = mock(OptimTurnos.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OptimTurnosException.class, () -> service.eliminar(1L));
    }

    @Test
    void listarPorPeriodo_deberiaRetornarPagina() {
        OptimTurnos entity = mock(OptimTurnos.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OptimTurnos> page = new PageImpl<>(List.of(entity));
        when(repository.findByPeriodo("2024-01", pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<OptimTurnosDTO> result = service.listarPorPeriodo("2024-01", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorModelo_deberiaRetornarPagina() {
        OptimTurnos entity = mock(OptimTurnos.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OptimTurnos> page = new PageImpl<>(List.of(entity));
        when(repository.findByModelo(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<OptimTurnosDTO> result = service.listarPorModelo(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarRecientes_deberiaRetornarPagina() {
        OptimTurnos entity = mock(OptimTurnos.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<OptimTurnos> page = new PageImpl<>(List.of(entity));
        when(repository.findRecientes(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<OptimTurnosDTO> result = service.listarRecientes(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorRangoFechas_deberiaRetornarPagina() {
        OptimTurnos entity = mock(OptimTurnos.class);
        OptimTurnosDTO dto = mock(OptimTurnosDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        LocalDateTime desde = LocalDateTime.now().minusDays(1);
        LocalDateTime hasta = LocalDateTime.now();
        Page<OptimTurnos> page = new PageImpl<>(List.of(entity));
        when(repository.findByPeriodoFechas(desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<OptimTurnosDTO> result = service.listarPorRangoFechas(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorRangoFechas_deberiaLanzarExcepcionSiFechasInvalidas() {
        Pageable pageable = PageRequest.of(0, 10);
        LocalDateTime desde = LocalDateTime.now();
        LocalDateTime hasta = LocalDateTime.now().minusDays(1);
        assertThrows(OptimTurnosException.class, () -> service.listarPorRangoFechas(null, hasta, pageable));
        assertThrows(OptimTurnosException.class, () -> service.listarPorRangoFechas(desde, null, pageable));
        assertThrows(OptimTurnosException.class, () -> service.listarPorRangoFechas(desde, hasta, pageable));
    }

    @Test
    void obtenerResumenPorPeriodo_deberiaRetornarLista() {
        Object[] row = new Object[]{"2024-01", 5L, LocalDateTime.now()};

        when(repository.obtenerResumenPorPeriodo()).thenReturn(java.util.Collections.singletonList(row));
        List<String> result = service.obtenerResumenPorPeriodo();
        assertEquals(1, result.size());
        assertTrue(result.getFirst().contains("2024-01"));
    }
}
