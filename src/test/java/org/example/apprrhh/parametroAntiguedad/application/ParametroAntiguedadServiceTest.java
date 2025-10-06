package org.example.apprrhh.parametroAntiguedad.application;

import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadDTO;
import org.example.apprrhh.parametroAntiguedad.application.dto.ParametroAntiguedadRequest;
import org.example.apprrhh.parametroAntiguedad.application.mapper.ParametroAntiguedadMapper;
import org.example.apprrhh.parametroAntiguedad.domain.ParametroAntiguedad;
import org.example.apprrhh.parametroAntiguedad.domain.ParametroAntiguedadRepository;
import org.example.apprrhh.parametroAntiguedad.infrastructure.ParametroAntiguedadException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ParametroAntiguedadServiceTest {
    @Mock ParametroAntiguedadRepository repo;
    @Mock ParametroAntiguedadMapper mapper;
    ParametroAntiguedadService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new ParametroAntiguedadService(repo, mapper);
    }

    @Test
    void create_deberiaCrearParametro() {
        ParametroAntiguedadRequest req = mock(ParametroAntiguedadRequest.class);
        ParametroAntiguedad entity = mock(ParametroAntiguedad.class);
        ParametroAntiguedadDTO dto = mock(ParametroAntiguedadDTO.class);
        when(req.vigenciaDesde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.vigenciaHasta()).thenReturn(LocalDate.of(2024, 12, 31));
        when(req.aniosDesde()).thenReturn(1);
        when(req.aniosHasta()).thenReturn(5);
        when(req.porcentaje()).thenReturn(10.0);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(mapper.toDto(any())).thenReturn(dto);
        when(repo.save(entity)).thenReturn(entity);
        ParametroAntiguedadDTO result = service.create(req);
        assertEquals(dto, result);
        verify(repo).save(entity);
    }

    @Test
    void create_deberiaLanzarExcepcionSiVigenciaInvalida() {
        ParametroAntiguedadRequest req = mock(ParametroAntiguedadRequest.class);
        when(req.vigenciaDesde()).thenReturn(LocalDate.of(2024, 12, 31));
        when(req.vigenciaHasta()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.aniosDesde()).thenReturn(1);
        when(req.aniosHasta()).thenReturn(5);
        when(req.porcentaje()).thenReturn(10.0);
        assertThrows(ParametroAntiguedadException.class, () -> service.create(req));
    }

    @Test
    void create_deberiaLanzarExcepcionSiRangoAniosInvalido() {
        ParametroAntiguedadRequest req = mock(ParametroAntiguedadRequest.class);
        when(req.vigenciaDesde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.vigenciaHasta()).thenReturn(LocalDate.of(2024, 12, 31));
        when(req.aniosDesde()).thenReturn(5);
        when(req.aniosHasta()).thenReturn(1);
        when(req.porcentaje()).thenReturn(10.0);
        assertThrows(ParametroAntiguedadException.class, () -> service.create(req));
    }

    @Test
    void update_deberiaActualizarParametro() {
        ParametroAntiguedadRequest req = mock(ParametroAntiguedadRequest.class);
        ParametroAntiguedad entity = mock(ParametroAntiguedad.class);
        ParametroAntiguedadDTO dto = mock(ParametroAntiguedadDTO.class);
        when(req.vigenciaDesde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.vigenciaHasta()).thenReturn(LocalDate.of(2024, 12, 31));
        when(req.aniosDesde()).thenReturn(1);
        when(req.aniosHasta()).thenReturn(5);
        when(req.porcentaje()).thenReturn(10.0);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        when(repo.save(entity)).thenReturn(entity);
        ParametroAntiguedadDTO result = service.update(1L, req);
        assertEquals(dto, result);
        verify(entity).setVigenciaDesde(LocalDate.of(2024, 1, 1));
        verify(entity).setVigenciaHasta(LocalDate.of(2024, 12, 31));
        verify(entity).setAniosDesde(1);
        verify(entity).setAniosHasta(5);
        verify(entity).setPorcentaje(10.0);
        verify(repo).save(entity);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        ParametroAntiguedadRequest req = mock(ParametroAntiguedadRequest.class);
        when(req.vigenciaDesde()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.vigenciaHasta()).thenReturn(LocalDate.of(2024, 12, 31));
        when(req.aniosDesde()).thenReturn(1);
        when(req.aniosHasta()).thenReturn(5);
        when(req.porcentaje()).thenReturn(10.0);
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ParametroAntiguedadException.class, () -> service.update(1L, req));
    }

    @Test
    void listAll_deberiaRetornarPagina() {
        ParametroAntiguedad entity = mock(ParametroAntiguedad.class);
        ParametroAntiguedadDTO dto = mock(ParametroAntiguedadDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<ParametroAntiguedad> page = new PageImpl<>(List.of(entity));
        when(repo.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<ParametroAntiguedadDTO> result = service.listAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void delete_deberiaEliminarParametro() {
        ParametroAntiguedad entity = mock(ParametroAntiguedad.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repo).deleteById(1L);
        service.delete(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void delete_deberiaLanzarExcepcionSiNoExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ParametroAntiguedadException.class, () -> service.delete(1L));
    }

    @Test
    void findByRangoVigencia_deberiaRetornarPagina() {
        ParametroAntiguedad entity = mock(ParametroAntiguedad.class);
        ParametroAntiguedadDTO dto = mock(ParametroAntiguedadDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<ParametroAntiguedad> page = new PageImpl<>(List.of(entity));
        when(repo.findByRangoVigencia(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<ParametroAntiguedadDTO> result = service.findByRangoVigencia(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByRangoVigencia_deberiaLanzarExcepcionSiFechasInvalidas() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(ParametroAntiguedadException.class, () -> service.findByRangoVigencia(null, LocalDate.of(2024,12,31), pageable));
        assertThrows(ParametroAntiguedadException.class, () -> service.findByRangoVigencia(LocalDate.of(2024,1,1), null, pageable));
        assertThrows(ParametroAntiguedadException.class, () -> service.findByRangoVigencia(LocalDate.of(2024,12,31), LocalDate.of(2024,1,1), pageable));
    }
}
