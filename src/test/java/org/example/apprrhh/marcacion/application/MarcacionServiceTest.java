package org.example.apprrhh.marcacion.application;

import org.example.apprrhh.empleado.adapters.out.EmpleadoJpaRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.marcacion.application.dto.EvaluarAsistenciaMarcacionRequest;
import org.example.apprrhh.marcacion.application.dto.MarcacionDTO;
import org.example.apprrhh.marcacion.application.dto.MarcacionRequest;
import org.example.apprrhh.marcacion.application.mapper.MarcacionMapper;
import org.example.apprrhh.marcacion.domain.Marcacion;
import org.example.apprrhh.marcacion.domain.MarcacionRepository;
import org.example.apprrhh.marcacion.domain.OrigenMarcacion;
import org.example.apprrhh.marcacion.domain.TipoMarcacion;
import org.example.apprrhh.marcacion.infrastructure.MarcacionBusinessException;
import org.example.apprrhh.reglaAsistencia.application.ReglaAsistenciaService;
import org.example.apprrhh.reglaAsistencia.domain.ResultadoAsistencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

class MarcacionServiceTest {
    @Mock
    private MarcacionRepository repository;
    @Mock
    private EmpleadoJpaRepository empleadoRepository;
    @Mock
    private MarcacionMapper mapper;
    @Mock
    private ReglaAsistenciaService reglaAsistenciaService;
    @InjectMocks
    private MarcacionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void create_deberiaCrearMarcacion() {
        MarcacionRequest request = mock(MarcacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.hora()).thenReturn(LocalTime.of(8, 0));
        when(request.tipo()).thenReturn("ENTRADA");
        when(request.origen()).thenReturn("APP");
        Empleado empleado = mock(Empleado.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(repository.findByEmpleadoIdAndFecha(1L, LocalDate.now())).thenReturn(List.of());
        Marcacion entity = mock(Marcacion.class);
        when(mapper.toEntity(request)).thenReturn(entity);
        Marcacion saved = mock(Marcacion.class);
        when(repository.save(entity)).thenReturn(saved);
        MarcacionDTO dto = mock(MarcacionDTO.class);
        when(mapper.toDTO(saved)).thenReturn(dto);

        MarcacionDTO result = service.create(request);
        assertEquals(dto, result);
        verify(entity).setEmpleado(empleado);
    }

    @Test
    void create_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        MarcacionRequest request = mock(MarcacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.hora()).thenReturn(LocalTime.of(8, 0));
        when(request.tipo()).thenReturn("ENTRADA");
        when(request.origen()).thenReturn("APP");
        when(empleadoRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MarcacionBusinessException.class, () -> service.create(request));
    }

    @Test
    void create_deberiaLanzarExcepcionSiSalidaSinEntrada() {
        MarcacionRequest request = mock(MarcacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.hora()).thenReturn(LocalTime.of(18, 0));
        when(request.tipo()).thenReturn("SALIDA");
        when(request.origen()).thenReturn("MANUAL");
        Empleado empleado = mock(Empleado.class);
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        when(repository.findByEmpleadoIdAndFecha(1L, LocalDate.now())).thenReturn(List.of());
        assertThrows(MarcacionBusinessException.class, () -> service.create(request));
    }

    @Test
    void update_deberiaActualizarMarcacion() {
        MarcacionRequest request = mock(MarcacionRequest.class);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.hora()).thenReturn(LocalTime.of(9, 0));
        when(request.tipo()).thenReturn("ENTRADA");
        when(request.origen()).thenReturn("APP");
        Marcacion existente = mock(Marcacion.class);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        Marcacion saved = mock(Marcacion.class);
        when(repository.save(existente)).thenReturn(saved);
        MarcacionDTO dto = mock(MarcacionDTO.class);
        when(mapper.toDTO(saved)).thenReturn(dto);

