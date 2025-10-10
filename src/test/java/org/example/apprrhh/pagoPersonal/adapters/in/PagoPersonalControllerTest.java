package org.example.apprrhh.pagoPersonal.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.pagoPersonal.application.PagoPersonalService;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoEmpleadoView;
import org.example.apprrhh.pagoPersonal.application.dto.ConsolidadoPagoNominaDTO;
import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalDTO;
import org.example.apprrhh.pagoPersonal.application.dto.PagoPersonalRequest;
import org.example.apprrhh.pagoPersonal.domain.PagoPersonal;
import org.example.apprrhh.pagoPersonal.domain.EstadoPago;
import org.example.apprrhh.pagoPersonal.domain.MetodoPago;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.nomina.domain.Nomina;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PagoPersonalController.class)
@WithMockUser(roles = "USER")
class PagoPersonalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PagoPersonalService pagoPersonalService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedPagoPersonal() throws Exception {
        // Given
        PagoPersonalRequest request = new PagoPersonalRequest(
                1L,
                1L,
                "TRANSFERENCIA",
                BigDecimal.valueOf(2500.00),
                LocalDateTime.of(2025, 1, 15, 10, 30),
                "TRX-12345",
                "PROCESADO"
        );

        PagoPersonalDTO response = new PagoPersonalDTO(
                1L,
                1L,
                1L,
                "TRANSFERENCIA",
                BigDecimal.valueOf(2500.00),
                LocalDateTime.of(2025, 1, 15, 10, 30),
                "TRX-12345",
                "PROCESADO"
        );

