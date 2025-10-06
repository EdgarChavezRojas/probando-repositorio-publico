package org.example.apprrhh.salidaEmpleado.application;

import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.auth.domain.UsuarioRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoRequest;
import org.example.apprrhh.salidaEmpleado.application.mapper.SalidaEmpleadoMapper;
import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleado;
import org.example.apprrhh.salidaEmpleado.domain.SalidaEmpleadoRepository;
import org.example.apprrhh.salidaEmpleado.infrastructure.SalidaEmpleadoException;
import org.example.apprrhh.tipoSalida.domain.TipoSalida;
import org.example.apprrhh.tipoSalida.domain.TipoSalidaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SalidaEmpleadoServiceTest {
    @Mock
    private SalidaEmpleadoRepository repository;
    @Mock
    private SalidaEmpleadoMapper mapper;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private TipoSalidaRepository tipoSalidaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private NotificacionService notificacionService;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private SalidaEmpleadoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrear_ok() {
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(8,0));
        when(request.horaFin()).thenReturn(LocalTime.of(10,0));
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        SalidaEmpleado saved = mock(SalidaEmpleado.class);
        SalidaEmpleadoDTO dto = mock(SalidaEmpleadoDTO.class);
        Empleado empleado = mock(Empleado.class);
        TipoSalida tipoSalida = mock(TipoSalida.class);
        Usuario usuario = mock(Usuario.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(tipoSalidaRepository.findById(2L)).thenReturn(Optional.of(tipoSalida));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        SalidaEmpleadoDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
        verify(entity).setTipoSalida(tipoSalida);
        verify(entity).setAutorizadoPor(usuario);
    }

    @Test
    void testCrear_empleadoNoExiste() {
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(8,0));
        when(request.horaFin()).thenReturn(LocalTime.of(10,0));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        when(tipoSalidaRepository.findById(2L)).thenReturn(Optional.of(mock(TipoSalida.class)));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(mock(Usuario.class)));
        assertThrows(SalidaEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_tipoSalidaNoExiste() {
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(8,0));
        when(request.horaFin()).thenReturn(LocalTime.of(10,0));
        // Asegurar que mapper.toEntity(request) no devuelva null
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(mock(Empleado.class)));
        when(tipoSalidaRepository.findById(2L)).thenReturn(Optional.empty());
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(mock(Usuario.class)));
        assertThrows(SalidaEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_usuarioNoExiste() {
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(8,0));
        when(request.horaFin()).thenReturn(LocalTime.of(10,0));
        // Asegurar que mapper.toEntity(request) no devuelva null
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(mock(Empleado.class)));
        when(tipoSalidaRepository.findById(2L)).thenReturn(Optional.of(mock(TipoSalida.class)));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.empty());
        assertThrows(SalidaEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_horaFinAntesDeInicio() {
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(10,0));
        when(request.horaFin()).thenReturn(LocalTime.of(8,0));
        assertThrows(SalidaEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_duracionMayor8Horas() {
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(8,0));
        when(request.horaFin()).thenReturn(LocalTime.of(17,0));
        assertThrows(SalidaEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void testCrear_solapamiento() {
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(8,0));
        when(request.horaFin()).thenReturn(LocalTime.of(10,0));
        when(repository.contarSolapamientos(anyLong(), any(), any(), any(), any())).thenReturn(1L);
        assertThrows(SalidaEmpleadoException.class, () -> service.crear(request));
    }

    @Test
    void testActualizar_ok() {
        Long id = 1L;
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idTipoSalida()).thenReturn(2L);
        when(request.autorizadoPor()).thenReturn(3L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaInicio()).thenReturn(LocalTime.of(8,0));
        when(request.horaFin()).thenReturn(LocalTime.of(10,0));
        SalidaEmpleado existente = mock(SalidaEmpleado.class);
        Empleado empleado = mock(Empleado.class);
        TipoSalida tipoSalida = mock(TipoSalida.class);
        Usuario usuario = mock(Usuario.class);
        SalidaEmpleadoDTO dto = mock(SalidaEmpleadoDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(tipoSalidaRepository.findById(2L)).thenReturn(Optional.of(tipoSalida));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario));
        doNothing().when(mapper).updateFromRequest(request, existente);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toDTO(existente)).thenReturn(dto);
        SalidaEmpleadoDTO result = service.actualizar(id, request);
        assertEquals(dto, result);
        verify(existente).setEmpleado(empleado);
        verify(existente).setTipoSalida(tipoSalida);
        verify(existente).setAutorizadoPor(usuario);
    }

    @Test
    void testActualizar_noExiste() {
        Long id = 1L;
        SalidaEmpleadoRequest request = mock(SalidaEmpleadoRequest.class);
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(SalidaEmpleadoException.class, () -> service.actualizar(id, request));
    }

    @Test
    void testAutorizar_ok() {
        Long idSalida = 1L;
        Long idUsuario = 2L;
        SalidaEmpleado salida = mock(SalidaEmpleado.class);
        Usuario usuario = mock(Usuario.class);
        SalidaEmpleadoDTO dto = mock(SalidaEmpleadoDTO.class);
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(idSalida)).thenReturn(Optional.of(salida));
        when(usuarioRepository.findById(idUsuario)).thenReturn(Optional.of(usuario));
        when(salida.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(salida.getFecha()).thenReturn(LocalDate.now());
        when(repository.save(salida)).thenReturn(salida);
        when(mapper.toDTO(salida)).thenReturn(dto);
        SalidaEmpleadoDTO result = service.autorizar(idSalida, idUsuario);
        assertEquals(dto, result);
        verify(salida).setAutorizadoPor(usuario);
    }

    @Test
    void testAutorizar_salidaNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SalidaEmpleadoException.class, () -> service.autorizar(1L, 2L));
    }

    @Test
    void testAutorizar_usuarioNoExiste() {
        SalidaEmpleado salida = mock(SalidaEmpleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(salida));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(SalidaEmpleadoException.class, () -> service.autorizar(1L, 2L));
    }

    @Test
    void testEliminar_ok() {
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testEliminar_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(SalidaEmpleadoException.class, () -> service.eliminar(1L));
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        SalidaEmpleadoDTO dto = mock(SalidaEmpleadoDTO.class);
        Page<SalidaEmpleado> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SalidaEmpleadoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testBuscarPorEmpleado() {
        Pageable pageable = mock(Pageable.class);
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        SalidaEmpleadoDTO dto = mock(SalidaEmpleadoDTO.class);
        Page<SalidaEmpleado> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SalidaEmpleadoDTO> result = service.buscarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testBuscarPorPeriodo() {
        Pageable pageable = mock(Pageable.class);
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        SalidaEmpleadoDTO dto = mock(SalidaEmpleadoDTO.class);
        Page<SalidaEmpleado> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByPeriodo(any(), any(), eq(pageable))).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SalidaEmpleadoDTO> result = service.buscarPorPeriodo(LocalDate.now(), LocalDate.now(), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testBuscarPorAutorizador() {
        Pageable pageable = mock(Pageable.class);
        SalidaEmpleado entity = mock(SalidaEmpleado.class);
        SalidaEmpleadoDTO dto = mock(SalidaEmpleadoDTO.class);
        Page<SalidaEmpleado> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByAutorizador(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<SalidaEmpleadoDTO> result = service.buscarPorAutorizador(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
