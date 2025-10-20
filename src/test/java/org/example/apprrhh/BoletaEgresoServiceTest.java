package org.example.apprrhh;

import org.example.apprrhh.boletaEgreso.application.BoletaEgresoService;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoDTO;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoRequest;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgreso;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoId;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoRepository;
import org.example.apprrhh.boletaEgreso.infrastructure.BoletaEgresoException;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleadoRepository;
import org.example.apprrhh.boletaEgreso.application.mapper.BoletaEgresoMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BoletaEgresoServiceTest {

    @Mock
    private BoletaEgresoRepository repository;

    @Mock
    private BoletaPagoRepository boletaPagoRepository;

    @Mock
    private EgresoEmpleadoRepository egresoEmpleadoRepository;

    @Mock
    private BoletaEgresoMapper mapper;

    @InjectMocks
    private BoletaEgresoService service;

    @Test
    void crearThrowsExceptionWhenMontoIsZeroOrNegative() {
        BoletaEgresoRequest request = new BoletaEgresoRequest(1L, 2L, BigDecimal.ZERO);
        BoletaPago boleta = mock(BoletaPago.class);
        EgresoEmpleado egreso = mock(EgresoEmpleado.class);
        org.example.apprrhh.empleado.domain.Empleado empleado = mock(org.example.apprrhh.empleado.domain.Empleado.class);
        when(empleado.getIdEmpleado()).thenReturn(10L);
        when(boleta.getEmpleado()).thenReturn(empleado);
        when(egreso.getEmpleado()).thenReturn(empleado);
        when(boletaPagoRepository.findById(request.idBoleta())).thenReturn(Optional.of(boleta));
        when(egresoEmpleadoRepository.findById(request.idEgreso())).thenReturn(Optional.of(egreso));
        BoletaEgresoException exception = assertThrows(BoletaEgresoException.class, () -> service.crear(request));
        assertEquals("El monto debe ser mayor a 0.", exception.getMessage());
    }

    @Test
    void crearThrowsExceptionWhenBoletaNotFound() {
        BoletaEgresoRequest request = new BoletaEgresoRequest(1L, 2L, BigDecimal.TEN);

        when(boletaPagoRepository.findById(request.idBoleta())).thenReturn(Optional.empty());

        BoletaEgresoException exception = assertThrows(BoletaEgresoException.class, () -> {
            service.crear(request);
        });

        assertEquals("Boleta no encontrada", exception.getMessage());
    }

    @Test
    void crearThrowsExceptionWhenEgresoNotFound() {
        BoletaEgresoRequest request = new BoletaEgresoRequest(1L, 2L, BigDecimal.TEN);

        when(boletaPagoRepository.findById(request.idBoleta())).thenReturn(Optional.of(new BoletaPago()));
        when(egresoEmpleadoRepository.findById(request.idEgreso())).thenReturn(Optional.empty());

        BoletaEgresoException exception = assertThrows(BoletaEgresoException.class, () -> {
            service.crear(request);
        });

        assertEquals("Egreso no encontrado", exception.getMessage());
    }

    @Test
    void crearThrowsExceptionWhenDuplicateExists() {
        BoletaEgresoRequest request = new BoletaEgresoRequest(1L, 2L, BigDecimal.TEN);

        when(repository.existsById_IdBoletaAndId_IdEgreso(request.idBoleta(), request.idEgreso())).thenReturn(true);

        BoletaEgresoException exception = assertThrows(BoletaEgresoException.class, () -> {
            service.crear(request);
        });

        assertEquals("El egreso ya fue imputado en esta boleta.", exception.getMessage());
    }

    @Test
    void crearSavesAndReturnsBoletaEgreso() {
        BoletaEgresoRequest request = new BoletaEgresoRequest(1L, 2L, BigDecimal.TEN);
        BoletaPago boleta = mock(BoletaPago.class);
        EgresoEmpleado egreso = mock(EgresoEmpleado.class);
        BoletaEgreso entity = new BoletaEgreso();
        BoletaEgresoDTO dto = new BoletaEgresoDTO(1L, 2L, "9840139", BigDecimal.TEN);
        org.example.apprrhh.empleado.domain.Empleado empleado = mock(org.example.apprrhh.empleado.domain.Empleado.class);
        when(empleado.getIdEmpleado()).thenReturn(10L);
        when(boleta.getEmpleado()).thenReturn(empleado);
        when(egreso.getEmpleado()).thenReturn(empleado);
        when(egreso.getMonto()).thenReturn(BigDecimal.TEN);
        when(boletaPagoRepository.findById(request.idBoleta())).thenReturn(Optional.of(boleta));
        when(egresoEmpleadoRepository.findById(request.idEgreso())).thenReturn(Optional.of(egreso));
        when(repository.existsById_IdBoletaAndId_IdEgreso(request.idBoleta(), request.idEgreso())).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);

        BoletaEgresoDTO result = service.crear(request);

        assertEquals(dto, result);
    }

    @Test
    void buscarPorIdThrowsExceptionWhenNotFound() {
        Long idBoleta = 1L;
        Long idEgreso = 2L;

        when(repository.findById(new BoletaEgresoId(idBoleta, idEgreso))).thenReturn(Optional.empty());

        BoletaEgresoException exception = assertThrows(BoletaEgresoException.class, () -> {
            service.buscarPorId(idBoleta, idEgreso);
        });

        assertEquals("No existe relación Boleta-Egreso", exception.getMessage());
    }

    @Test
    void buscarPorIdReturnsBoletaEgreso() {
        Long idBoleta = 1L;
        Long idEgreso = 2L;
        BoletaEgreso entity = new BoletaEgreso();
        BoletaEgresoDTO dto = new BoletaEgresoDTO(1L, 2L,"902408" ,BigDecimal.TEN);

        when(repository.findById(new BoletaEgresoId(idBoleta, idEgreso))).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);

        BoletaEgresoDTO result = service.buscarPorId(idBoleta, idEgreso);

        assertEquals(dto, result);
    }

    @Test
    void listarReturnsPageOfBoletaEgresoDTO() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaEgreso entity = new BoletaEgreso();
        BoletaEgresoDTO dto = new BoletaEgresoDTO(1L, 2L, "535687345", BigDecimal.TEN);
        Page<BoletaEgreso> page = new PageImpl<>(List.of(entity));
        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<BoletaEgresoDTO> result = service.listar(pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void actualizarUpdatesMontoAndReturnsDTO() {
        Long idBoleta = 1L;
        Long idEgreso = 2L;
        BigDecimal nuevoMonto = BigDecimal.valueOf(50);
        BoletaEgreso entity = new BoletaEgreso();
        BoletaEgresoDTO dto = new BoletaEgresoDTO(idBoleta, idEgreso,"475387533" ,nuevoMonto);
        when(repository.findById(new BoletaEgresoId(idBoleta, idEgreso))).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDTO(entity)).thenReturn(dto);
        BoletaEgresoDTO result = service.actualizar(idBoleta, idEgreso, nuevoMonto);
        assertEquals(dto, result);
    }

    @Test
    void actualizarThrowsExceptionIfMontoInvalid() {
        Long idBoleta = 1L;
        Long idEgreso = 2L;
        assertThrows(BoletaEgresoException.class, () -> service.actualizar(idBoleta, idEgreso, BigDecimal.ZERO));
        assertThrows(BoletaEgresoException.class, () -> service.actualizar(idBoleta, idEgreso, null));
    }

    @Test
    void actualizarThrowsExceptionIfNotFound() {
        Long idBoleta = 1L;
        Long idEgreso = 2L;
        when(repository.findById(new BoletaEgresoId(idBoleta, idEgreso))).thenReturn(Optional.empty());
        assertThrows(BoletaEgresoException.class, () -> service.actualizar(idBoleta, idEgreso, BigDecimal.TEN));
    }

    @Test
    void eliminarDeletesIfExists() {
        Long idBoleta = 1L;
        Long idEgreso = 2L;
        when(repository.existsById(new BoletaEgresoId(idBoleta, idEgreso))).thenReturn(true);
        service.eliminar(idBoleta, idEgreso);
        verify(repository).deleteById(new BoletaEgresoId(idBoleta, idEgreso));
    }

    @Test
    void eliminarThrowsIfNotExists() {
        Long idBoleta = 1L;
        Long idEgreso = 2L;
        when(repository.existsById(new BoletaEgresoId(idBoleta, idEgreso))).thenReturn(false);
        assertThrows(BoletaEgresoException.class, () -> service.eliminar(idBoleta, idEgreso));
    }

    @Test
    void obtenerPorBoletaReturnsPageOfDTOs() {
        Long idBoleta = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        BoletaEgreso entity = new BoletaEgreso();
        BoletaEgresoDTO dto = new BoletaEgresoDTO(1L, 2L, "14783247",BigDecimal.TEN);
        Page<BoletaEgreso> page = new PageImpl<>(List.of(entity));
        when(repository.findByBoleta(idBoleta, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<BoletaEgresoDTO> result = service.obtenerPorBoleta(idBoleta, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerPorEgresoReturnsPageOfDTOs() {
        Long idEgreso = 2L;
        Pageable pageable = PageRequest.of(0, 10);
        BoletaEgreso entity = new BoletaEgreso();
        BoletaEgresoDTO dto = new BoletaEgresoDTO(1L, idEgreso,"27894279" ,BigDecimal.TEN);
        Page<BoletaEgreso> page = new PageImpl<>(List.of(entity));
        when(repository.findByEgreso(idEgreso, pageable)).thenReturn(page);
        when(mapper.toDTO(entity)).thenReturn(dto);
        Page<BoletaEgresoDTO> result = service.obtenerPorEgreso(idEgreso, pageable);
        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().getFirst());
    }

    @Test
    void obtenerConsolidadoEmpleadoReturnsList() {
        Long idEmpleado = 1L;
        ConsolidadoEgresoDTO consolidado = new ConsolidadoEgresoDTO(1L,"Motivo", BigDecimal.TEN,"noche");
        when(repository.obtenerConsolidadoPorEmpleado(idEmpleado)).thenReturn(List.of(consolidado));
        List<ConsolidadoEgresoDTO> result = service.obtenerConsolidadoEmpleado(idEmpleado);
        assertEquals(1, result.size());
        assertEquals(consolidado, result.getFirst());
    }

    @Test
    void obtenerConsolidadoEmpleadoThrowsIfIdInvalid() {
        assertThrows(BoletaEgresoException.class, () -> service.obtenerConsolidadoEmpleado(null));
        assertThrows(BoletaEgresoException.class, () -> service.obtenerConsolidadoEmpleado(0L));
        assertThrows(BoletaEgresoException.class, () -> service.obtenerConsolidadoEmpleado(-1L));
    }

    @Test
    void generarReportePorBoletaReturnsPdfBytes() throws IOException {
        Long idBoletaPago = 1L;
        // Mock empleado
        org.example.apprrhh.empleado.domain.Empleado empleado = mock(org.example.apprrhh.empleado.domain.Empleado.class);
        when(empleado.getNroDoc()).thenReturn("12345678");
        // Mock boleta
        BoletaPago boleta = mock(BoletaPago.class);
        when(boleta.getEmpleado()).thenReturn(empleado);
        when(boleta.getSalarioBase()).thenReturn(1200.0);
        when(boleta.getHorasExtras()).thenReturn(10.0);
        when(boleta.getBonos()).thenReturn(200.0);
        when(boleta.getDeducciones()).thenReturn(150.0);
        when(boleta.getNeto()).thenReturn(1250.0);
        when(boletaPagoRepository.findById(idBoletaPago)).thenReturn(Optional.of(boleta));
        // Mock tipo egreso
        org.example.apprrhh.tipoEgreso.domain.TipoEgreso tipoEgreso = mock(org.example.apprrhh.tipoEgreso.domain.TipoEgreso.class);
        when(tipoEgreso.getNombre()).thenReturn("Descuento");
        // Mock egreso empleado
        EgresoEmpleado egresoEmpleado = mock(EgresoEmpleado.class);
        when(egresoEmpleado.getMotivo()).thenReturn("Préstamo personal");
        when(egresoEmpleado.getTipoEgreso()).thenReturn(tipoEgreso);
        // Mock boleta egreso
        BoletaEgreso egreso = mock(BoletaEgreso.class);
        when(egreso.getEgresoEmpleado()).thenReturn(egresoEmpleado);
        when(egreso.getMonto()).thenReturn(BigDecimal.TEN);
        when(repository.findById_IdBoleta(idBoletaPago)).thenReturn(List.of(egreso));
        byte[] pdf = service.generarReportePorBoleta(idBoletaPago);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    @Test
    void generarReportePorBoletaThrowsIfBoletaNotFound() {
        Long idBoletaPago = 1L;
        when(boletaPagoRepository.findById(idBoletaPago)).thenReturn(Optional.empty());
        assertThrows(BoletaEgresoException.class, () -> service.generarReportePorBoleta(idBoletaPago));
    }
}
