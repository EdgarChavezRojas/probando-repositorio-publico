package org.example.apprrhh.tipoSalida.application;

import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaDTO;
import org.example.apprrhh.tipoSalida.application.dto.TipoSalidaRequest;
import org.example.apprrhh.tipoSalida.application.mapper.TipoSalidaMapper;
import org.example.apprrhh.tipoSalida.domain.TipoSalida;
import org.example.apprrhh.tipoSalida.domain.TipoSalidaRepository;
import org.example.apprrhh.tipoSalida.infrastructure.TipoSalidaException;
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

class TipoSalidaServiceTest {
    @Mock
    private TipoSalidaRepository repo;
    @Mock
    private TipoSalidaMapper mapper;
    @InjectMocks
    private TipoSalidaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreate_ok() {
        TipoSalidaRequest req = mock(TipoSalidaRequest.class);
        when(req.nombre()).thenReturn("Salida válida");
        TipoSalida entity = mock(TipoSalida.class);
        TipoSalida saved = mock(TipoSalida.class);
        TipoSalidaDTO dto = mock(TipoSalidaDTO.class);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repo.save(any())).thenReturn(saved);
        when(mapper.toResponse(any())).thenReturn(dto);
        TipoSalidaDTO result = service.create(req);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_nombreNulo() {
        TipoSalidaRequest req = mock(TipoSalidaRequest.class);
        when(req.nombre()).thenReturn(null);
        assertThrows(TipoSalidaException.class, () -> service.create(req));
    }

    @Test
    void testCreate_nombreVacio() {
        TipoSalidaRequest req = mock(TipoSalidaRequest.class);
        when(req.nombre()).thenReturn("");
        assertThrows(TipoSalidaException.class, () -> service.create(req));
    }

    @Test
    void testFindById_ok() {
        TipoSalida entity = mock(TipoSalida.class);
        TipoSalidaDTO dto = mock(TipoSalidaDTO.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(dto);
        TipoSalidaDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void testFindById_noExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoSalidaException.class, () -> service.findById(1L));
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        TipoSalida entity = mock(TipoSalida.class);
        TipoSalidaDTO dto = mock(TipoSalidaDTO.class);
        Page<TipoSalida> page = new PageImpl<>(Collections.singletonList(entity));
        when(repo.findAll(pageable)).thenReturn(page);
        when(mapper.toResponse(entity)).thenReturn(dto);
        Page<TipoSalidaDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testUpdate_ok() {
        TipoSalidaRequest req = mock(TipoSalidaRequest.class);
        when(req.nombre()).thenReturn("Salida actualizada");
        when(req.descripcion()).thenReturn("desc");
        when(req.goceHaberes()).thenReturn(true);
        TipoSalida entity = mock(TipoSalida.class);
        TipoSalida saved = mock(TipoSalida.class);
        TipoSalidaDTO dto = mock(TipoSalidaDTO.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getNombre()).thenReturn("Salida actualizada");
        when(repo.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(dto);
        TipoSalidaDTO result = service.update(1L, req);
        verify(entity).setNombre("Salida actualizada");
        verify(entity).setDescripcion("desc");
        verify(entity).setGoceHaberes(true);
        assertEquals(dto, result);
    }

    @Test
    void testUpdate_noExiste() {
        TipoSalidaRequest req = mock(TipoSalidaRequest.class);
        when(req.nombre()).thenReturn("Salida actualizada");
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoSalidaException.class, () -> service.update(1L, req));
    }

    @Test
    void testUpdate_nombreNulo() {
        TipoSalidaRequest req = mock(TipoSalidaRequest.class);
        when(req.nombre()).thenReturn(null);
        TipoSalida entity = mock(TipoSalida.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(entity.getNombre()).thenReturn(null);
        assertThrows(TipoSalidaException.class, () -> service.update(1L, req));
    }

    @Test
    void testDelete_ok() {
        TipoSalida entity = mock(TipoSalida.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repo).deleteById(1L);
        service.delete(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void testDelete_noExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoSalidaException.class, () -> service.delete(1L));
    }
}