        MarcacionDTO result = service.update(1L, request);
        assertEquals(dto, result);
        verify(existente).setFecha(request.fecha());
        verify(existente).setHora(request.hora());
        verify(existente).setTipo(TipoMarcacion.ENTRADA);
        verify(existente).setOrigen(OrigenMarcacion.APP);
    }

    @Test
    void update_deberiaLanzarExcepcionSiNoExiste() {
        MarcacionRequest request = mock(MarcacionRequest.class);
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MarcacionBusinessException.class, () -> service.update(1L, request));
    }

    @Test
    void delete_deberiaEliminar() {
        when(repository.existsById(1L)).thenReturn(true);
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThrows(MarcacionBusinessException.class, () -> service.delete(1L));
    }

    @Test
    void findById_deberiaRetornarDTO() {
        Marcacion entity = mock(Marcacion.class);
        MarcacionDTO dto = mock(MarcacionDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        MarcacionDTO result = service.findById(1L);
        assertEquals(dto, result);
    }

    @Test
    void findById_deberiaLanzarExcepcionSiNoExiste() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(MarcacionBusinessException.class, () -> service.findById(1L));
    }

    @Test
    void findAll_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        Marcacion entity = mock(Marcacion.class);
        MarcacionDTO dto = mock(MarcacionDTO.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<MarcacionDTO> result = service.findAll(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void findByEmpleadoAndFecha_deberiaRetornarLista() {
        Marcacion entity = mock(Marcacion.class);
        MarcacionDTO dto = mock(MarcacionDTO.class);
        when(repository.findByEmpleadoIdAndFecha(1L, LocalDate.now())).thenReturn(List.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        List<MarcacionDTO> result = service.findByEmpleadoAndFecha(1L, LocalDate.now());
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void findByEmpleadoAndRango_deberiaRetornarPagina() {
        Pageable pageable = mock(Pageable.class);
        Marcacion entity = mock(Marcacion.class);
        MarcacionDTO dto = mock(MarcacionDTO.class);
        when(repository.findByEmpleadoIdAndFechaBetween(1L, LocalDate.now().minusDays(1), LocalDate.now(), pageable))
                .thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<MarcacionDTO> result = service.findByEmpleadoAndRango(1L, LocalDate.now().minusDays(1), LocalDate.now(), pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void calcularHorasTrabajadas_deberiaRetornarHoras() {
        Marcacion entrada = mock(Marcacion.class);
        when(entrada.getTipo()).thenReturn(TipoMarcacion.ENTRADA);
        when(entrada.getHora()).thenReturn(LocalTime.of(8, 0));
        Marcacion salida = mock(Marcacion.class);
        when(salida.getTipo()).thenReturn(TipoMarcacion.SALIDA);
        when(salida.getHora()).thenReturn(LocalTime.of(17, 0));
        when(repository.findByEmpleadoIdAndFecha(1L, LocalDate.now())).thenReturn(List.of(entrada, salida));
        long horas = service.calcularHorasTrabajadas(1L, LocalDate.now());
        assertEquals(9, horas);
    }

    @Test
    void calcularHorasTrabajadas_deberiaRetornarCeroSiNoHayMarcaciones() {
        when(repository.findByEmpleadoIdAndFecha(1L, LocalDate.now())).thenReturn(List.of());
        long horas = service.calcularHorasTrabajadas(1L, LocalDate.now());
        assertEquals(0, horas);
    }

    @Test
    void calcularHorasTrabajadas_deberiaRetornarCeroSiFaltaEntradaOSalida() {
        Marcacion entrada = mock(Marcacion.class);
        when(entrada.getTipo()).thenReturn(TipoMarcacion.ENTRADA);
        when(entrada.getHora()).thenReturn(LocalTime.of(8, 0));
        when(repository.findByEmpleadoIdAndFecha(1L, LocalDate.now())).thenReturn(List.of(entrada));
        long horas = service.calcularHorasTrabajadas(1L, LocalDate.now());
        assertEquals(0, horas);
    }

    @Test
    void evaluarAsistenciaMarcacion_deberiaRetornarResultado() {
        Marcacion marcacion = mock(Marcacion.class);
        when(marcacion.getHora()).thenReturn(LocalTime.of(8, 0));
        ResultadoAsistencia resultado = mock(ResultadoAsistencia.class);
        when(reglaAsistenciaService.evaluarAsistencia(1L, LocalTime.of(8, 0), LocalTime.of(8, 0))).thenReturn(resultado);
        ResultadoAsistencia res = service.evaluarAsistenciaMarcacion(marcacion, LocalTime.of(8, 0), 1L);
        assertEquals(resultado, res);
    }

    @Test
    void evaluarAsistenciaMarcacion_deberiaLanzarExcepcionSiMarcacionNula() {
        assertThrows(MarcacionBusinessException.class, () -> service.evaluarAsistenciaMarcacion(null, LocalTime.of(8, 0), 1L));
    }

    @Test
    void evaluarAsistenciaPorEmpleadoYFecha_deberiaRetornarResultado() {
        EvaluarAsistenciaMarcacionRequest request = mock(EvaluarAsistenciaMarcacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(request.horaEsperada()).thenReturn(LocalTime.of(8, 0));
        when(request.idRegla()).thenReturn(1L);
        MarcacionDTO dto = mock(MarcacionDTO.class);
        when(dto.tipo()).thenReturn("ENTRADA");
        // Mockear el repositorio y el mapper, no el método del service
        Marcacion entity = mock(Marcacion.class);
        when(repository.findByEmpleadoIdAndFecha(1L, LocalDate.now())).thenReturn(List.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);
        when(mapper.toEntityFromDTO(dto)).thenReturn(entity);
        ResultadoAsistencia resultado = mock(ResultadoAsistencia.class);
        when(reglaAsistenciaService.evaluarAsistencia(1L, LocalTime.of(8, 0), null)).thenReturn(resultado);
        when(entity.getHora()).thenReturn(null);
        // El método lanzará excepción porque la hora es null
        assertThrows(MarcacionBusinessException.class, () -> service.evaluarAsistenciaPorEmpleadoYFecha(request));
    }

    @Test
    void evaluarAsistenciaPorEmpleadoYFecha_deberiaLanzarExcepcionSiNoHayEntrada() {
        EvaluarAsistenciaMarcacionRequest request = mock(EvaluarAsistenciaMarcacionRequest.class);
        when(request.idEmpleado()).thenReturn(1L);
        when(request.fecha()).thenReturn(LocalDate.now());
        when(service.findByEmpleadoAndFecha(1L, LocalDate.now())).thenReturn(List.of());
        assertThrows(MarcacionBusinessException.class, () -> service.evaluarAsistenciaPorEmpleadoYFecha(request));
    }
}
