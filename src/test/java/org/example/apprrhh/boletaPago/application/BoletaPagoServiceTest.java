package org.example.apprrhh.boletaPago.application;

import org.example.apprrhh.boletaPago.application.dto.BoletaPagoDTO;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoRequest;
import org.example.apprrhh.boletaPago.application.mapper.BoletaPagoMapper;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.boletaPago.infrastructure.BoletaPagoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.nomina.domain.EstadoNomina;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.example.apprrhh.notificacion.application.event.BoletaPagoDisponibleEvent;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoleta;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoletaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoletaPagoServiceTest {
    @Mock BoletaPagoRepository repo;
    @Mock NominaRepository nominaRepo;
    @Mock EmpleadoRepository empleadoRepo;
    @Mock BoletaPagoMapper mapper;
    @Mock PlantillaBoletaRepository plantillaBoletaRepo;
    @Mock ApplicationEventPublisher publisher;
    @InjectMocks BoletaPagoService service;

    @Test
    void crearShouldSaveAndReturnDTO() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        Nomina nomina = mock(Nomina.class);
        Empleado empleado = mock(Empleado.class);
        PlantillaBoleta plantilla = mock(PlantillaBoleta.class);
        BoletaPago boleta = mock(BoletaPago.class);
        BoletaPagoDTO dto = mock(BoletaPagoDTO.class);
        when(request.idNomina()).thenReturn(1L);
        when(request.idEmpleado()).thenReturn(2L);
        when(request.idPlantillaBoleta()).thenReturn(3L);
        when(request.salarioBase()).thenReturn(1000.0);
        when(request.horasExtras()).thenReturn(10.0);
        when(request.bonos()).thenReturn(100.0);
        when(request.deducciones()).thenReturn(50.0);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(empleadoRepo.findById(2L)).thenReturn(Optional.of(empleado));
        when(plantillaBoletaRepo.findById(3L)).thenReturn(Optional.of(plantilla));
        when(nomina.getIdNomina()).thenReturn(1L);
        when(empleado.getIdEmpleado()).thenReturn(2L);
        when(repo.existsByNominaAndEmpleado(1L, 2L)).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(boleta);
        when(repo.save(boleta)).thenReturn(boleta);
        when(mapper.toDTO(boleta)).thenReturn(dto);
        when(boleta.getEmpleado()).thenReturn(empleado);
        when(boleta.getIdBoletaPago()).thenReturn(10L);
        when(boleta.getNomina()).thenReturn(nomina);
        when(nomina.getPeriodo()).thenReturn("2024-09");
        BoletaPagoDTO result = service.crear(request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(BoletaPagoDisponibleEvent.class));
    }

    @Test
    void crearShouldThrowIfNominaNotFound() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        when(request.idNomina()).thenReturn(1L);
        when(nominaRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BoletaPagoException.class, () -> service.crear(request));
    }

    @Test
    void crearShouldThrowIfEmpleadoNotFound() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        when(request.idNomina()).thenReturn(1L);
        when(request.idEmpleado()).thenReturn(2L);
        Nomina nomina = mock(Nomina.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(empleadoRepo.findById(2L)).thenReturn(Optional.empty());
        assertThrows(BoletaPagoException.class, () -> service.crear(request));
    }

    @Test
    void crearShouldThrowIfPlantillaNotFound() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        when(request.idNomina()).thenReturn(1L);
        when(request.idEmpleado()).thenReturn(2L);
        when(request.idPlantillaBoleta()).thenReturn(3L);
        Nomina nomina = mock(Nomina.class);
        Empleado empleado = mock(Empleado.class);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(empleadoRepo.findById(2L)).thenReturn(Optional.of(empleado));
        when(plantillaBoletaRepo.findById(3L)).thenReturn(Optional.empty());
        assertThrows(BoletaPagoException.class, () -> service.crear(request));
    }

    @Test
    void crearShouldThrowIfDuplicate() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        Nomina nomina = mock(Nomina.class);
        Empleado empleado = mock(Empleado.class);
        PlantillaBoleta plantilla = mock(PlantillaBoleta.class);
        when(request.idNomina()).thenReturn(1L);
        when(request.idEmpleado()).thenReturn(2L);
        when(request.idPlantillaBoleta()).thenReturn(3L);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(empleadoRepo.findById(2L)).thenReturn(Optional.of(empleado));
        when(plantillaBoletaRepo.findById(3L)).thenReturn(Optional.of(plantilla));
        when(nomina.getIdNomina()).thenReturn(1L);
        when(empleado.getIdEmpleado()).thenReturn(2L);
        when(repo.existsByNominaAndEmpleado(1L, 2L)).thenReturn(true);
        assertThrows(BoletaPagoException.class, () -> service.crear(request));
    }

    @Test
    void crearShouldThrowIfValoresInvalidos() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        Nomina nomina = mock(Nomina.class);
        Empleado empleado = mock(Empleado.class);
        PlantillaBoleta plantilla = mock(PlantillaBoleta.class);
        when(request.idNomina()).thenReturn(1L);
        when(request.idEmpleado()).thenReturn(2L);
        when(request.idPlantillaBoleta()).thenReturn(3L);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(empleadoRepo.findById(2L)).thenReturn(Optional.of(empleado));
        when(plantillaBoletaRepo.findById(3L)).thenReturn(Optional.of(plantilla));
        when(nomina.getIdNomina()).thenReturn(1L);
        when(empleado.getIdEmpleado()).thenReturn(2L);
        when(repo.existsByNominaAndEmpleado(1L, 2L)).thenReturn(false);
        when(request.salarioBase()).thenReturn(-100.0);
        assertThrows(BoletaPagoException.class, () -> service.crear(request));
    }

    @Test
    void actualizarShouldUpdateAndReturnDTO() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        BoletaPago boleta = mock(BoletaPago.class);
        Nomina nomina = mock(Nomina.class);
        Empleado empleado = mock(Empleado.class);
        PlantillaBoleta plantilla = mock(PlantillaBoleta.class);
        BoletaPagoDTO dto = mock(BoletaPagoDTO.class);
        when(repo.findById(10L)).thenReturn(Optional.of(boleta));
        when(request.idNomina()).thenReturn(1L);
        when(request.idEmpleado()).thenReturn(2L);
        when(request.idPlantillaBoleta()).thenReturn(3L);
        when(request.salarioBase()).thenReturn(1000.0);
        when(request.horasExtras()).thenReturn(10.0);
        when(request.bonos()).thenReturn(100.0);
        when(request.deducciones()).thenReturn(50.0);
        when(nominaRepo.findById(1L)).thenReturn(Optional.of(nomina));
        when(empleadoRepo.findById(2L)).thenReturn(Optional.of(empleado));
        when(plantillaBoletaRepo.findById(3L)).thenReturn(Optional.of(plantilla));
        when(mapper.toDTO(boleta)).thenReturn(dto);
        when(boleta.getEmpleado()).thenReturn(empleado);
        when(boleta.getIdBoletaPago()).thenReturn(10L);
        when(boleta.getNomina()).thenReturn(nomina);
        when(nomina.getPeriodo()).thenReturn("2024-09");
        when(repo.save(boleta)).thenReturn(boleta);
        BoletaPagoDTO result = service.actualizar(10L, request);
        assertEquals(dto, result);
        verify(publisher).publishEvent(any(BoletaPagoDisponibleEvent.class));
    }

    @Test
    void actualizarShouldThrowIfNotFound() {
        BoletaPagoRequest request = mock(BoletaPagoRequest.class);
        when(repo.findById(10L)).thenReturn(Optional.empty());
        assertThrows(BoletaPagoException.class, () -> service.actualizar(10L, request));
    }

    @Test
    void eliminarShouldDeleteIfExists() {
        when(repo.existsById(10L)).thenReturn(true);
        service.eliminar(10L);
        verify(repo).deleteById(10L);
    }

    @Test
    void eliminarShouldThrowIfNotFound() {
        when(repo.existsById(10L)).thenReturn(false);
        assertThrows(BoletaPagoException.class, () -> service.eliminar(10L));
    }

    @Test
    void obtenerShouldReturnDTO() {
        BoletaPago boleta = mock(BoletaPago.class);
        BoletaPagoDTO dto = mock(BoletaPagoDTO.class);
        when(repo.findById(10L)).thenReturn(Optional.of(boleta));
        when(mapper.toDTO(boleta)).thenReturn(dto);
        BoletaPagoDTO result = service.obtener(10L);
        assertEquals(dto, result);
    }

    @Test
    void obtenerShouldThrowIfNotFound() {
        when(repo.findById(10L)).thenReturn(Optional.empty());
        assertThrows(BoletaPagoException.class, () -> service.obtener(10L));
    }

    @Test
    void listarShouldReturnListOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaPago boleta = mock(BoletaPago.class);
        BoletaPagoDTO dto = mock(BoletaPagoDTO.class);
        when(repo.findAll(pageable)).thenReturn(new PageImpl<>(List.of(boleta)));
        when(mapper.toDTO(boleta)).thenReturn(dto);
        List<BoletaPagoDTO> result = service.listar(pageable);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void buscarPorEmpleadoDocShouldReturnListOfDTOs() {
        Pageable pageable = PageRequest.of(0, 10);
        BoletaPago boleta = mock(BoletaPago.class);
        BoletaPagoDTO dto = mock(BoletaPagoDTO.class);
        when(repo.findByEmpleadoNroDoc("12345678", pageable)).thenReturn(new PageImpl<>(List.of(boleta)));
        when(mapper.toDTO(boleta)).thenReturn(dto);
        List<BoletaPagoDTO> result = service.buscarPorEmpleadoDoc("12345678", pageable);
        assertEquals(1, result.size());
        assertEquals(dto, result.getFirst());
    }

    @Test
    void exportarPDFShouldReturnPdfBytes() {
        BoletaPago boleta = mock(BoletaPago.class);
        Nomina nomina = mock(Nomina.class);
        Empleado empleado = mock(Empleado.class);
        when(repo.findById(10L)).thenReturn(Optional.of(boleta));
        when(boleta.getNomina()).thenReturn(nomina);
        when(boleta.getEmpleado()).thenReturn(empleado);
        when(boleta.getIdBoletaPago()).thenReturn(10L);
        when(boleta.getSalarioBase()).thenReturn(1000.0);
        when(boleta.getHorasExtras()).thenReturn(10.0);
        when(boleta.getBonos()).thenReturn(100.0);
        when(boleta.getDeducciones()).thenReturn(50.0);
        when(boleta.getNeto()).thenReturn(1060.0);
        when(nomina.getPeriodo()).thenReturn("2024-09");
        when(nomina.getEstado()).thenReturn(EstadoNomina.valueOf("APROBADA"));
        when(empleado.getNroDoc()).thenReturn("12345678");
        when(empleado.getTipoDoc()).thenReturn("DNI");
        byte[] pdf = service.exportarPDF(10L);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    @Test
    void exportarPDFShouldThrowIfNotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(BoletaPagoException.class, () -> service.exportarPDF(99L));
    }
}
