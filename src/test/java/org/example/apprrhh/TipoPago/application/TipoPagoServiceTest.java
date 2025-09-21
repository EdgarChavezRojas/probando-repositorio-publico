package org.example.apprrhh.TipoPago.application;

import org.example.apprrhh.TipoPago.application.dto.TipoPagoDTO;
import org.example.apprrhh.TipoPago.application.dto.TipoPagoRequest;
import org.example.apprrhh.TipoPago.application.mapper.TipoPagoMapper;
import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.TipoPago.domain.TipoPagoRepository;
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

class TipoPagoServiceTest {
    @Mock
    private TipoPagoRepository repository;
    @Mock
    private TipoPagoMapper mapper;
    @InjectMocks
    private TipoPagoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        TipoPago entity = mock(TipoPago.class);
        TipoPagoDTO dto = mock(TipoPagoDTO.class);
        Page<TipoPago> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);
        Page<TipoPagoDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testFindById_found() {
        TipoPago entity = mock(TipoPago.class);
        TipoPagoDTO dto = mock(TipoPagoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);
        Optional<TipoPagoDTO> result = service.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testFindById_notFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Optional<TipoPagoDTO> result = service.findById(1L);
        assertFalse(result.isPresent());
    }

    @Test
    void testCreate() {
        TipoPagoRequest request = mock(TipoPagoRequest.class);
        TipoPago entity = mock(TipoPago.class);
        TipoPago saved = mock(TipoPago.class);
        TipoPagoDTO dto = mock(TipoPagoDTO.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dto);
        TipoPagoDTO result = service.create(request);
        assertEquals(dto, result);
    }

    @Test
    void testUpdate_found() {
        TipoPagoRequest request = mock(TipoPagoRequest.class);
        TipoPago entity = mock(TipoPago.class);
        TipoPago updated = mock(TipoPago.class);
        TipoPagoDTO dto = mock(TipoPagoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(entity)).thenReturn(updated);
        when(mapper.toDto(updated)).thenReturn(dto);
        Optional<TipoPagoDTO> result = service.update(1L, request);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void testUpdate_notFound() {
        TipoPagoRequest request = mock(TipoPagoRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        Optional<TipoPagoDTO> result = service.update(1L, request);
        assertFalse(result.isPresent());
    }

    @Test
    void testDeleteById() {
        doNothing().when(repository).deleteById(1L);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }
}

