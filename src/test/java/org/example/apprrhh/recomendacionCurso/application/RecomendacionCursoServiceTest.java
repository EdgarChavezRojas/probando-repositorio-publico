package org.example.apprrhh.recomendacionCurso.application;

import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.curso.domain.CursoRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoRequest;
import org.example.apprrhh.recomendacionCurso.application.mapper.RecomendacionCursoMapper;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCurso;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCursoRepository;
import org.example.apprrhh.recomendacionCurso.infrastructure.RecomendacionCursoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RecomendacionCursoServiceTest {
    @Mock
    private RecomendacionCursoRepository repository;
    @Mock
    private RecomendacionCursoMapper mapper;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private CursoRepository cursoRepository;
    @Mock
    private ModeloIARepository modeloIARepository;
    @Mock
    private NotificacionService notificacionService;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private RecomendacionCursoService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrear_ok() {
        RecomendacionCursoRequest request = mock(RecomendacionCursoRequest.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCurso saved = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Empleado empleado = mock(Empleado.class);
        Curso curso = mock(Curso.class);
        ModeloIA modelo = mock(ModeloIA.class);
        // Configurar el mock para evitar NullPointerException
        when(entity.getEmpleado()).thenReturn(empleado);
        when(saved.getEmpleado()).thenReturn(empleado);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(request.idEmpleado()).thenReturn(1L);
        when(curso.getTitulo()).thenReturn("Curso Java");
        when(curso.getIdCurso()).thenReturn(2L);
        when(request.idCurso()).thenReturn(2L);
        when(modelo.getIdModelo()).thenReturn(3L); // <-- Añadido para pasar la validación
        when(request.idModelo()).thenReturn(3L); // <-- Añadido para pasar la validación
        when(request.fecha()).thenReturn(LocalDate.now()); // <-- Añadido para pasar la validación de fecha
        when(entity.getCurso()).thenReturn(curso);
        when(saved.getCurso()).thenReturn(curso);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(mapper.toEntity(request)).thenReturn(entity);
        RecomendacionCursoDTO result = service.crear(request);
        assertEquals(dto, result);
    }

    @Test
    void testCrear_requestNulo() {
        assertThrows(RecomendacionCursoException.class, () -> service.crear(null));
    }

    @Test
    void testActualizarDecision_ok() {
        RecomendacionCurso rec = mock(RecomendacionCurso.class);
        RecomendacionCurso saved = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(rec));
        when(rec.getAceptada()).thenReturn(null);
        when(repository.save(rec)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        RecomendacionCursoDTO result = service.actualizarDecision(1L, true);
        assertEquals(dto, result);
    }

    @Test
    void testActualizarDecision_yaRegistrada() {
        RecomendacionCurso rec = mock(RecomendacionCurso.class);
        when(repository.findById(1L)).thenReturn(Optional.of(rec));
        when(rec.getAceptada()).thenReturn(true);
        assertThrows(RecomendacionCursoException.class, () -> service.actualizarDecision(1L, false));
    }

    @Test
    void testActualizarDecision_noExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RecomendacionCursoException.class, () -> service.actualizarDecision(1L, true));
    }

    @Test
    void testActualizar_ok() {
        Long id = 1L;
        RecomendacionCursoRequest request = mock(RecomendacionCursoRequest.class);
        RecomendacionCurso existente = mock(RecomendacionCurso.class);
        Empleado empleado = mock(Empleado.class);
        Curso curso = mock(Curso.class);
        ModeloIA modelo = mock(ModeloIA.class);
        RecomendacionCurso saved = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(empleadoRepository.findById(anyLong())).thenReturn(Optional.of(empleado));
        when(cursoRepository.findById(anyLong())).thenReturn(Optional.of(curso));
        when(modeloIARepository.findById(anyLong())).thenReturn(Optional.of(modelo));
        // El mapper puede recibir una copia del request, así que debe aceptar cualquier argumento
        when(mapper.toDTO(saved)).thenReturn(dto);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCurso()).thenReturn(2L);
        when(request.idModelo()).thenReturn(3L);
        when(request.score()).thenReturn(0.8);
        when(request.fecha()).thenReturn(LocalDate.now());
        RecomendacionCursoDTO result = service.actualizar(id, request);
        assertEquals(dto, result);
    }

    @Test
    void testActualizar_noExiste() {
        Long id = 1L;
        RecomendacionCursoRequest request = mock(RecomendacionCursoRequest.class);
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThrows(RecomendacionCursoException.class, () -> service.actualizar(id, request));
    }

    @Test
    void testActualizar_empleadoNoExiste() {
        Long id = 1L;
        RecomendacionCursoRequest request = mock(RecomendacionCursoRequest.class);
        RecomendacionCurso existente = mock(RecomendacionCurso.class);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(empleadoRepository.findById(anyLong())).thenReturn(Optional.empty());
        when(request.idEmpleado()).thenReturn(1L);
        assertThrows(RecomendacionCursoException.class, () -> service.actualizar(id, request));
    }

    @Test
    void testActualizar_cursoNoExiste() {
        Long id = 1L;
        RecomendacionCursoRequest request = mock(RecomendacionCursoRequest.class);
        RecomendacionCurso existente = mock(RecomendacionCurso.class);
        Empleado empleado = mock(Empleado.class);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(empleadoRepository.findById(anyLong())).thenReturn(Optional.of(empleado));
        when(cursoRepository.findById(anyLong())).thenReturn(Optional.empty());
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCurso()).thenReturn(2L);
        assertThrows(RecomendacionCursoException.class, () -> service.actualizar(id, request));
    }

    @Test
    void testActualizar_modeloNoExiste() {
        Long id = 1L;
        RecomendacionCursoRequest request = mock(RecomendacionCursoRequest.class);
        RecomendacionCurso existente = mock(RecomendacionCurso.class);
        Empleado empleado = mock(Empleado.class);
        Curso curso = mock(Curso.class);
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(empleadoRepository.findById(anyLong())).thenReturn(Optional.of(empleado));
        when(cursoRepository.findById(anyLong())).thenReturn(Optional.of(curso));
        when(modeloIARepository.findById(anyLong())).thenReturn(Optional.empty());
        when(request.idEmpleado()).thenReturn(1L);
        when(request.idCurso()).thenReturn(2L);
        when(request.idModelo()).thenReturn(3L);
        assertThrows(RecomendacionCursoException.class, () -> service.actualizar(id, request));
    }

    @Test
    void testRecomendar_ok() {
        RecomendacionCursoRequest req = mock(RecomendacionCursoRequest.class);
        RecomendacionCurso rec = mock(RecomendacionCurso.class);
        Empleado empleado = mock(Empleado.class);
        Curso curso = mock(Curso.class);
        when(mapper.toEntity(req)).thenReturn(rec);
        when(rec.getEmpleado()).thenReturn(empleado);
        when(rec.getCurso()).thenReturn(curso);
        when(empleado.getIdEmpleado()).thenReturn(1L);
        when(curso.getTitulo()).thenReturn("Curso Python");
        when(curso.getIdCurso()).thenReturn(2L);
        when(mapper.toDTO(rec)).thenReturn(mock(RecomendacionCursoDTO.class));
        RecomendacionCursoDTO result = service.recomendar(req);
        assertNotNull(result);
        verify(repository).save(rec);
    }

    @Test
    void testEliminar_ok() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testEliminar_noExiste() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThrows(RecomendacionCursoException.class, () -> service.eliminar(1L));
    }

    @Test
    void testListar() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorEmpleado() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.listarPorEmpleado(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorCurso() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByCurso(2L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.listarPorCurso(2L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testListarPorModelo() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByModelo(3L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.listarPorModelo(3L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testTopCursosPorDuracion() {
        CursoDuracionDTO dto = mock(CursoDuracionDTO.class);
        when(repository.topCursosDuracion()).thenReturn(List.of(dto));
        List<CursoDuracionDTO> result = service.topCursosPorDuracion();
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void testFiltrarPorDuracion() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findByCurso_DuracionHorasBetween(10, 20, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.filtrarPorDuracion(10, 20, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testFiltrarPorPeriodo() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        LocalDate desde = LocalDate.now().minusDays(10);
        LocalDate hasta = LocalDate.now();
        when(repository.findByFechaBetween(desde, hasta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.filtrarPorPeriodo(desde, hasta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testRecomendacionesAceptadas() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAceptadasByEmpleado(1L, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.recomendacionesAceptadas(1L, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void testRecomendacionesRechazadas() {
        Pageable pageable = mock(Pageable.class);
        RecomendacionCurso entity = mock(RecomendacionCurso.class);
        RecomendacionCursoDTO dto = mock(RecomendacionCursoDTO.class);
        Page<RecomendacionCurso> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findRechazadas(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<RecomendacionCursoDTO> result = service.recomendacionesRechazadas(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }
}
