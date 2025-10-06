package org.example.apprrhh;

import org.example.apprrhh.anticipoSueldo.application.AnticipoSueldoService;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoRequest;
import org.example.apprrhh.anticipoSueldo.application.mapper.AnticipoSueldoMapper;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldo;
import org.example.apprrhh.anticipoSueldo.domain.AnticipoSueldoRepository;
import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;
import org.example.apprrhh.anticipoSueldo.infrastructure.AnticipoSueldoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.event.AnticipoEstadoEvent;
import org.example.apprrhh.puesto.domain.Puesto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnticipoSueldoServiceTest {

    @Mock
    private AnticipoSueldoRepository repository;

    @Mock
    private AnticipoSueldoMapper mapper;

    @Mock
    private EmpleadoRepository empleadoRepository;

    @Mock
    private ApplicationEventPublisher publisher;

    @InjectMocks
    private AnticipoSueldoService service;

    @Test
    void crearShouldThrowExceptionWhenEmpleadoDoesNotExist() {
        AnticipoSueldoRequest request = new AnticipoSueldoRequest(1L, BigDecimal.valueOf(1000), "Observación");
        when(empleadoRepository.findById(request.idEmpleado())).thenReturn(Optional.empty());

        assertThrows(AnticipoSueldoException.class, () -> service.crear(request));
    }

    @Test
    void crearShouldThrowExceptionWhenAnticipoExceeds50PercentOfSalary() {
        Empleado empleado = new Empleado();
        empleado.setIdEmpleado(1L);
        Puesto puesto = new Puesto();
        puesto.setTitulo("Developer");
        puesto.setSalarioBase(2000.0);
        empleado.setPuesto(puesto);
        AnticipoSueldoRequest request = new AnticipoSueldoRequest(1L, BigDecimal.valueOf(1500), "Observación");

        when(empleadoRepository.findById(request.idEmpleado())).thenReturn(Optional.of(empleado));
        when(repository.existsByEmpleado_IdEmpleadoAndEstadoAprobacionIn(anyLong(), anyList())).thenReturn(false);

        assertThrows(AnticipoSueldoException.class, () -> service.crear(request));
    }

    @Test
    void crearShouldPublishEventWhenAnticipoIsCreated() {
        Empleado empleado = new Empleado();
        empleado.setIdEmpleado(1L);
        Puesto puesto = new Puesto();
        puesto.setTitulo("Developer");
        puesto.setSalarioBase(2000.0);
        empleado.setPuesto(puesto);
        AnticipoSueldoRequest request = new AnticipoSueldoRequest(1L, BigDecimal.valueOf(500), "Observación");
        AnticipoSueldo anticipo = new AnticipoSueldo();
        anticipo.setEmpleado(empleado);

        when(empleadoRepository.findById(request.idEmpleado())).thenReturn(Optional.of(empleado));
        when(repository.existsByEmpleado_IdEmpleadoAndEstadoAprobacionIn(anyLong(), anyList())).thenReturn(false);
        when(mapper.toEntity(any(AnticipoSueldoRequest.class))).thenReturn(anticipo);
        when(repository.save(any(AnticipoSueldo.class))).thenReturn(anticipo);

        service.crear(request);

        verify(publisher).publishEvent(any(AnticipoEstadoEvent.class));
    }

    @Test
    void actualizarEstadoShouldThrowExceptionWhenAnticipoDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AnticipoSueldoException.class, () -> service.actualizarEstado(1L, EstadoAnticipo.APROBADO));
    }

    @Test
    void actualizarEstadoShouldUpdateEstadoAndPublishEvent() {
        AnticipoSueldo anticipo = new AnticipoSueldo();
        Empleado empleado = new Empleado();
        empleado.setIdEmpleado(1L);
        anticipo.setEmpleado(empleado);

        when(repository.findById(1L)).thenReturn(Optional.of(anticipo));
        when(repository.save(any(AnticipoSueldo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.actualizarEstado(1L, EstadoAnticipo.PAGADO);

        assertEquals(EstadoAnticipo.PAGADO, anticipo.getEstadoAprobacion());
        verify(publisher).publishEvent(any(AnticipoEstadoEvent.class));
    }

    @Test
    void listarPorEmpleadoShouldReturnPagedResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<AnticipoSueldo> page = new PageImpl<>(List.of(new AnticipoSueldo()));
        when(repository.findByEmpleado(1L, pageable)).thenReturn((org.springframework.data.domain.Page<AnticipoSueldo>) page);

        service.listarPorEmpleado(1L, pageable);

        verify(repository).findByEmpleado(1L, pageable);
    }
}
