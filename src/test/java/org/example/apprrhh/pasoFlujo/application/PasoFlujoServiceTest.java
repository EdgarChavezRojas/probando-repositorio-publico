package org.example.apprrhh.pasoFlujo.application;

import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacionRepository;
import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoDTO;
import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoRequest;
import org.example.apprrhh.pasoFlujo.application.mapper.PasoFlujoMapper;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujo;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujoRepository;
import org.example.apprrhh.pasoFlujo.infrastructure.PasoFlujoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PasoFlujoServiceTest {
    @Mock PasoFlujoRepository repository;
    @Mock FlujoAprobacionRepository flujoRepository;
    @Mock PasoFlujoMapper mapper;
    PasoFlujoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PasoFlujoService(repository, flujoRepository, mapper);
    }

    @Test
    void crear_deberiaCrearPaso() {
        PasoFlujoRequest req = mock(PasoFlujoRequest.class);
        PasoFlujo entity = mock(PasoFlujo.class);
        PasoFlujoDTO dto = mock(PasoFlujoDTO.class);
        FlujoAprobacion flujo = mock(FlujoAprobacion.class);
        when(req.orden()).thenReturn(1);
        when(req.idFlujo()).thenReturn(2L);
        when(repository.existsByFlujoAndOrden(2L, 1)).thenReturn(false);
        when(flujoRepository.findById(2L)).thenReturn(Optional.of(flujo));
        when(mapper.toEntity(req)).thenReturn(entity);
        when(mapper.toDTO(any())).thenReturn(dto);
        when(repository.save(entity)).thenReturn(entity);
        PasoFlujoDTO result = service.crear(req);
        assertEquals(dto, result);
        verify(entity).setFlujoAprobacion(flujo);
        verify(repository).save(entity);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiOrdenInvalido() {
        PasoFlujoRequest req = mock(PasoFlujoRequest.class);
        when(req.orden()).thenReturn(0);
        when(req.idFlujo()).thenReturn(2L);
        assertThrows(PasoFlujoException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiFlujoNoExiste() {
        PasoFlujoRequest req = mock(PasoFlujoRequest.class);
        when(req.orden()).thenReturn(1);
        when(req.idFlujo()).thenReturn(2L);
        when(flujoRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(PasoFlujoException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiOrdenDuplicado() {
        PasoFlujoRequest req = mock(PasoFlujoRequest.class);
        when(req.orden()).thenReturn(1);
        when(req.idFlujo()).thenReturn(2L);
        when(repository.existsByFlujoAndOrden(2L, 1)).thenReturn(true);
        when(flujoRepository.findById(2L)).thenReturn(Optional.of(mock(FlujoAprobacion.class)));
        when(repository.findById(null)).thenReturn(Optional.empty());
        assertThrows(PasoFlujoException.class, () -> service.crear(req));
    }

    @Test
    void actualizar_deberiaActualizarPaso() {
        PasoFlujoRequest req = mock(PasoFlujoRequest.class);
        PasoFlujo existente = mock(PasoFlujo.class);
        PasoFlujoDTO dto = mock(PasoFlujoDTO.class);
        FlujoAprobacion flujo = mock(FlujoAprobacion.class);
        when(req.orden()).thenReturn(2);
        when(req.idFlujo()).thenReturn(3L);
        when(repository.existsByFlujoAndOrden(3L, 2)).thenReturn(false);
        when(flujoRepository.findById(3L)).thenReturn(Optional.of(flujo));
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(mapper.toDTO(existente)).thenReturn(dto);
        when(repository.save(existente)).thenReturn(existente);
        doNothing().when(mapper).updateFromRequest(req, existente);
        PasoFlujoDTO result = service.actualizar(1L, req);
        assertEquals(dto, result);
        verify(existente).setFlujoAprobacion(flujo);
        verify(repository).save(existente);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        PasoFlujoRequest req = mock(PasoFlujoRequest.class);
        when(req.orden()).thenReturn(2);
        when(req.idFlujo()).thenReturn(3L);
        when(repository.existsByFlujoAndOrden(3L, 2)).thenReturn(false);
        when(flujoRepository.findById(3L)).thenReturn(Optional.of(mock(FlujoAprobacion.class)));
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PasoFlujoException.class, () -> service.actualizar(1L, req));
    }

    @Test
    void eliminar_deberiaEliminarPaso() {
        PasoFlujo existente = mock(PasoFlujo.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PasoFlujoException.class, () -> service.eliminar(1L));
    }

    @Test
    void obtenerPorId_deberiaRetornarPaso() {
        PasoFlujo existente = mock(PasoFlujo.class);
        PasoFlujoDTO dto = mock(PasoFlujoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(mapper.toDTO(existente)).thenReturn(dto);
        assertEquals(dto, service.obtenerPorId(1L));
    }

    @Test
    void obtenerPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PasoFlujoException.class, () -> service.obtenerPorId(1L));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        PasoFlujo entity = mock(PasoFlujo.class);
        PasoFlujoDTO dto = mock(PasoFlujoDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PasoFlujo> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PasoFlujoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorFlujo_deberiaRetornarPagina() {
        PasoFlujo entity = mock(PasoFlujo.class);
        PasoFlujoDTO dto = mock(PasoFlujoDTO.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<PasoFlujo> page = new PageImpl<>(List.of(entity));
        when(repository.findByFlujo(2L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<PasoFlujoDTO> result = service.listarPorFlujo(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}

