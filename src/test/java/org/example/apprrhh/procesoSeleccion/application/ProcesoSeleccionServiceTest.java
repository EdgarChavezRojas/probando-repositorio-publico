package org.example.apprrhh.procesoSeleccion.application;

import org.example.apprrhh.candidato.domain.Candidato;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.notificacion.application.event.ProcesoSeleccionEstadoEvent;
import org.example.apprrhh.procesoSeleccion.application.dto.EstadoRequest;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionDTO;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionRequest;
import org.example.apprrhh.procesoSeleccion.application.mapper.ProcesoSeleccionMapper;
import org.example.apprrhh.procesoSeleccion.domain.EstadoProceso;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccion;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccionRepository;
import org.example.apprrhh.procesoSeleccion.infrastructure.ProcesoSeleccionException;
import org.example.apprrhh.shared.config.PaginationProperties;
import org.example.apprrhh.vacante.domain.Vacante;
import org.example.apprrhh.vacante.domain.VacanteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ProcesoSeleccionServiceTest {
    @Mock
    private ProcesoSeleccionRepository repository;
    @Mock
    private VacanteRepository vacanteRepository;
    @Mock
    private CandidatoRepository candidatoRepository;
    @Mock
    private ProcesoSeleccionMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private PaginationProperties paginationProperties;
    @InjectMocks
    private ProcesoSeleccionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(paginationProperties.getPageSizeEvents()).thenReturn(10);
    }

    @Test
    void testCrear_ok() {
        ProcesoSeleccionRequest request = mock(ProcesoSeleccionRequest.class);
        Vacante vacante = mock(Vacante.class);
        Candidato candidato = mock(Candidato.class);
        ProcesoSeleccion entity = mock(ProcesoSeleccion.class);
        ProcesoSeleccion saved = mock(ProcesoSeleccion.class);
        ProcesoSeleccionDTO dto = mock(ProcesoSeleccionDTO.class);
        Empleado empleado = mock(Empleado.class);
        when(request.idVacante()).thenReturn(1L);
        when(request.idCandidato()).thenReturn(2L);
        when(request.estado()).thenReturn(String.valueOf(EstadoProceso.EN_REVISION));
        when(vacanteRepository.findById(1L)).thenReturn(Optional.of(vacante));
        when(candidatoRepository.findById(2L)).thenReturn(Optional.of(candidato));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(entity.getEstado()).thenReturn(EstadoProceso.EN_REVISION);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(saved.getIdProceso()).thenReturn(10L);
        when(saved.getEstado()).thenReturn(EstadoProceso.EN_REVISION);
        when(empleadoRepository.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class)))
            .thenReturn(new PageImpl<>(Collections.singletonList(empleado)));
        when(empleado.getIdEmpleado()).thenReturn(100L);
        ProcesoSeleccionDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(ProcesoSeleccionEstadoEvent.class));
    }

    @Test
    void testCrear_vacanteNoEncontrada() {
        ProcesoSeleccionRequest request = mock(ProcesoSeleccionRequest.class);
        when(request.idVacante()).thenReturn(1L);
        when(vacanteRepository.findById(1L)).thenReturn(Optional.empty());
        when(request.idCandidato()).thenReturn(2L);
        assertThrows(ProcesoSeleccionException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_candidatoNoEncontrado() {
        ProcesoSeleccionRequest request = mock(ProcesoSeleccionRequest.class);
        Vacante vacante = mock(Vacante.class);
        when(request.idVacante()).thenReturn(1L);
        when(vacanteRepository.findById(1L)).thenReturn(Optional.of(vacante));
        when(request.idCandidato()).thenReturn(2L);
        when(candidatoRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ProcesoSeleccionException.class, () -> service.crear(request));
    }

    @Test
    void testActualizar_ok() {
        Long id = 1L;
        ProcesoSeleccionRequest request = mock(ProcesoSeleccionRequest.class);
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        Vacante vacante = mock(Vacante.class);
        Candidato candidato = mock(Candidato.class);
        ProcesoSeleccion saved = mock(ProcesoSeleccion.class);
        ProcesoSeleccionDTO dto = mock(ProcesoSeleccionDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(proceso));
        when(proceso.getEstado()).thenReturn(EstadoProceso.EN_REVISION);
        when(request.idVacante()).thenReturn(1L);
        when(request.estado()).thenReturn(String.valueOf(EstadoProceso.EN_REVISION));
        when(vacanteRepository.findById(1L)).thenReturn(Optional.of(vacante));
        when(request.idCandidato()).thenReturn(2L);
        when(candidatoRepository.findById(2L)).thenReturn(Optional.of(candidato));
        when(repository.save(proceso)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        ProcesoSeleccionDTO result = service.actualizar(id, request);
        assertEquals(dto, result);
    }

    @Test
    void testActualizar_noExiste() {
        Long id = 1L;
        ProcesoSeleccionRequest request = mock(ProcesoSeleccionRequest.class);
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ProcesoSeleccionException.class, () -> service.actualizar(id, request));
    }

    @Test
    void testObtener_ok() {
        Long id = 1L;
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        ProcesoSeleccionDTO dto = mock(ProcesoSeleccionDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(proceso));
        when(mapper.toDTO(proceso)).thenReturn(dto);
        ProcesoSeleccionDTO result = service.obtener(id);
        assertEquals(dto, result);
    }

    @Test
    void testObtener_noExiste() {
        Long id = 1L;
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ProcesoSeleccionException.class, () -> service.obtener(id));
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        ProcesoSeleccion entity = mock(ProcesoSeleccion.class);
        ProcesoSeleccionDTO dto = mock(ProcesoSeleccionDTO.class);
        Page<ProcesoSeleccion> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<ProcesoSeleccionDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testEliminar_ok() {
        Long id = 1L;
        ProcesoSeleccion entity = mock(ProcesoSeleccion.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(id);
        service.eliminar(id);
        verify(repository).deleteById(id);
    }

    @Test
    void testEliminar_noExiste() {
        Long id = 1L;
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ProcesoSeleccionException.class, () -> service.eliminar(id));
    }

    @Test
    void testCambiarEstado_ok() {
        Long id = 1L;
        EstadoRequest request = mock(EstadoRequest.class);
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        ProcesoSeleccion saved = mock(ProcesoSeleccion.class);
        ProcesoSeleccionDTO dto = mock(ProcesoSeleccionDTO.class);
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(id)).thenReturn(Optional.of(proceso));
        when(proceso.getEstado()).thenReturn(EstadoProceso.EN_REVISION);
        when(request.nuevoEstado()).thenReturn("ENTREVISTAS");
        when(repository.save(proceso)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(saved.getIdProceso()).thenReturn(10L);
        when(saved.getEstado()).thenReturn(EstadoProceso.ENTREVISTAS);
        when(empleadoRepository.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class)))
            .thenReturn(new PageImpl<>(Collections.singletonList(empleado)));
        when(empleado.getIdEmpleado()).thenReturn(100L);
        ProcesoSeleccionDTO result = service.cambiarEstado(id, request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(ProcesoSeleccionEstadoEvent.class));
    }

    @Test
    void testCambiarEstado_noExiste() {
        Long id = 1L;
        EstadoRequest request = mock(EstadoRequest.class);
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ProcesoSeleccionException.class, () -> service.cambiarEstado(id, request));
    }

    @Test
    void testCambiarEstado_finalizado() {
        Long id = 1L;
        EstadoRequest request = mock(EstadoRequest.class);
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        when(repository.findById(id)).thenReturn(Optional.of(proceso));
        when(proceso.getEstado()).thenReturn(EstadoProceso.DESCARTADO);
        assertThrows(ProcesoSeleccionException.class, () -> service.cambiarEstado(id, request));
    }

    @Test
    void testCambiarEstado_transicionInvalida() {
        Long id = 1L;
        EstadoRequest request = mock(EstadoRequest.class);
        ProcesoSeleccion proceso = mock(ProcesoSeleccion.class);
        when(repository.findById(id)).thenReturn(Optional.of(proceso));
        when(proceso.getEstado()).thenReturn(EstadoProceso.EN_REVISION);
        when(request.nuevoEstado()).thenReturn("OFERTA");
        assertThrows(ProcesoSeleccionException.class, () -> service.cambiarEstado(id, request));
    }
}
