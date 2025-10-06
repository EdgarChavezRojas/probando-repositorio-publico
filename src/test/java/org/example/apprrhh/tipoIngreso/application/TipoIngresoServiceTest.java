package org.example.apprrhh.tipoIngreso.application;

import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoDTO;
import org.example.apprrhh.tipoIngreso.application.dto.TipoIngresoRequest;
import org.example.apprrhh.tipoIngreso.application.mapper.TipoIngresoMapper;
import org.example.apprrhh.tipoIngreso.domain.TipoIngreso;
import org.example.apprrhh.tipoIngreso.domain.TipoIngresoRepository;
import org.example.apprrhh.tipoIngreso.infrastructure.TipoIngresoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TipoIngresoServiceTest {
    @Mock
    private TipoIngresoRepository repo;
    @Mock
    private TipoIngresoMapper mapper;
    @InjectMocks
    private TipoIngresoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreate_ok() {
        TipoIngresoRequest req = mock(TipoIngresoRequest.class);
        when(req.factor()).thenReturn(BigDecimal.valueOf(1.5));
        TipoIngreso entity = mock(TipoIngreso.class);
        TipoIngreso saved = mock(TipoIngreso.class);
        TipoIngresoDTO dto = mock(TipoIngresoDTO.class);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repo.save(any())).thenReturn(saved);
        when(mapper.toResponse(any())).thenReturn(dto);
        TipoIngresoDTO result = service.create(req);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_factorCero() {
        TipoIngresoRequest req = mock(TipoIngresoRequest.class);
        when(req.factor()).thenReturn(BigDecimal.ZERO);
        assertThrows(TipoIngresoException.class, () -> service.create(req));
    }

    @Test
    void testCreate_factorNegativo() {
        TipoIngresoRequest req = mock(TipoIngresoRequest.class);
        when(req.factor()).thenReturn(BigDecimal.valueOf(-2));
        assertThrows(TipoIngresoException.class, () -> service.create(req));
    }

    @Test
    void testFindById_ok() {
        TipoIngreso entity = mock(TipoIngreso.class);
        TipoIngresoDTO dto = mock(TipoIngresoDTO.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(dto);
        TipoIngresoDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void testFindById_noExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoIngresoException.class, () -> service.findById(1L));
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        TipoIngreso entity = mock(TipoIngreso.class);
        TipoIngresoDTO dto = mock(TipoIngresoDTO.class);
        Page<TipoIngreso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repo.findAll(pageable)).thenReturn(page);
        when(mapper.toResponse(entity)).thenReturn(dto);
        Page<TipoIngresoDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testUpdate_ok() {
        TipoIngresoRequest req = mock(TipoIngresoRequest.class);
        when(req.nombre()).thenReturn("Ingreso actualizado");
        when(req.descripcion()).thenReturn("desc");
        when(req.esHoraExtra()).thenReturn(true);
        when(req.factor()).thenReturn(BigDecimal.valueOf(2));
        TipoIngreso entity = mock(TipoIngreso.class);
        TipoIngreso saved = mock(TipoIngreso.class);
        TipoIngresoDTO dto = mock(TipoIngresoDTO.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getFactor()).thenReturn(BigDecimal.valueOf(2));
        when(repo.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(dto);
        TipoIngresoDTO result = service.update(1L, req);
        verify(entity).setNombre("Ingreso actualizado");
        verify(entity).setDescripcion("desc");
        verify(entity).setEsHoraExtra(true);
        verify(entity).setFactor(BigDecimal.valueOf(2));
        assertEquals(dto, result);
    }

    @Test
    void testUpdate_noExiste() {
        TipoIngresoRequest req = mock(TipoIngresoRequest.class);
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoIngresoException.class, () -> service.update(1L, req));
    }

    @Test
    void testUpdate_factorCero() {
        TipoIngresoRequest req = mock(TipoIngresoRequest.class);
        when(req.factor()).thenReturn(BigDecimal.ZERO);
        TipoIngreso entity = mock(TipoIngreso.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getFactor()).thenReturn(BigDecimal.ZERO);
        assertThrows(TipoIngresoException.class, () -> service.update(1L, req));
    }

    @Test
    void testDelete_ok() {
        TipoIngreso entity = mock(TipoIngreso.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repo).deleteById(1L);
        service.delete(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void testDelete_noExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoIngresoException.class, () -> service.delete(1L));
    }
}
