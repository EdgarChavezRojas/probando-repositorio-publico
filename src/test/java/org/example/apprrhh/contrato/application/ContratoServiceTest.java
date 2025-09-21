package org.example.apprrhh.contrato.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.example.apprrhh.contrato.application.dto.ContratoDTO;
import org.example.apprrhh.contrato.application.dto.ContratoRequest;
import org.example.apprrhh.contrato.application.mapper.ContratoMapper;
import org.example.apprrhh.contrato.domain.Contrato;
import org.example.apprrhh.contrato.domain.ContratoRepository;
import org.example.apprrhh.contrato.domain.EstadoContrato;
import org.example.apprrhh.contrato.infrastructure.ContratoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.adapters.out.EmpleadoJpaRepository;
import org.example.apprrhh.notificacion.application.event.ContratoEstadoEvent;
import org.example.apprrhh.tipoContrato.domain.TipoContrato;
import org.example.apprrhh.tipoContrato.adapters.out.TipoContratoJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

class ContratoServiceTest {

    @Mock
    private ContratoRepository contratoRepo;
    @Mock
    private EmpleadoJpaRepository empleadoRepo;
    @Mock
    private TipoContratoJpaRepository tipoContratoRepo;
    @Mock
    private ContratoMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private ContratoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void renovar_deberiaRenovarContrato() {
        Contrato anterior = mock(Contrato.class);
        Contrato nuevo = mock(Contrato.class);
        ContratoDTO dto = mock(ContratoDTO.class);
        ContratoRequest request = mock(ContratoRequest.class);
        Empleado empleado = mock(Empleado.class);
        TipoContrato tipo = mock(TipoContrato.class);
        when(contratoRepo.findById(1L)).thenReturn(Optional.of(anterior));
        when(anterior.getEstado()).thenReturn(EstadoContrato.VIGENTE);
        when(anterior.getFechaInicio()).thenReturn(LocalDate.now().minusDays(10));
        when(request.fechaInicio()).thenReturn(LocalDate.now());
        when(mapper.toEntity(request)).thenReturn(nuevo);
        when(request.idEmpleado()).thenReturn(2L);
        when(request.idTipoContrato()).thenReturn(3L);
        when(empleadoRepo.findById(2L)).thenReturn(Optional.of(empleado));
        when(tipoContratoRepo.findById(3L)).thenReturn(Optional.of(tipo));
        when(contratoRepo.save(anterior)).thenReturn(anterior);
        when(contratoRepo.save(nuevo)).thenReturn(nuevo);
        when(mapper.toDTO(nuevo)).thenReturn(dto);
        when(nuevo.getEmpleado()).thenReturn(empleado);
        when(anterior.getEmpleado()).thenReturn(empleado);
        when(nuevo.getIdContrato()).thenReturn(2L);
        when(nuevo.getEstado()).thenReturn(EstadoContrato.VIGENTE);
        ContratoDTO result = service.renovar(1L, request);
        assertEquals(dto, result);
        verify(publisher, times(2)).publishEvent(any(ContratoEstadoEvent.class));
    }

    @Test
    void renovar_deberiaLanzarExcepcionSiNoVigente() {
        Contrato anterior = mock(Contrato.class);
        ContratoRequest request = mock(ContratoRequest.class);
        when(contratoRepo.findById(1L)).thenReturn(Optional.of(anterior));
        when(anterior.getEstado()).thenReturn(EstadoContrato.FINALIZADO);
        ContratoException ex = assertThrows(ContratoException.class, () -> service.renovar(1L, request));
        assertTrue(ex.getMessage().contains("Solo contratos VIGENTES pueden renovarse"));
    }

    @Test
    void renovar_deberiaLanzarExcepcionSiFechaInicioAntesAnterior() {
        Contrato anterior = mock(Contrato.class);
        ContratoRequest request = mock(ContratoRequest.class);
        when(contratoRepo.findById(1L)).thenReturn(Optional.of(anterior));
        when(anterior.getEstado()).thenReturn(EstadoContrato.VIGENTE);
        when(anterior.getFechaInicio()).thenReturn(LocalDate.now());
        when(request.fechaInicio()).thenReturn(LocalDate.now().minusDays(1));
        ContratoException ex = assertThrows(ContratoException.class, () -> service.renovar(1L, request));
        assertTrue(ex.getMessage().contains("La renovación no puede iniciar antes que el contrato anterior"));
    }

    @Test
    void buscarPorNombre_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Contrato contrato = mock(Contrato.class);
        ContratoDTO dto = mock(ContratoDTO.class);
        Page<Contrato> page = new PageImpl<>(List.of(contrato));
        when(contratoRepo.findByEmpleadoNombre("Juan", pageable)).thenReturn(page);
        when(mapper.toDTO(contrato)).thenReturn(dto);
        Page<ContratoDTO> result = service.buscarPorNombre("Juan", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void historialPorEmpleado_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Contrato contrato = mock(Contrato.class);
        ContratoDTO dto = mock(ContratoDTO.class);
        Page<Contrato> page = new PageImpl<>(List.of(contrato));
        when(contratoRepo.findByEmpleadoId(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(contrato)).thenReturn(dto);
        Page<ContratoDTO> result = service.historialPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void vigentes_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Contrato contrato = mock(Contrato.class);
        ContratoDTO dto = mock(ContratoDTO.class);
        Page<Contrato> page = new PageImpl<>(List.of(contrato));
        when(contratoRepo.findByEstado(EstadoContrato.VIGENTE, pageable)).thenReturn(page);
        when(mapper.toDTO(contrato)).thenReturn(dto);
        Page<ContratoDTO> result = service.vigentes(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void porVencer_deberiaRetornarPage() {
        Pageable pageable = mock(Pageable.class);
        Contrato contrato = mock(Contrato.class);
        ContratoDTO dto = mock(ContratoDTO.class);
        Page<Contrato> page = new PageImpl<>(List.of(contrato));
        when(contratoRepo.findPorVencerHasta(any(LocalDate.class), eq(pageable))).thenReturn(page);
        when(mapper.toDTO(contrato)).thenReturn(dto);
        Page<ContratoDTO> result = service.porVencer(10, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
