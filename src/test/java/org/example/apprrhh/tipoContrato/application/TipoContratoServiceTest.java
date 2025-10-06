package org.example.apprrhh.tipoContrato.application;

import org.example.apprrhh.tipoContrato.application.dto.TipoContratoDTO;
import org.example.apprrhh.tipoContrato.application.dto.TipoContratoRequest;
import org.example.apprrhh.tipoContrato.application.mapper.TipoContratoMapper;
import org.example.apprrhh.tipoContrato.domain.TipoContrato;
import org.example.apprrhh.tipoContrato.domain.TipoContratoRepository;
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
import static org.mockito.Mockito.*;

class TipoContratoServiceTest {
    @Mock
    private TipoContratoRepository repository;
    @Mock
    private TipoContratoMapper mapper;
    @InjectMocks
    private TipoContratoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        TipoContrato entity = mock(TipoContrato.class);
        TipoContratoDTO dto = mock(TipoContratoDTO.class);
        Page<TipoContrato> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<TipoContratoDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testFindById_found() {
        TipoContrato entity = mock(TipoContrato.class);
        TipoContratoDTO dto = mock(TipoContratoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        Optional<TipoContratoDTO> result = service.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testFindById_notFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Optional<TipoContratoDTO> result = service.findById(1L);
        assertFalse(result.isPresent());
    }

    @Test
    void testCreate() {
        TipoContratoRequest request = mock(TipoContratoRequest.class);
        TipoContrato entity = mock(TipoContrato.class);
        TipoContrato saved = mock(TipoContrato.class);
        TipoContratoDTO dto = mock(TipoContratoDTO.class);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(any())).thenReturn(saved);
        when(mapper.toDto(any())).thenReturn(dto);
        TipoContratoDTO result = service.create(request);
        assertNotNull(result, "El resultado no debe ser null");
        assertEquals(dto, result);
    }

    @Test
    void testUpdate_found() {
        TipoContratoRequest request = mock(TipoContratoRequest.class);
        TipoContrato entity = mock(TipoContrato.class);
        TipoContrato updated = mock(TipoContrato.class);
        TipoContratoDTO dto = mock(TipoContratoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(entity)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dto);
        Optional<TipoContratoDTO> result = service.update(1L, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testUpdate_notFound() {
        TipoContratoRequest request = mock(TipoContratoRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Optional<TipoContratoDTO> result = service.update(1L, request);
        assertFalse(result.isPresent());
    }

    @Test
    void testDeleteById() {
        doNothing().when(repository).deleteById(1L);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }
}
