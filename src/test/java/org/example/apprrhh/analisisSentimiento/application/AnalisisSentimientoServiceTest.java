package org.example.apprrhh.analisisSentimiento.application;

import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoRequest;
import org.example.apprrhh.analisisSentimiento.application.mapper.AnalisisSentimientoMapper;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimientoRepository;
import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;
import org.example.apprrhh.analisisSentimiento.infrastructure.AnalisisSentimientoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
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
import static org.mockito.Mockito.*;

class AnalisisSentimientoServiceTest {
    @Mock AnalisisSentimientoRepository repository;
    @Mock AnalisisSentimientoMapper mapper;
    @InjectMocks AnalisisSentimientoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearAnalisisSentimiento() {
        AnalisisSentimientoRequest req = new AnalisisSentimientoRequest(1L, OrigenSentimiento.CHATBOT,"primera prueba", 1.0);
        AnalisisSentimiento entity = mock(AnalisisSentimiento.class);
        AnalisisSentimientoDTO dto = mock(AnalisisSentimientoDTO.class);
        when(mapper.toEntity(req)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        AnalisisSentimientoDTO result = service.crear(req);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiTextoVacio() {
        AnalisisSentimientoRequest req = new AnalisisSentimientoRequest(1L, OrigenSentimiento.CHATBOT,"", 0.5);
        assertThrows(AnalisisSentimientoException.class, () -> service.crear(req));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiScoreFueraDeRango() {
        AnalisisSentimientoRequest req = new AnalisisSentimientoRequest(1L, OrigenSentimiento.CHATBOT,"probadno 1 dos 1 dos", 2.0);
        assertThrows(AnalisisSentimientoException.class, () -> service.crear(req));
    }

    @Test
    void actualizar_deberiaActualizarAnalisisSentimiento() {
        Long id = 1L;
        AnalisisSentimientoRequest req = new AnalisisSentimientoRequest(1L, OrigenSentimiento.ANONIMO,"locura por el cambio", 0.9);
        AnalisisSentimiento existente = new AnalisisSentimiento();
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);
        AnalisisSentimientoDTO dto = mock(AnalisisSentimientoDTO.class);
        when(mapper.toDTO(existente)).thenReturn(dto);
        AnalisisSentimientoDTO result = service.actualizar(id, req);
        assertEquals(dto, result);
        assertEquals("locura por el cambio", existente.getTexto());
        assertEquals(0.9, existente.getScore());
        assertEquals(OrigenSentimiento.ANONIMO, existente.getOrigen());
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        Long id = 1L;
        AnalisisSentimientoRequest req = new AnalisisSentimientoRequest(1L,  OrigenSentimiento.CHATBOT,"te pasaste la verdad", 1.3);
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(AnalisisSentimientoException.class, () -> service.actualizar(id, req));
    }

    @Test
    void eliminar_deberiaEliminarAnalisisSentimiento() {
        Long id = 1L;
        AnalisisSentimiento existente = new AnalisisSentimiento();
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        doNothing().when(repository).deleteById(id);
        service.eliminar(id);
        verify(repository).deleteById(id);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        Long id = 1L;
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(AnalisisSentimientoException.class, () -> service.eliminar(id));
    }

    @Test
    void listar_deberiaRetornarPaginaDTO() {
        Pageable pageable = PageRequest.of(0, 10);
        AnalisisSentimiento entity = mock(AnalisisSentimiento.class);
        AnalisisSentimientoDTO dto = mock(AnalisisSentimientoDTO.class);
        Page<AnalisisSentimiento> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<AnalisisSentimientoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorEmpleado_deberiaRetornarPaginaDTO() {
        Pageable pageable = PageRequest.of(0, 10);
        AnalisisSentimiento entity = mock(AnalisisSentimiento.class);
        AnalisisSentimientoDTO dto = mock(AnalisisSentimientoDTO.class);
        Page<AnalisisSentimiento> page = new PageImpl<>(List.of(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<AnalisisSentimientoDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void estadisticasPorOrigen_deberiaRetornarLista() {
        List<Object[]> lista = new java.util.ArrayList<>();
        lista.add(new Object[]{OrigenSentimiento.CHATBOT, 5L});
        when(repository.estadisticasPorOrigen()).thenReturn(lista);
        List<Object[]> result = service.estadisticasPorOrigen();
        assertEquals(lista, result);
    }

    @Test
    void tendenciaDiaria_deberiaRetornarLista() {
        List<Object[]> lista = new java.util.ArrayList<>();
        lista.add(new Object[]{"2023-10-04", 3L});
        when(repository.tendenciaDiaria()).thenReturn(lista);
        List<Object[]> result = service.tendenciaDiaria();
        assertEquals(lista, result);
    }

    @Test
    void findById_deberiaRetornarOptional() {
        AnalisisSentimiento entity = mock(AnalisisSentimiento.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        Optional<AnalisisSentimiento> result = service.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(entity, result.get());
    }

    @Test
    void obtenerPorOrigen_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        AnalisisSentimiento entity = mock(AnalisisSentimiento.class);
        Page<AnalisisSentimiento> page = new PageImpl<>(List.of(entity));
        when(repository.findByOrigen(OrigenSentimiento.CHATBOT, pageable)).thenReturn(page);
        Page<AnalisisSentimiento> result = service.obtenerPorOrigen("CHATBOT", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(entity, result.getContent().getFirst());
    }

    @Test
    void obtenerPorOrigen_deberiaLanzarExcepcionSiOrigenVacio() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(AnalisisSentimientoException.class, () -> service.obtenerPorOrigen("", pageable));
    }

    @Test
    void obtenerPorRangoFechas_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        AnalisisSentimiento entity = mock(AnalisisSentimiento.class);
        Page<AnalisisSentimiento> page = new PageImpl<>(List.of(entity));
        LocalDateTime desde = LocalDateTime.of(2025, 10, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 10, 4, 23, 59);
        when(repository.findByRangoFechas(desde, hasta, pageable)).thenReturn(page);
        Page<AnalisisSentimiento> result = service.obtenerPorRangoFechas(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(entity, result.getContent().getFirst());
    }

    @Test
    void obtenerPorRangoFechas_deberiaLanzarExcepcionSiFechasNulas() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(AnalisisSentimientoException.class, () -> service.obtenerPorRangoFechas(null, LocalDateTime.now(), pageable));
        assertThrows(AnalisisSentimientoException.class, () -> service.obtenerPorRangoFechas(LocalDateTime.now(), null, pageable));
    }

    @Test
    void obtenerPorRangoFechas_deberiaLanzarExcepcionSiHastaAntesDeDesde() {
        Pageable pageable = PageRequest.of(0, 10);
        LocalDateTime desde = LocalDateTime.of(2025, 10, 4, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 10, 1, 0, 0);
        assertThrows(AnalisisSentimientoException.class, () -> service.obtenerPorRangoFechas(desde, hasta, pageable));
    }
}
