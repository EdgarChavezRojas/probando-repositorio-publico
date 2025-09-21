package org.example.apprrhh.tipoDependiente.application;

import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteDTO;
import org.example.apprrhh.tipoDependiente.application.dto.TipoDependienteRequest;
import org.example.apprrhh.tipoDependiente.application.mapper.TipoDependienteMapper;
import org.example.apprrhh.tipoDependiente.domain.TipoDependiente;
import org.example.apprrhh.tipoDependiente.domain.TipoDependienteRepository;
import org.example.apprrhh.tipoDependiente.infrastructure.TipoDependienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TipoDependienteServiceTest {
    @Mock
    private TipoDependienteRepository repo;
    @Mock
    private TipoDependienteMapper mapper;
    @InjectMocks
    private TipoDependienteService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreate_ok() {
        TipoDependienteRequest request = mock(TipoDependienteRequest.class);
        when(request.nombre()).thenReturn("Hijo");
        when(repo.findByNombre("Hijo")).thenReturn(Optional.empty());
        TipoDependiente entity = mock(TipoDependiente.class);
        TipoDependiente saved = mock(TipoDependiente.class);
        TipoDependienteDTO dto = mock(TipoDependienteDTO.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repo.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        TipoDependienteDTO result = service.create(request);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_nombreDuplicado() {
        TipoDependienteRequest request = mock(TipoDependienteRequest.class);
        when(request.nombre()).thenReturn("Hijo");
        when(repo.findByNombre("Hijo")).thenReturn(Optional.of(mock(TipoDependiente.class)));
        assertThrows(TipoDependienteException.class, () -> service.create(request));
    }

    @Test
    void testUpdate_ok() {
        TipoDependienteRequest request = mock(TipoDependienteRequest.class);
        when(request.nombre()).thenReturn("Padre");
        when(request.descripcion()).thenReturn("desc");
        when(repo.findByNombre("Padre")).thenReturn(Optional.empty());
        TipoDependiente entity = mock(TipoDependiente.class);
        TipoDependiente saved = mock(TipoDependiente.class);
        TipoDependienteDTO dto = mock(TipoDependienteDTO.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(repo.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        TipoDependienteDTO result = service.update(1L, request);
        verify(entity).setNombre("Padre");
        verify(entity).setDescripcion("desc");
        assertEquals(dto, result);
    }

    @Test
    void testUpdate_noExiste() {
        TipoDependienteRequest request = mock(TipoDependienteRequest.class);
        when(request.nombre()).thenReturn("Padre");
        when(repo.findByNombre("Padre")).thenReturn(Optional.empty());
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoDependienteException.class, () -> service.update(1L, request));
    }

    @Test
    void testUpdate_nombreDuplicado() {
        TipoDependienteRequest request = mock(TipoDependienteRequest.class);
        when(request.nombre()).thenReturn("Padre");
        when(repo.findByNombre("Padre")).thenReturn(Optional.of(mock(TipoDependiente.class)));
        assertThrows(TipoDependienteException.class, () -> service.update(1L, request));
    }

    @Test
    void testListAll() {
        Pageable pageable = mock(Pageable.class);
        TipoDependiente entity = mock(TipoDependiente.class);
        TipoDependienteDTO dto = mock(TipoDependienteDTO.class);
        Page<TipoDependiente> page = new PageImpl<>(Collections.singletonList(entity));
        when(repo.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<TipoDependienteDTO> result = service.listAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testDelete_ok() {
        TipoDependiente entity = mock(TipoDependiente.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repo).deleteById(1L);
        service.delete(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void testDelete_noExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoDependienteException.class, () -> service.delete(1L));
    }
}

