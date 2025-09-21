package org.example.apprrhh.evaluacionDesempeno.application;

import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoRequest;
import org.example.apprrhh.evaluacionDesempeno.application.mapper.EvaluacionDesempenoMapper;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempeno;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempenoRepository;
import org.example.apprrhh.evaluacionDesempeno.infrastructure.EvaluacionDesempenoException;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.domain.CanalNotificacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EvaluacionDesempenoServiceTest {
    @Mock
    private EvaluacionDesempenoRepository repository;
    @Mock
    private EvaluacionDesempenoMapper mapper;
    @Mock
    private NotificacionService notificacionService;
    @InjectMocks
    private EvaluacionDesempenoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new EvaluacionDesempenoService(repository, mapper, notificacionService);
    }

    @Test
    void crear_deberiaGuardarYNotificar() {
        EvaluacionDesempenoRequest request = mock(EvaluacionDesempenoRequest.class);
        when(request.periodo()).thenReturn("2025");
        Empleado empleado = mock(Empleado.class);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(empleado.getNroDoc()).thenReturn("12345678");
        EvaluacionDesempeno entity = EvaluacionDesempeno.builder()
                .empleado(empleado)
                .periodo("2025")
                .puntajeTotal(80.0)
                .comentarios("Buen desempeño")
                .build();
        EvaluacionDesempenoDTO dto = mock(EvaluacionDesempenoDTO.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        EvaluacionDesempenoDTO result = service.crear(request);
        verify(repository).save(entity);
        verify(notificacionService).enviar(any(EnviarNotificacionRequest.class));
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaActualizarSiExiste() {
        Long id = 1L;
        EvaluacionDesempenoRequest request = mock(EvaluacionDesempenoRequest.class);
        EvaluacionDesempeno existente = mock(EvaluacionDesempeno.class);
        EvaluacionDesempenoDTO dto = mock(EvaluacionDesempenoDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        when(request.periodo()).thenReturn("2025");
        EvaluacionDesempenoDTO result = service.actualizar(id, request);
        verify(mapper).updateFromRequest(request, existente);
        verify(repository).save(existente);
        assertEquals(dto, result);
    }

    @Test
    void actualizar_deberiaLanzarExcepcionSiNoExiste() {
        Long id = 1L;
        EvaluacionDesempenoRequest request = mock(EvaluacionDesempenoRequest.class);
        when(request.periodo()).thenReturn("2025");
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EvaluacionDesempenoException.class, () -> service.actualizar(id, request));
    }

    @Test
    void eliminar_deberiaEliminarSiExiste() {
        Long id = 1L;
        EvaluacionDesempeno existente = mock(EvaluacionDesempeno.class);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        service.eliminar(id);
        verify(repository).deleteById(id);
    }

    @Test
    void eliminar_deberiaLanzarExcepcionSiNoExiste() {
        Long id = 1L;
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EvaluacionDesempenoException.class, () -> service.eliminar(id));
    }

    @Test
    void listar_deberiaRetornarPagina() {
        Pageable pageable = PageRequest.of(0, 10);
        EvaluacionDesempeno entity = mock(EvaluacionDesempeno.class);
        EvaluacionDesempenoDTO dto = mock(EvaluacionDesempenoDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<EvaluacionDesempenoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findById_deberiaRetornarDTO() {
        Long id = 1L;
        EvaluacionDesempeno entity = mock(EvaluacionDesempeno.class);
        EvaluacionDesempenoDTO dto = mock(EvaluacionDesempenoDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Optional<EvaluacionDesempenoDTO> result = service.findById(id);
        assertTrue(result.isPresent());
        assertEquals(dto, result.get());
    }

    @Test
    void exportarConsolidadoPdf_deberiaRetornarBytes() {
        ConsolidadoEvaluacionDTO consolidado = mock(ConsolidadoEvaluacionDTO.class);
        when(consolidado.nroDoc()).thenReturn("123");
        when(consolidado.promedioPuntaje()).thenReturn(80.0);
        when(consolidado.totalEvaluaciones()).thenReturn(2L);
        when(consolidado.ultimoComentario()).thenReturn("Buen trabajo");
        when(repository.obtenerConsolidado()).thenReturn(List.of(consolidado));
        byte[] pdf = service.exportarConsolidadoPdf();
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }
}
