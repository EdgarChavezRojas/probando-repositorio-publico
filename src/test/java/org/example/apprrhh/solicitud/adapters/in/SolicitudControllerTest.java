package org.example.apprrhh.solicitud.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.solicitud.application.SolicitudService;
import org.example.apprrhh.solicitud.application.SolicitudAuditoriaService;
import org.example.apprrhh.solicitud.application.dto.EstadisticaEstadoDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudDTO;
import org.example.apprrhh.solicitud.application.dto.SolicitudRequest;
import org.example.apprrhh.solicitud.application.dto.SolicitudAuditoriaResponse;
import org.example.apprrhh.solicitud.domain.EstadoSolicitud;
import org.example.apprrhh.solicitud.domain.TipoSolicitud;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SolicitudController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class SolicitudControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SolicitudService service;

    @MockBean
    private SolicitudAuditoriaService auditoriaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private SolicitudDTO solicitudDTO;
    private SolicitudRequest solicitudRequest;
    private Page<SolicitudDTO> solicitudPage;
    private List<EstadisticaEstadoDTO> estadisticas;
    private List<SolicitudAuditoriaResponse> auditoriaList;

    @BeforeEach
    void setUp() {
        solicitudDTO = new SolicitudDTO(
                1L, 1L, TipoSolicitud.VACACIONES, LocalDate.now(),
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(5),
                EstadoSolicitud.PENDIENTE, "Vacaciones familiares"
        );

        solicitudRequest = new SolicitudRequest(
                1L, TipoSolicitud.VACACIONES, LocalDate.now(),
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(5),
                "Vacaciones familiares"
        );

        solicitudPage = new PageImpl<>(Arrays.asList(solicitudDTO));

        estadisticas = Arrays.asList(
                new EstadisticaEstadoDTO(EstadoSolicitud.PENDIENTE, 5L),
                new EstadisticaEstadoDTO(EstadoSolicitud.APROBADA, 10L)
        );

        auditoriaList = Arrays.asList(
                new SolicitudAuditoriaResponse(1L, 1L, 1L, "VACACIONES", "2024-01-01", "2024-01-02",
                        "2024-01-06", "PENDIENTE", "Vacaciones familiares", "CREATE", null, null,
                        null, LocalDateTime.now(), "admin"),
                new SolicitudAuditoriaResponse(2L, 1L, 1L, "VACACIONES", "2024-01-01", "2024-01-02",
                        "2024-01-06", "APROBADA", "Vacaciones familiares", "UPDATE", "estado",
                        "PENDIENTE", "APROBADA", LocalDateTime.now(), "admin")
        );
    }

    @Test
    void testCrear() throws Exception {
        when(service.crear(any(SolicitudRequest.class))).thenReturn(solicitudDTO);

        mockMvc.perform(post("/api/solicitudes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitudRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSolicitud").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.tipo").value("VACACIONES"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.motivo").value("Vacaciones familiares"));

        verify(service).crear(any(SolicitudRequest.class));
    }

    @Test
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(SolicitudRequest.class))).thenReturn(solicitudDTO);

        mockMvc.perform(put("/api/solicitudes/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitudRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSolicitud").value(1));

        verify(service).actualizar(eq(1L), any(SolicitudRequest.class));
    }

    @Test
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/solicitudes/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(solicitudPage);

        mockMvc.perform(get("/api/solicitudes/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSolicitud").value(1))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    void testListarPorEstado() throws Exception {
        when(service.listarPorEstado(eq(EstadoSolicitud.PENDIENTE), any(Pageable.class))).thenReturn(solicitudPage);

        mockMvc.perform(get("/api/solicitudes/estado/PENDIENTE")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].estado").value("PENDIENTE"));

        verify(service).listarPorEstado(eq(EstadoSolicitud.PENDIENTE), any(Pageable.class));
    }

    @Test
    void testResumenPorTipo() throws Exception {
        List<Object[]> resumen = Arrays.asList(
                new Object[]{"VACACIONES", 10L},
                new Object[]{"PERMISO", 5L}
        );
        when(service.obtenerResumenPorTipo()).thenReturn(resumen);

        mockMvc.perform(get("/api/solicitudes/resumen"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(service).obtenerResumenPorTipo();
    }

    @Test
    void testEstadisticasPorEstado() throws Exception {
        when(service.obtenerEstadisticasPorEstado()).thenReturn(estadisticas);

        mockMvc.perform(get("/api/solicitudes/estadisticas/estado"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"))
                .andExpect(jsonPath("$[0].total").value(5))
                .andExpect(jsonPath("$[1].estado").value("APROBADA"))
                .andExpect(jsonPath("$[1].total").value(10));

        verify(service).obtenerEstadisticasPorEstado();
    }

    @Test
    void testActualizarEstado() throws Exception {
        when(service.actualizarEstado(eq(1L), eq("APROBADA"))).thenReturn(solicitudDTO);

        mockMvc.perform(put("/api/solicitudes/1/estado")
                        .with(csrf())
                        .param("nuevoEstado", "APROBADA"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSolicitud").value(1));

        verify(service).actualizarEstado(eq(1L), eq("APROBADA"));
    }

    @Test
    void testObtenerHistorialAuditoria() throws Exception {
        when(auditoriaService.obtenerAuditoriaPorSolicitud(1L)).thenReturn(auditoriaList);

        mockMvc.perform(get("/api/solicitudes/1/auditoria"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].accion").value("CREATE"))
                .andExpect(jsonPath("$[0].usuarioAuditoria").value("admin"));

        verify(auditoriaService).obtenerAuditoriaPorSolicitud(1L);
    }

    @Test
    void testObtenerHistorialAuditoriaPaginado() throws Exception {
        Page<SolicitudAuditoriaResponse> auditoriaPage = new PageImpl<>(auditoriaList);
        when(auditoriaService.obtenerAuditoriaPorSolicitudConPaginacion(eq(1L), any(Pageable.class))).thenReturn(auditoriaPage);

        mockMvc.perform(get("/api/solicitudes/1/auditoria/paginado")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].accion").value("CREATE"));

        verify(auditoriaService).obtenerAuditoriaPorSolicitudConPaginacion(eq(1L), any(Pageable.class));
    }

    @Test
    void testObtenerAuditoriaPorFechas() throws Exception {
        LocalDateTime desde = LocalDateTime.now().minusDays(7);
        LocalDateTime hasta = LocalDateTime.now();
        when(auditoriaService.obtenerAuditoriaPorFechas(eq(desde), eq(hasta))).thenReturn(auditoriaList);

        mockMvc.perform(get("/api/solicitudes/auditoria")
                        .param("desde", desde.toString())
                        .param("hasta", hasta.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(auditoriaService).obtenerAuditoriaPorFechas(eq(desde), eq(hasta));
    }

    @Test
    void testObtenerAuditoriaPorSolicitudYFechas() throws Exception {
        LocalDateTime desde = LocalDateTime.now().minusDays(7);
        LocalDateTime hasta = LocalDateTime.now();
        when(auditoriaService.obtenerAuditoriaPorSolicitudYFechas(eq(1L), eq(desde), eq(hasta))).thenReturn(auditoriaList);

        mockMvc.perform(get("/api/solicitudes/1/auditoria/fechas")
                        .param("desde", desde.toString())
                        .param("hasta", hasta.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(auditoriaService).obtenerAuditoriaPorSolicitudYFechas(eq(1L), eq(desde), eq(hasta));
    }

    @Test
    void testObtenerAuditoriaPorAccion() throws Exception {
        when(auditoriaService.obtenerAuditoriaPorAccion("CREATE")).thenReturn(auditoriaList);

        mockMvc.perform(get("/api/solicitudes/auditoria/accion")
                        .param("accion", "CREATE"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(auditoriaService).obtenerAuditoriaPorAccion("CREATE");
    }

    @Test
    void testObtenerAuditoriaPorUsuario() throws Exception {
        when(auditoriaService.obtenerAuditoriaPorUsuario("admin")).thenReturn(auditoriaList);

        mockMvc.perform(get("/api/solicitudes/auditoria/usuario")
                        .param("usuario", "admin"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(auditoriaService).obtenerAuditoriaPorUsuario("admin");
    }
}
