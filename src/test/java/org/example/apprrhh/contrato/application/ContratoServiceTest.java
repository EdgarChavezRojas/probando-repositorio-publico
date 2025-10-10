package org.example.apprrhh.contrato.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.example.apprrhh.contrato.application.dto.ContratoDTO;
import org.example.apprrhh.contrato.application.dto.ContratoRequest;
import org.example.apprrhh.contrato.application.mapper.ContratoMapper;
import org.example.apprrhh.contrato.domain.Contrato;
import org.example.apprrhh.contrato.domain.ContratoRepository;
import org.example.apprrhh.contrato.domain.EstadoContrato;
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
        // Crear mocks
        Contrato anterior = mock(Contrato.class);
        ContratoDTO dto = mock(ContratoDTO.class);
        ContratoRequest request = mock(ContratoRequest.class);
        Empleado empleado = mock(Empleado.class);
        TipoContrato tipo = mock(TipoContrato.class);

        // Mock del contrato anterior
        when(contratoRepo.findById(1L)).thenReturn(Optional.of(anterior));
        when(anterior.getEstado()).thenReturn(EstadoContrato.VIGENTE);
        when(anterior.getFechaInicio()).thenReturn(LocalDate.now().minusDays(10));
        when(anterior.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(2L);

        // Mock del request
        when(request.fechaInicio()).thenReturn(LocalDate.now());
        when(request.fechaFin()).thenReturn(LocalDate.now().plusYears(1));
        when(request.salario()).thenReturn(BigDecimal.valueOf(1000.0));
        when(request.idEmpleado()).thenReturn(2L);
        when(request.idTipoContrato()).thenReturn(3L);
        when(request.pdfContrato()).thenReturn("path/to/pdf");

        // Mock de las entidades relacionadas
        when(empleadoRepo.findById(2L)).thenReturn(Optional.of(empleado));
        when(tipoContratoRepo.findById(3L)).thenReturn(Optional.of(tipo));

        // Mock para las validaciones de solapamiento
        Page<Contrato> emptyPage = new PageImpl<>(List.of());
        when(contratoRepo.findByEmpleadoId(eq(2L), any(Pageable.class))).thenReturn(emptyPage);

        // Mock del save que retorna el mismo objeto que se pasa
        when(contratoRepo.save(any(Contrato.class))).thenAnswer(invocation -> {
            return invocation.<Contrato>getArgument(0); // Simplemente retornar el mismo objeto
        });

        // Mock del mapper para el DTO final
        when(mapper.toDTO(any(Contrato.class))).thenReturn(dto);

        // Ejecutar el método
        ContratoDTO result = service.renovar(1L, request);

        // Verificaciones
        assertNotNull(result);
        assertEquals(dto, result);

        // Verificar que se guardó dos veces (anterior y nuevo)
        verify(contratoRepo, times(2)).save(any(Contrato.class));

        // Verificar que se publicaron dos eventos
        verify(publisher, times(2)).publishEvent(any(ContratoEstadoEvent.class));

        // Verificar que se cambió el estado del anterior
        verify(anterior).setEstado(EstadoContrato.FINALIZADO);
        verify(anterior).setFechaFin(any(LocalDate.class));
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
        // Asegurar que el mock retorne la página correctamente
        when(contratoRepo.findByEmpleadoId(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(contrato)).thenReturn(dto);
        Page<ContratoDTO> result = service.historialPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
        verify(contratoRepo).findByEmpleadoId(1L, pageable);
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
