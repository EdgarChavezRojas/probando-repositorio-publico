package org.example.apprrhh.vacante.application;

import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.departamento.domain.DepartamentoRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.notificacion.application.event.VacanteEstadoEvent;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.puesto.domain.PuestoRepository;
import org.example.apprrhh.shared.config.PaginationProperties;
import org.example.apprrhh.vacante.application.dto.VacanteDTO;
import org.example.apprrhh.vacante.application.dto.VacanteRequest;
import org.example.apprrhh.vacante.application.mapper.VacanteMapper;
import org.example.apprrhh.vacante.domain.EstadoVacante;
import org.example.apprrhh.vacante.domain.Vacante;
import org.example.apprrhh.vacante.domain.VacanteRepository;
import org.example.apprrhh.vacante.infrastructure.VacanteException;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class VacanteServiceTest {
    @Mock
    private VacanteRepository repository;
    @Mock
    private DepartamentoRepository departamentoRepository;
    @Mock
    private PuestoRepository puestoRepository;
    @Mock
    private VacanteMapper mapper;
    @Mock
    private ApplicationEventPublisher publisher;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private PaginationProperties paginationProperties;
    @InjectMocks
    private VacanteService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(paginationProperties.getPageSizeEvents()).thenReturn(10); // Valor por defecto para evitar el NPE
    }

    @Test
    void testCrear_ok() {
        VacanteRequest request = mock(VacanteRequest.class);
        when(request.idDepartamento()).thenReturn(1L);
        when(request.idPuesto()).thenReturn(2L);
        when(request.titulo()).thenReturn("Vacante A");
        when(request.estado()).thenReturn("ABIERTA");
        Departamento departamento = mock(Departamento.class);
        Puesto puesto = mock(Puesto.class);
        Vacante vacante = mock(Vacante.class);
        Vacante saved = mock(Vacante.class);
        VacanteDTO dto = mock(VacanteDTO.class);
        when(departamentoRepository.findById(1L)).thenReturn(Optional.of(departamento));
        when(puestoRepository.findById(2L)).thenReturn(Optional.of(puesto));
        when(mapper.toEntity(request)).thenReturn(vacante);
        when(repository.save(vacante)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        Empleado empleado = mock(Empleado.class);
        when(empleado.getIdEmpleado()).thenReturn(10L);
        when(empleadoRepository.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(empleado)));
        when(saved.getIdVacante()).thenReturn(100L);
        when(saved.getEstado()).thenReturn(EstadoVacante.ABIERTA);
        when(saved.getTitulo()).thenReturn("Vacante A");
        VacanteDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(vacante).setDepartamento(departamento);
        verify(vacante).setPuesto(puesto);
        verify(publisher).publishEvent(any(VacanteEstadoEvent.class));
    }

    @Test
    void testCrear_departamentoNoExiste() {
        VacanteRequest request = mock(VacanteRequest.class);
        when(request.idDepartamento()).thenReturn(1L);
        when(departamentoRepository.findById(1L)).thenReturn(Optional.empty());
        when(request.idPuesto()).thenReturn(2L);
        when(request.titulo()).thenReturn("Vacante A");
        when(request.estado()).thenReturn("ABIERTA");
        assertThrows(VacanteException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_puestoNoExiste() {
        VacanteRequest request = mock(VacanteRequest.class);
        when(request.idDepartamento()).thenReturn(1L);
        when(request.idPuesto()).thenReturn(2L);
        when(departamentoRepository.findById(1L)).thenReturn(Optional.of(mock(Departamento.class)));
        when(puestoRepository.findById(2L)).thenReturn(Optional.empty());
        when(request.titulo()).thenReturn("Vacante A");
        when(request.estado()).thenReturn("ABIERTA");
        assertThrows(VacanteException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_tituloVacio() {
        VacanteRequest request = mock(VacanteRequest.class);
        when(request.titulo()).thenReturn("");
        when(request.estado()).thenReturn("ABIERTA");
        assertThrows(VacanteException.class, () -> service.crear(request));
    }

    @Test
    void testObtener_ok() {
        Vacante entity = mock(Vacante.class);
        VacanteDTO dto = mock(VacanteDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        VacanteDTO result = service.obtener(1L);
        assertEquals(dto, result);
    }

    @Test
    void testObtener_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(VacanteException.class, () -> service.obtener(1L));
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        Vacante entity = mock(Vacante.class);
        VacanteDTO dto = mock(VacanteDTO.class);
        Page<Vacante> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<VacanteDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testActualizar_ok() {
        VacanteRequest request = mock(VacanteRequest.class);
        when(request.idDepartamento()).thenReturn(1L);
        when(request.idPuesto()).thenReturn(2L);
        when(request.titulo()).thenReturn("Vacante B");
        when(request.descripcion()).thenReturn("desc");
        when(request.estado()).thenReturn("CERRADA");
        Vacante vacante = mock(Vacante.class);
        Departamento departamento = mock(Departamento.class);
        Puesto puesto = mock(Puesto.class);
        Vacante saved = mock(Vacante.class);
        VacanteDTO dto = mock(VacanteDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(vacante));
        when(departamentoRepository.findById(1L)).thenReturn(Optional.of(departamento));
        when(puestoRepository.findById(2L)).thenReturn(Optional.of(puesto));
        when(vacante.getEstado()).thenReturn(EstadoVacante.ABIERTA).thenReturn(EstadoVacante.CERRADA);
        when(repository.save(vacante)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        Empleado empleado = mock(Empleado.class);
        when(empleado.getIdEmpleado()).thenReturn(10L);
        when(empleadoRepository.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(empleado)));
        when(saved.getIdVacante()).thenReturn(100L);
        when(saved.getEstado()).thenReturn(EstadoVacante.CERRADA);
        when(saved.getTitulo()).thenReturn("Vacante B");
        VacanteDTO result = service.actualizar(1L, request);
        assertEquals(dto, result);
        verify(vacante).setTitulo("Vacante B");
        verify(vacante).setDescripcion("desc");
        verify(vacante).setEstado(EstadoVacante.CERRADA);
        verify(vacante).setDepartamento(departamento);
        verify(vacante).setPuesto(puesto);
        verify(publisher).publishEvent(any(VacanteEstadoEvent.class));
    }

    @Test
    void testActualizar_noExiste() {
        VacanteRequest request = mock(VacanteRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        when(request.idDepartamento()).thenReturn(1L);
        when(request.idPuesto()).thenReturn(2L);
        when(request.titulo()).thenReturn("Vacante B");
        when(request.estado()).thenReturn("ABIERTA");
        assertThrows(VacanteException.class, () -> service.actualizar(1L, request));
    }

    @Test
    void testEliminar_ok() {
        Vacante entity = mock(Vacante.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testEliminar_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(VacanteException.class, () -> service.eliminar(1L));
    }

    @Test
    void testBuscarPorEstado_ok() {
        Pageable pageable = mock(Pageable.class);
        Vacante entity = mock(Vacante.class);
        VacanteDTO dto = mock(VacanteDTO.class);
        Page<Vacante> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEstado(eq(EstadoVacante.ABIERTA), eq(pageable))).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<VacanteDTO> result = service.buscarPorEstado("ABIERTA", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testBuscarPorEstado_invalido() {
        Pageable pageable = mock(Pageable.class);
        assertThrows(VacanteException.class, () -> service.buscarPorEstado("NO_EXISTE", pageable));
    }

    @Test
    void testBuscarPorTitulo_ok() {
        Pageable pageable = mock(Pageable.class);
        Vacante entity = mock(Vacante.class);
        VacanteDTO dto = mock(VacanteDTO.class);
        Page<Vacante> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByTituloContainingIgnoreCase(eq("Vacante"), eq(pageable))).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<VacanteDTO> result = service.buscarPorTitulo("Vacante", pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testBuscarPorTitulo_vacio() {
        Pageable pageable = mock(Pageable.class);
        assertThrows(VacanteException.class, () -> service.buscarPorTitulo("", pageable));
    }

    @Test
    void testCerrarVacante_ok() {
        Vacante vacante = mock(Vacante.class);
        Vacante saved = mock(Vacante.class);
        VacanteDTO dto = mock(VacanteDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(vacante));
        when(vacante.getEstado()).thenReturn(EstadoVacante.ABIERTA).thenReturn(EstadoVacante.CERRADA);
        when(repository.save(vacante)).thenReturn(saved);
        when(saved.getIdVacante()).thenReturn(100L);
        when(saved.getEstado()).thenReturn(EstadoVacante.CERRADA);
        when(saved.getTitulo()).thenReturn("Vacante C");
        when(mapper.toDTO(saved)).thenReturn(dto);
        Empleado empleado = mock(Empleado.class);
        when(empleado.getIdEmpleado()).thenReturn(10L);
        when(empleadoRepository.findByEstado(eq(EstadoEmpleado.VIGENTE), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(empleado)));
        VacanteDTO result = service.cerrarVacante(1L);
        assertEquals(dto, result);
        verify(vacante).setEstado(EstadoVacante.CERRADA);
        verify(publisher).publishEvent(any(VacanteEstadoEvent.class));
    }

    @Test
    void testCerrarVacante_yaCerrada() {
        Vacante vacante = mock(Vacante.class);
        when(repository.findById(1L)).thenReturn(Optional.of(vacante));
        when(vacante.getEstado()).thenReturn(EstadoVacante.CERRADA);
        assertThrows(VacanteException.class, () -> service.cerrarVacante(1L));
    }

    @Test
    void testCerrarVacante_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(VacanteException.class, () -> service.cerrarVacante(1L));
    }
}
