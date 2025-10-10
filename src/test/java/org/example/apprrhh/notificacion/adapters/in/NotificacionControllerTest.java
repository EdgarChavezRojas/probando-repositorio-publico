package org.example.apprrhh.notificacion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.NotificacionAuditoriaService;
import org.example.apprrhh.notificacion.application.RateLimitingService;
import org.example.apprrhh.notificacion.application.dto.*;
import org.example.apprrhh.notificacion.domain.*;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificacionController.class)
@WithMockUser(roles = "USER")
class NotificacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificacionService notificacionService;

    @MockBean
    private RateLimitingService rateLimitingService;

    @MockBean
    private NotificacionAuditoriaService auditoriaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void enviar_ShouldReturnAcceptedNotificacion() throws Exception {
        // Given
        EnviarNotificacionRequest request = new EnviarNotificacionRequest(
                1L,
                CanalNotificacion.PUSH,
                "Notificación Importante",
                "Tiene una nueva asignación pendiente",
                "{\"tipo\":\"asignacion\",\"id\":123}"
        );

        NotificacionDTO response = new NotificacionDTO(
                1L,
                1L,
                CanalNotificacion.PUSH,
                "Notificación Importante",
                "Tiene una nueva asignación pendiente",
                "{\"tipo\":\"asignacion\",\"id\":123}",
                LocalDateTime.of(2025, 1, 15, 10, 30),
                EstadoNotificacion.ENVIADO
        );

        when(rateLimitingService.isRateLimitExceededForUser(1L)).thenReturn(false);
        when(rateLimitingService.isRateLimitExceededForIp(any())).thenReturn(false);
        when(rateLimitingService.getRemainingForUser(1L)).thenReturn(10);
        when(rateLimitingService.getRemainingForIp(any())).thenReturn(20);
        when(notificacionService.enviar(any(), any(), any(), any())).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/notificaciones")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(header().exists("X-RateLimit-Remaining-User"))
                .andExpect(header().exists("X-RateLimit-Remaining-IP"));
    }

    @Test
    void marcarLeida_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(patch("/api/notificaciones/{id}/leida", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void listarPorEmpleado_ShouldReturnPageOfNotificaciones() throws Exception {
        // Given
        Long idEmpleado = 1L;
        List<NotificacionDTO> notificaciones = List.of(
                new NotificacionDTO(1L, 1L, CanalNotificacion.PUSH, "Título 1", "Mensaje 1", null,
                                   LocalDateTime.of(2025, 1, 15, 10, 30), EstadoNotificacion.ENVIADO),
                new NotificacionDTO(2L, 1L, CanalNotificacion.EMAIL, "Título 2", "Mensaje 2", null,
                                   LocalDateTime.of(2025, 1, 15, 11, 0), EstadoNotificacion.LEIDO)
        );
        Page<NotificacionDTO> page = new PageImpl<>(notificaciones, PageRequest.of(0, 10), notificaciones.size());

        when(notificacionService.listarPorEmpleado(eq(idEmpleado), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/empleado/{idEmpleado}", idEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].canal").value("PUSH"))
                .andExpect(jsonPath("$.content[1].estado").value("LEIDO"));
    }

    @Test
    void listarPorRango_ShouldReturnNotificacionesByDateRange() throws Exception {
        // Given
        LocalDateTime desde = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 1, 31, 23, 59);

        List<NotificacionDTO> notificaciones = List.of(
                new NotificacionDTO(1L, 1L, CanalNotificacion.INAPP, "Notificación en rango", "Mensaje", null,
                                   LocalDateTime.of(2025, 1, 15, 10, 30), EstadoNotificacion.ENVIADO)
        );
        Page<NotificacionDTO> page = new PageImpl<>(notificaciones, PageRequest.of(0, 10), notificaciones.size());

        when(notificacionService.listarPorRango(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/rango")
                        .param("desde", "2025-01-01T00:00:00")
                        .param("hasta", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].canal").value("INAPP"));
    }

    @Test
    void analytics_ShouldReturnAnalyticsByEstado() throws Exception {
        // Given
        Long idEmpleado = 1L;
        Map<EstadoNotificacion, Long> analytics = Map.of(
                EstadoNotificacion.ENVIADO, 5L,
                EstadoNotificacion.LEIDO, 3L,
                EstadoNotificacion.FALLIDO, 1L
        );

        when(notificacionService.analyticsPorEstado(idEmpleado)).thenReturn(analytics);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/analytics/estado/{idEmpleado}", idEmpleado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ENVIADO").value(5))
                .andExpect(jsonPath("$.LEIDO").value(3))
                .andExpect(jsonPath("$.FALLIDO").value(1));
    }

    @Test
    void registrarToken_ShouldReturnCreated() throws Exception {
        // Given
        RegistrarTokenRequest request = new RegistrarTokenRequest(
                1L,
                "fcm_token_12345",
                "ANDROID"
        );

        when(rateLimitingService.isRateLimitExceededForIp(any())).thenReturn(false);

        // When & Then
        mockMvc.perform(post("/api/notificaciones/tokens")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void desactivarToken_ShouldReturnNoContent() throws Exception {
        // Given
        String token = "fcm_token_12345";

        // When & Then
        mockMvc.perform(delete("/api/notificaciones/tokens/{token}", token)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerHistorialNotificacion_ShouldReturnAuditHistory() throws Exception {
        // Given
        Long idNotificacion = 1L;
        List<NotificacionAuditoria> auditoria = List.of(
                NotificacionAuditoria.builder()
                        .idAuditoria(1L)
                        .idNotificacion(idNotificacion)
                        .accion(AccionAuditoria.CREACION)
                        .usuarioId(1L)
                        .usuarioEmail("user@test.com")
                        .ipOrigen("127.0.0.1")
                        .userAgent("user-agent")
                        .detalles("Notificación creada")
                        .build()
        );
        Page<NotificacionAuditoria> page = new PageImpl<>(auditoria, PageRequest.of(0, 10), auditoria.size());

        when(auditoriaService.obtenerHistorialNotificacion(eq(idNotificacion), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/auditoria/notificacion/{idNotificacion}", idNotificacion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerAuditoriaPorUsuario_ShouldReturnUserAudit() throws Exception {
        // Given
        Long usuarioId = 1L;
        List<NotificacionAuditoria> auditoria = List.of(
                NotificacionAuditoria.builder()
                        .idAuditoria(1L)
                        .idNotificacion(1L)
                        .accion(AccionAuditoria.ENVIO_EXITOSO)
                        .usuarioId(usuarioId)
                        .usuarioEmail("user@test.com")
                        .ipOrigen("127.0.0.1")
                        .userAgent("user-agent")
                        .detalles("Envío exitoso")
                        .build()
        );
        Page<NotificacionAuditoria> page = new PageImpl<>(auditoria, PageRequest.of(0, 10), auditoria.size());

        when(auditoriaService.obtenerAuditoriaPorUsuario(eq(usuarioId), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/auditoria/usuario/{usuarioId}", usuarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerAuditoriaPorAccion_ShouldReturnAuditByAction() throws Exception {
        // Given
        AccionAuditoria accion = AccionAuditoria.ENVIO_EXITOSO;
        List<NotificacionAuditoria> auditoria = List.of(
                NotificacionAuditoria.builder()
                        .idAuditoria(1L)
                        .idNotificacion(1L)
                        .accion(accion)
                        .usuarioId(1L)
                        .usuarioEmail("user@test.com")
                        .ipOrigen("127.0.0.1")
                        .userAgent("user-agent")
                        .detalles("Acción ejecutada")
                        .build()
        );
        Page<NotificacionAuditoria> page = new PageImpl<>(auditoria, PageRequest.of(0, 10), auditoria.size());

        when(auditoriaService.obtenerAuditoriaPorAccion(eq(accion), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/auditoria/accion/{accion}", accion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerAuditoriaPorRangoFechas_ShouldReturnAuditByDateRange() throws Exception {
        // Given
        LocalDateTime inicio = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime fin = LocalDateTime.of(2025, 1, 31, 23, 59);

        List<NotificacionAuditoria> auditoria = List.of(
                NotificacionAuditoria.builder()
                        .idAuditoria(1L)
                        .idNotificacion(1L)
                        .accion(AccionAuditoria.CREACION)
                        .usuarioId(1L)
                        .usuarioEmail("user@test.com")
                        .ipOrigen("127.0.0.1")
                        .userAgent("user-agent")
                        .detalles("Auditoría en rango")
                        .build()
        );

        when(auditoriaService.obtenerAuditoriaPorRangoFechas(inicio, fin)).thenReturn(auditoria);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/auditoria/rango")
                        .param("inicio", "2025-01-01T00:00:00")
                        .param("fin", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void contarAccionesDesdeFecha_ShouldReturnActionCount() throws Exception {
        // Given
        AccionAuditoria accion = AccionAuditoria.ENVIO_EXITOSO;
        LocalDateTime desde = LocalDateTime.of(2025, 1, 1, 0, 0);
        long contador = 25L;

        when(auditoriaService.contarAccionesDesdeFecha(accion, desde)).thenReturn(contador);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/auditoria/conteo/{accion}", accion)
                        .param("desde", "2025-01-01T00:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contador").value(25))
                .andExpect(jsonPath("$.accion").value("ENVIO_EXITOSO"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void detectarActividadSospechosa_ShouldReturnSecurityAlerts() throws Exception {
        // Given
        List<AlertaSeguridad> alertas = List.of(
                AlertaSeguridad.builder()
                        .tipo("RATE_LIMIT_EXCEEDED")
                        .descripcion("Usuario excedió límite")
                        .severidad("HIGH")
                        .fechaDeteccion(LocalDateTime.now())
                        .build()
        );

        when(auditoriaService.detectarActividadSospechosa(any(LocalDateTime.class))).thenReturn(alertas);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/auditoria/seguridad/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].tipo").value("RATE_LIMIT_EXCEEDED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerResumenActividad_ShouldReturnActivitySummary() throws Exception {
        // Given
        ResumenActividad resumen = ResumenActividad.builder()
                .notificacionesUltimas24h(100L)
                .exitosUltimas24h(85L)
                .fallosUltimas24h(10L)
                .tokensRegistradosUltimos7Dias(5L)
                .build();

        when(auditoriaService.obtenerResumenActividad()).thenReturn(resumen);

        // When & Then
        mockMvc.perform(get("/api/notificaciones/auditoria/dashboard/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notificacionesUltimas24h").value(100))
                .andExpect(jsonPath("$.exitosUltimas24h").value(85));
    }
}
