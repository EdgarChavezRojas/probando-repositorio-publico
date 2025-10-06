package org.example.apprrhh.flujoAprobacion.application;

import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionDTO;
import org.example.apprrhh.flujoAprobacion.application.dto.FlujoAprobacionRequest;
import org.example.apprrhh.flujoAprobacion.application.mapper.FlujoAprobacionMapper;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacionRepository;
import org.example.apprrhh.flujoAprobacion.infrastructure.FlujoAprobacionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FlujoAprobacionServiceTest {
    @Mock
    private FlujoAprobacionRepository repository;
    @Mock
    private FlujoAprobacionMapper mapper;
    @InjectMocks
    private FlujoAprobacionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new FlujoAprobacionService(repository, mapper);
    }

    @Test
    void create_deberiaCrearFlujo() {
        FlujoAprobacionRequest request = mock(FlujoAprobacionRequest.class);
        when(request.nombre()).thenReturn("Aprobación Test");
        when(request.activo()).thenReturn(true);
        FlujoAprobacion entity = mock(FlujoAprobacion.class);
        FlujoAprobacionDTO dto = mock(FlujoAprobacionDTO.class);
        when(mapper.toEntity(any(FlujoAprobacionRequest.class))).thenReturn(entity);
        when(repository.save(any(FlujoAprobacion.class))).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(dto);
        FlujoAprobacionDTO result = service.create(request);
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void create_deberiaLanzarExcepcionSiNombreVacio() {
        FlujoAprobacionRequest request = mock(FlujoAprobacionRequest.class);
        when(request.nombre()).thenReturn("");
        when(request.activo()).thenReturn(true);
        FlujoAprobacionException ex = assertThrows(FlujoAprobacionException.class, () -> service.create(request));
        assertTrue(ex.getMessage().contains("nombre"));
    }

    @Test
    void create_deberiaLanzarExcepcionSiActivoNull() {
        FlujoAprobacionRequest request = mock(FlujoAprobacionRequest.class);
        when(request.nombre()).thenReturn("Flujo");
        when(request.activo()).thenReturn(null);
        FlujoAprobacionException ex = assertThrows(FlujoAprobacionException.class, () -> service.create(request));
        assertTrue(ex.getMessage().contains("activo"));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        FlujoAprobacion entity = mock(FlujoAprobacion.class);
        FlujoAprobacionDTO dto = mock(FlujoAprobacionDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(dto);
        Page<FlujoAprobacionDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void delete_deberiaEliminarPorId() {
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void cambiarEstado_deberiaActualizarActivo() {
        FlujoAprobacion entity = mock(FlujoAprobacion.class);
        FlujoAprobacionDTO dto = mock(FlujoAprobacionDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(dto);
        FlujoAprobacionDTO result = service.cambiarEstado(1L, false);
        verify(entity).setActivo(false);
        verify(repository).save(entity);
        assertEquals(dto, result);
    }

    @Test
    void cambiarEstado_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(FlujoAprobacionException.class, () -> service.cambiarEstado(1L, true));
    }
}
