package org.example.apprrhh.tipoEgreso.application;

import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoDTO;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoRequest;
import org.example.apprrhh.tipoEgreso.application.mapper.TipoEgresoMapper;
import org.example.apprrhh.tipoEgreso.domain.TipoEgreso;
import org.example.apprrhh.tipoEgreso.domain.TipoEgresoRepository;
import org.example.apprrhh.tipoEgreso.infrastructure.TipoEgresoException;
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

class TipoEgresoServiceTest {
    @Mock
    private TipoEgresoRepository repo;
    @Mock
    private TipoEgresoMapper mapper;
    @InjectMocks
    private TipoEgresoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreate_ok() {
        TipoEgresoRequest req = mock(TipoEgresoRequest.class);
        when(req.nombre()).thenReturn("Egreso válido");
        TipoEgreso entity = mock(TipoEgreso.class);
        TipoEgreso saved = mock(TipoEgreso.class);
        TipoEgresoDTO dto = mock(TipoEgresoDTO.class);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repo.save(any())).thenReturn(saved);
        when(mapper.toResponse(any())).thenReturn(dto);
        TipoEgresoDTO result = service.create(req);
        assertEquals(dto, result);
    }

    @Test
    void testCreate_nombreNulo() {
        TipoEgresoRequest req = mock(TipoEgresoRequest.class);
        when(req.nombre()).thenReturn(null);
        assertThrows(TipoEgresoException.class, () -> service.create(req));
    }

    @Test
    void testCreate_nombreVacio() {
        TipoEgresoRequest req = mock(TipoEgresoRequest.class);
        when(req.nombre()).thenReturn("");
        assertThrows(TipoEgresoException.class, () -> service.create(req));
    }

    @Test
    void testFindById_ok() {
        TipoEgreso entity = mock(TipoEgreso.class);
        TipoEgresoDTO dto = mock(TipoEgresoDTO.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(dto);
        TipoEgresoDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void testFindById_noExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoEgresoException.class, () -> service.findById(1L));
    }

    @Test
    void testFindAll() {
        Pageable pageable = mock(Pageable.class);
        TipoEgreso entity = mock(TipoEgreso.class);
        TipoEgresoDTO dto = mock(TipoEgresoDTO.class);
        Page<TipoEgreso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repo.findAll(pageable)).thenReturn(page);
        when(mapper.toResponse(entity)).thenReturn(dto);
        Page<TipoEgresoDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testUpdate_ok() {
        TipoEgresoRequest req = mock(TipoEgresoRequest.class);
        when(req.nombre()).thenReturn("Nuevo nombre");
        when(req.descripcion()).thenReturn("desc");
        TipoEgreso entity = mock(TipoEgreso.class);
        TipoEgreso saved = mock(TipoEgreso.class);
        TipoEgresoDTO dto = mock(TipoEgresoDTO.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        // Mock para que getNombre() devuelva el nombre esperado
        when(entity.getNombre()).thenReturn("Nuevo nombre");
        when(repo.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(dto);
        TipoEgresoDTO result = service.update(1L, req);
        verify(entity).setNombre("Nuevo nombre");
        verify(entity).setDescripcion("desc");
        assertEquals(dto, result);
    }

    @Test
    void testUpdate_noExiste() {
        TipoEgresoRequest req = mock(TipoEgresoRequest.class);
        when(req.nombre()).thenReturn("Nuevo nombre");
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoEgresoException.class, () -> service.update(1L, req));
    }

    @Test
    void testUpdate_nombreNulo() {
        TipoEgresoRequest req = mock(TipoEgresoRequest.class);
        when(req.nombre()).thenReturn(null);
        TipoEgreso entity = mock(TipoEgreso.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        assertThrows(TipoEgresoException.class, () -> service.update(1L, req));
    }

    @Test
    void testDelete_ok() {
        TipoEgreso entity = mock(TipoEgreso.class);
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repo).deleteById(1L);
        service.delete(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void testDelete_noExiste() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(TipoEgresoException.class, () -> service.delete(1L));
    }
}
