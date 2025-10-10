package org.example.apprrhh.anticipoSueldo.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.anticipoSueldo.application.AnticipoSueldoService;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoDTO;
import org.example.apprrhh.anticipoSueldo.application.dto.AnticipoSueldoRequest;
import org.example.apprrhh.anticipoSueldo.domain.EstadoAnticipo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnticipoSueldoController.class)
@WithMockUser(roles = "USER")
class AnticipoSueldoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AnticipoSueldoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;

    @Autowired
    private ObjectMapper objectMapper;

    private AnticipoSueldoDTO anticipoDTO;
    private AnticipoSueldoRequest anticipoRequest;

    @BeforeEach
    void setUp() {
        anticipoDTO = new AnticipoSueldoDTO(
                1L,
                1L,
                "12345678",
                BigDecimal.valueOf(1000),
                LocalDate.now(),
                EstadoAnticipo.PENDIENTE,
                null,
                "Motivo de prueba"
        );

        anticipoRequest = new AnticipoSueldoRequest(
                1L,
                BigDecimal.valueOf(1000),
                "Motivo de prueba"
        );
    }

    @Test
    void crear_DeberiaCrearAnticipo() throws Exception {
        when(service.crear(any(AnticipoSueldoRequest.class))).thenReturn(anticipoDTO);

        mockMvc.perform(post("/api/anticipo-sueldo")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(anticipoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAnticipo").value(1L))
                .andExpect(jsonPath("$.monto").value(1000))
                .andExpect(jsonPath("$.estadoAprobacion").value("PENDIENTE"));

        verify(service).crear(any(AnticipoSueldoRequest.class));
    }

    @Test
    void actualizarEstado_DeberiaActualizarEstado() throws Exception {
        when(service.actualizarEstado(eq(1L), eq(EstadoAnticipo.APROBADO))).thenReturn(anticipoDTO);

        mockMvc.perform(put("/api/anticipo-sueldo/1/estado")
                        .with(csrf())
                        .param("estado", "APROBADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAnticipo").value(1L));

        verify(service).actualizarEstado(eq(1L), eq(EstadoAnticipo.APROBADO));
    }

    @Test
    void actualizar_DeberiaActualizarAnticipo() throws Exception {
        when(service.actualizar(eq(1L), any(AnticipoSueldoRequest.class))).thenReturn(anticipoDTO);

        mockMvc.perform(put("/api/anticipo-sueldo/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(anticipoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAnticipo").value(1L));

        verify(service).actualizar(eq(1L), any(AnticipoSueldoRequest.class));
    }

    @Test
    void listar_DeberiaRetornarAnticiposPaginados() throws Exception {
        Page<AnticipoSueldoDTO> page = new PageImpl<>(Collections.singletonList(anticipoDTO));
        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/anticipo-sueldo")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idAnticipo").value(1L));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void listarPorEmpleado_DeberiaRetornarAnticiposPorEmpleado() throws Exception {
        Page<AnticipoSueldoDTO> page = new PageImpl<>(Collections.singletonList(anticipoDTO));
        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/anticipo-sueldo/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idAnticipo").value(1L));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    void listarPorEstado_DeberiaRetornarAnticiposPorEstado() throws Exception {
        Page<AnticipoSueldoDTO> page = new PageImpl<>(Collections.singletonList(anticipoDTO));
        when(service.listarPorEstado(eq(EstadoAnticipo.PENDIENTE), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/anticipo-sueldo/estado/PENDIENTE")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idAnticipo").value(1L));

        verify(service).listarPorEstado(eq(EstadoAnticipo.PENDIENTE), any(Pageable.class));
    }

    @Test
    void listarPorRango_DeberiaRetornarAnticiposPorRangoFechas() throws Exception {
        Page<AnticipoSueldoDTO> page = new PageImpl<>(Collections.singletonList(anticipoDTO));
        LocalDate desde = LocalDate.now().minusDays(30);
        LocalDate hasta = LocalDate.now();

        when(service.listarPorRangoFechas(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/anticipo-sueldo/rango")
                        .param("desde", desde.toString())
                        .param("hasta", hasta.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idAnticipo").value(1L));

        verify(service).listarPorRangoFechas(eq(desde), eq(hasta), any(Pageable.class));
    }

    @Test
    void generarReporte_DeberiaGenerarReportePDF() throws Exception {
        File tempFile = File.createTempFile("test-report", ".pdf");
        tempFile.deleteOnExit();
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tempFile)) {
            fos.write(new byte[]{1,2,3,4}); // contenido simulado
        }
        when(service.generarReportePDF()).thenReturn(tempFile);

        mockMvc.perform(get("/api/anticipo-sueldo/reportes/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=reporte-anticipos.pdf"))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        verify(service).generarReportePDF();
    }
}
