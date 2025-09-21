package org.example.apprrhh.entrevista.application;

import org.example.apprrhh.entrevista.application.dto.EntrevistaDTO;
import org.example.apprrhh.entrevista.application.dto.EntrevistaRequest;
import org.example.apprrhh.entrevista.application.mapper.EntrevistaMapper;
import org.example.apprrhh.entrevista.domain.Entrevista;
import org.example.apprrhh.entrevista.domain.EntrevistaRepository;
import org.example.apprrhh.entrevista.infrastructure.EntrevistaException;
import org.example.apprrhh.procesoSeleccion.domain.EstadoProceso;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccion;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrevistaServiceTest {
    @Mock
    private EntrevistaRepository repository;
    @Mock
    private ProcesoSeleccionRepository procesoRepository;
    @Mock
    private EntrevistaMapper mapper;
    @InjectMocks
    private EntrevistaService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crear_deberiaCrearEntrevista() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        Entrevista entity = mock(Entrevista.class);
        Entrevista saved = mock(Entrevista.class);
        EntrevistaDTO dto = mock(EntrevistaDTO.class);
        when(req.fecha()).thenReturn(LocalDateTime.now().plusDays(1));
        when(req.puntaje()).thenReturn(80);
        when(req.idProceso()).thenReturn(1L);
        when(procesoRepository.findById(1L)).thenReturn(Optional.of(proceso));
        when(proceso.getEstado()).thenReturn(EstadoProceso.ENTREVISTAS);
        when(mapper.toEntity(req)).thenReturn(entity);
        doNothing().when(entity).setProceso(proceso);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        EntrevistaDTO result = service.crear(req);
        assertEquals(dto, result);
    }

    @Test
    void crear_deberiaLanzarExcepcionSiFechaPasada() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        when(req.fecha()).thenReturn(LocalDateTime.now().minusDays(1));
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("no puede estar en el pasado"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiPuntajeInvalido() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        when(req.fecha()).thenReturn(LocalDateTime.now().plusDays(1));
        when(req.puntaje()).thenReturn(120);
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("puntaje debe estar entre 0 y 100"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiProcesoNoExiste() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        when(req.fecha()).thenReturn(LocalDateTime.now().plusDays(1));
        when(req.puntaje()).thenReturn(80);
        when(req.idProceso()).thenReturn(1L);
        when(procesoRepository.findById(1L)).thenReturn(Optional.empty());
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("Proceso no encontrado"));
    }

    @Test
    void crear_deberiaLanzarExcepcionSiProcesoCerradoODescartado() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        when(req.fecha()).thenReturn(LocalDateTime.now().plusDays(1));
        when(req.puntaje()).thenReturn(80);
        when(req.idProceso()).thenReturn(1L);
        when(procesoRepository.findById(1L)).thenReturn(Optional.of(proceso));
        when(proceso.getEstado()).thenReturn(EstadoProceso.CERRADO);
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.crear(req));
        assertTrue(ex.getMessage().contains("No se pueden agendar entrevistas"));
    }

    @Test
    void actualizar_deberiaActualizarEntrevista() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        Entrevista existente = mock(Entrevista.class);
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        Entrevista saved = mock(Entrevista.class);
        EntrevistaDTO dto = mock(EntrevistaDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(req.fecha()).thenReturn(LocalDateTime.now().plusDays(2));
        when(req.puntaje()).thenReturn(90);
        when(req.idProceso()).thenReturn(1L);
        when(existente.getProceso()).thenReturn(proceso);
        when(proceso.getIdProceso()).thenReturn(1L);
        when(proceso.getEstado()).thenReturn(EstadoProceso.EN_REVISION);
        doNothing().when(existente).setFecha(any());
        doNothing().when(existente).setEntrevistador(any());
        doNothing().when(existente).setPuntaje(any());
        doNothing().when(existente).setComentarios(any());
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(procesoRepository.findById(1L)).thenReturn(Optional.of(proceso));
        EntrevistaDTO result = service.actualizar(1L, req);
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.actualizar(1L, req));
        assertTrue(ex.getMessage().contains("Entrevista no encontrada"));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiPuntajeInvalido() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        Entrevista existente = mock(Entrevista.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(req.puntaje()).thenReturn(-5);
        when(req.fecha()).thenReturn(LocalDateTime.now().plusDays(1));
        when(existente.getFecha()).thenReturn(LocalDateTime.now().plusDays(1));
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.actualizar(1L, req));
        assertTrue(ex.getMessage().contains("puntaje debe estar entre 0 y 100"));
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiReprogramaAPasado() {
        EntrevistaRequest req = mock(EntrevistaRequest.class);
        Entrevista existente = mock(Entrevista.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(req.fecha()).thenReturn(LocalDateTime.now().minusDays(1));
        when(existente.getFecha()).thenReturn(LocalDateTime.now().plusDays(1));
        when(req.puntaje()).thenReturn(50);
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.actualizar(1L, req));
        assertTrue(ex.getMessage().contains("reprogramar la entrevista a una fecha pasada"));
    }

    @Test
    void obtener_deberiaRetornarDTO() {
        Entrevista entity = mock(Entrevista.class);
        EntrevistaDTO dto = mock(EntrevistaDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        EntrevistaDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void obtener_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        EntrevistaException ex = assertThrows(EntrevistaException.class, () -> service.obtener(1L));
        assertTrue(ex.getMessage().contains("Entrevista no encontrada"));
    }

    @Test
    void eliminar_deberiaEliminarEntrevista() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }


    @Test
    void listar_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Entrevista entity = mock(Entrevista.class);
        EntrevistaDTO dto = mock(EntrevistaDTO.class);
        Page<Entrevista> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EntrevistaDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void listarPorProceso_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Entrevista entity = mock(Entrevista.class);
        EntrevistaDTO dto = mock(EntrevistaDTO.class);
        Page<Entrevista> page = new PageImpl<>(List.of(entity));
        when(repository.findByProcesoId(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EntrevistaDTO> result = service.listarPorProceso(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