        when(pagoPersonalService.crear(any(PagoPersonalRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/pago-personal")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPago").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.metodoPago").value("TRANSFERENCIA"))
                .andExpect(jsonPath("$.monto").value(2500.00))
                .andExpect(jsonPath("$.estado").value("PROCESADO"));
    }

    @Test
    void listar_ShouldReturnPageOfPagosPersonales() throws Exception {
        // Given
        List<PagoPersonalDTO> pagos = List.of(
                new PagoPersonalDTO(1L, 1L, 1L, "TRANSFERENCIA", BigDecimal.valueOf(2500.00),
                                   LocalDateTime.of(2025, 1, 15, 10, 30), "TRX-1", "PROCESADO"),
                new PagoPersonalDTO(2L, 2L, 1L, "CHEQUE", BigDecimal.valueOf(3000.00),
                                   LocalDateTime.of(2025, 1, 16, 11, 0), "CHK-2", "PENDIENTE")
        );
        Page<PagoPersonalDTO> page = new PageImpl<>(pagos, PageRequest.of(0, 10), pagos.size());

        when(pagoPersonalService.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/pago-personal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].metodoPago").value("TRANSFERENCIA"))
                .andExpect(jsonPath("$.content[1].metodoPago").value("CHEQUE"));
    }

    @Test
    void listarPorEmpleado_ShouldReturnPagosByEmpleado() throws Exception {
        // Given
        Long idEmpleado = 1L;
        List<PagoPersonalDTO> pagos = List.of(
                new PagoPersonalDTO(1L, 1L, 1L, "TRANSFERENCIA", BigDecimal.valueOf(2500.00),
                                   LocalDateTime.of(2025, 1, 15, 10, 30), "TRX-1", "PROCESADO"),
                new PagoPersonalDTO(3L, 1L, 2L, "TRANSFERENCIA", BigDecimal.valueOf(2600.00),
                                   LocalDateTime.of(2025, 2, 15, 10, 30), "TRX-3", "PROCESADO")
        );
        Page<PagoPersonalDTO> page = new PageImpl<>(pagos, PageRequest.of(0, 10), pagos.size());

        when(pagoPersonalService.listarPorEmpleado(eq(idEmpleado), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/pago-personal/empleado/{idEmpleado}", idEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[1].idEmpleado").value(1L));
    }

    @Test
    void listarPorEstado_ShouldReturnPagosByEstado() throws Exception {
        // Given
        String estado = "PROCESADO";
        List<PagoPersonalDTO> pagos = List.of(
                new PagoPersonalDTO(1L, 1L, 1L, "TRANSFERENCIA", BigDecimal.valueOf(2500.00),
                                   LocalDateTime.of(2025, 1, 15, 10, 30), "TRX-1", "PROCESADO")
        );
        Page<PagoPersonalDTO> page = new PageImpl<>(pagos, PageRequest.of(0, 10), pagos.size());

        when(pagoPersonalService.listarPorEstado(eq(estado), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/pago-personal/estado/{estado}", estado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].estado").value("PROCESADO"));
    }

    @Test
    void listarPorRangoFecha_ShouldReturnPagosByDateRange() throws Exception {
        // Given
        LocalDateTime desde = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 1, 31, 23, 59);

        List<PagoPersonalDTO> pagos = List.of(
                new PagoPersonalDTO(1L, 1L, 1L, "TRANSFERENCIA", BigDecimal.valueOf(2500.00),
                                   LocalDateTime.of(2025, 1, 15, 10, 30), "TRX-1", "PROCESADO")
        );
        Page<PagoPersonalDTO> page = new PageImpl<>(pagos, PageRequest.of(0, 10), pagos.size());

        when(pagoPersonalService.listarPorRangoFecha(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/pago-personal/rango-fecha")
                        .param("desde", "2025-01-01T00:00:00")
                        .param("hasta", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].fechaPago").value("2025-01-15T10:30:00"));
    }

    @Test
    void actualizar_ShouldReturnUpdatedPagoPersonal() throws Exception {
        // Given
        Long id = 1L;
        PagoPersonalRequest request = new PagoPersonalRequest(
                1L,
                1L,
                "CHEQUE",
                BigDecimal.valueOf(2800.00),
                LocalDateTime.of(2025, 1, 16, 11, 0),
                "CHK-456",
                "COMPLETADO"
        );

        PagoPersonalDTO response = new PagoPersonalDTO(
                1L,
                1L,
                1L,
                "CHEQUE",
                BigDecimal.valueOf(2800.00),
                LocalDateTime.of(2025, 1, 16, 11, 0),
                "CHK-456",
                "COMPLETADO"
        );

        when(pagoPersonalService.actualizar(eq(id), any(PagoPersonalRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/pago-personal/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.metodoPago").value("CHEQUE"))
                .andExpect(jsonPath("$.monto").value(2800.00))
                .andExpect(jsonPath("$.estado").value("COMPLETADO"));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/pago-personal/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void consolidadoPorEmpleado_ShouldReturnConsolidadoEmpleados() throws Exception {
        // Given
        LocalDateTime desde = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 1, 31, 23, 59);

        // Crear mocks para la interfaz ConsolidadoPagoEmpleadoView
        ConsolidadoPagoEmpleadoView empleado1 = new ConsolidadoPagoEmpleadoView() {
            @Override
            public Long getIdEmpleado() { return 1L; }
            @Override
            public Long getCantidadPagos() { return 2L; }
            @Override
            public BigDecimal getTotalPagado() { return BigDecimal.valueOf(5000.00); }
            @Override
            public BigDecimal getPromedioPago() { return BigDecimal.valueOf(2500.00); }
        };

        ConsolidadoPagoEmpleadoView empleado2 = new ConsolidadoPagoEmpleadoView() {
            @Override
            public Long getIdEmpleado() { return 2L; }
            @Override
            public Long getCantidadPagos() { return 2L; }
            @Override
            public BigDecimal getTotalPagado() { return BigDecimal.valueOf(4500.00); }
            @Override
            public BigDecimal getPromedioPago() { return BigDecimal.valueOf(2250.00); }
        };

        List<ConsolidadoPagoEmpleadoView> consolidado = List.of(empleado1, empleado2);

        when(pagoPersonalService.consolidarPorEmpleado(desde, hasta)).thenReturn(consolidado);

        // When & Then
        mockMvc.perform(get("/api/pago-personal/reportes/consolidado-empleados")
                        .param("desde", "2025-01-01T00:00:00")
                        .param("hasta", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$[1].idEmpleado").value(2L));
    }

    @Test
    void consolidadoPorNomina_ShouldReturnConsolidadoNomina() throws Exception {
        // Given
        List<ConsolidadoPagoNominaDTO> consolidado = List.of(
                new ConsolidadoPagoNominaDTO(1L, 6L, BigDecimal.valueOf(15000.00)),
                new ConsolidadoPagoNominaDTO(2L, 6L, BigDecimal.valueOf(16000.00))
        );

        when(pagoPersonalService.consolidarPorNomina(null, null)).thenReturn(consolidado);

        // When & Then
        mockMvc.perform(get("/api/pago-personal/reportes/consolidado-nominas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idNomina").value(1L))
                .andExpect(jsonPath("$[1].idNomina").value(2L));
    }

    @Test
    void buscarPorRangoFechaEntidad_ShouldReturnPageOfEntities() throws Exception {
        // Given
        LocalDateTime desde = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 1, 31, 23, 59);

        // Crear mocks de las entidades relacionadas
        Empleado empleado = Empleado.builder().idEmpleado(1L).build();
        Nomina nomina = Nomina.builder().idNomina(1L).build();

        List<PagoPersonal> pagos = List.of(
                PagoPersonal.builder()
                        .idPago(1L)
                        .empleado(empleado)
                        .nomina(nomina)
                        .metodoPago(MetodoPago.TRANSFERENCIA)
                        .monto(BigDecimal.valueOf(2500.00))
                        .fechaPago(LocalDateTime.of(2025, 1, 15, 10, 30))
                        .referencia("TRX-1")
                        .estado(EstadoPago.APLICADO)
                        .build()
        );
        Page<PagoPersonal> page = new PageImpl<>(pagos, PageRequest.of(0, 10), pagos.size());

        when(pagoPersonalService.buscarPorRangoFechaEntidad(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/pago-personal/por-fecha")
                        .param("desde", "2025-01-01T00:00:00")
                        .param("hasta", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idPago").value(1L));
    }
}
