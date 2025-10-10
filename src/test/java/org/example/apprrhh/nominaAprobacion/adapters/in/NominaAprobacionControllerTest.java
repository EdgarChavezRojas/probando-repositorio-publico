package org.example.apprrhh.nominaAprobacion.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.nominaAprobacion.application.NominaAprobacionService;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionDTO;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionRequest;
import org.example.apprrhh.nominaAprobacion.application.dto.NominaAprobacionUpdateRequest;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NominaAprobacionController.class)
@WithMockUser(roles = "USER")
class NominaAprobacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NominaAprobacionService nominaAprobacionService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedNominaAprobacion() throws Exception {
        // Given
        NominaAprobacionRequest request = new NominaAprobacionRequest(
                1L,
                1L,
                1L,
                "APROBADA",
                "Aprobación conforme a los criterios establecidos"
        );

        NominaAprobacionDTO response = new NominaAprobacionDTO(
                1L,
                1L,
                1L,
                1L,
                "APROBADA",
                LocalDateTime.of(2025, 1, 15, 10, 30),
                "Aprobación conforme a los criterios establecidos"
        );

        when(nominaAprobacionService.crear(any(NominaAprobacionRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/nomina-aprobacion")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAprob").value(1L))
                .andExpect(jsonPath("$.idNomina").value(1L))
                .andExpect(jsonPath("$.decision").value("APROBADA"))
                .andExpect(jsonPath("$.comentario").value("Aprobación conforme a los criterios establecidos"));
    }

    @Test
    void actualizar_ShouldReturnUpdatedNominaAprobacion() throws Exception {
        // Given
        Long id = 1L;
        NominaAprobacionUpdateRequest request = new NominaAprobacionUpdateRequest(
                "RECHAZADA",
                "Se requieren correcciones en los cálculos"
        );

        NominaAprobacionDTO response = new NominaAprobacionDTO(
                1L,
                1L,
                1L,
                1L,
                "RECHAZADA",
                LocalDateTime.of(2025, 1, 15, 11, 0),
                "Se requieren correcciones en los cálculos"
        );

        when(nominaAprobacionService.actualizar(eq(id), any(NominaAprobacionUpdateRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/nomina-aprobacion/{id}", id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("RECHAZADA"))
                .andExpect(jsonPath("$.comentario").value("Se requieren correcciones en los cálculos"));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long id = 1L;

        // When & Then
        mockMvc.perform(delete("/api/nomina-aprobacion/{id}", id)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void obtener_ShouldReturnNominaAprobacion() throws Exception {
        // Given
        Long id = 1L;
        NominaAprobacionDTO response = new NominaAprobacionDTO(
                1L,
                1L,
                1L,
                1L,
                "APROBADA",
                LocalDateTime.of(2025, 1, 15, 10, 30),
                "Aprobación inicial"
        );

        when(nominaAprobacionService.obtenerPorId(id)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/nomina-aprobacion/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAprob").value(1L))
                .andExpect(jsonPath("$.decision").value("APROBADA"));
    }

    @Test
    void listar_ShouldReturnPageOfNominaAprobaciones() throws Exception {
        // Given
        List<NominaAprobacionDTO> aprobaciones = List.of(
                new NominaAprobacionDTO(1L, 1L, 1L, 1L, "APROBADA", LocalDateTime.of(2025, 1, 15, 10, 30), "Aprobada"),
                new NominaAprobacionDTO(2L, 2L, 1L, 2L, "RECHAZADA", LocalDateTime.of(2025, 1, 15, 11, 0), "Rechazada")
        );
        Page<NominaAprobacionDTO> page = new PageImpl<>(aprobaciones, PageRequest.of(0, 10), aprobaciones.size());

        when(nominaAprobacionService.listar(any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/nomina-aprobacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].decision").value("APROBADA"))
                .andExpect(jsonPath("$.content[1].decision").value("RECHAZADA"));
    }

    @Test
    void listarPorNomina_ShouldReturnAprobacionesByNomina() throws Exception {
        // Given
        Long idNomina = 1L;
        List<NominaAprobacionDTO> aprobaciones = List.of(
                new NominaAprobacionDTO(1L, 1L, 1L, 1L, "APROBADA", LocalDateTime.of(2025, 1, 15, 10, 30), "Primera aprobación"),
                new NominaAprobacionDTO(2L, 1L, 2L, 2L, "APROBADA", LocalDateTime.of(2025, 1, 15, 11, 0), "Segunda aprobación")
        );
        Page<NominaAprobacionDTO> page = new PageImpl<>(aprobaciones, PageRequest.of(0, 10), aprobaciones.size());

        when(nominaAprobacionService.listarPorNomina(eq(idNomina), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/nomina-aprobacion/nomina/{idNomina}", idNomina))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idNomina").value(1L))
                .andExpect(jsonPath("$.content[1].idNomina").value(1L));
    }

    @Test
    void filtrarPorUsuarioYFecha_ShouldReturnFilteredAprobaciones() throws Exception {
        // Given
        Long idUsuario = 1L;
        LocalDateTime desde = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2025, 1, 31, 23, 59);

        List<NominaAprobacionDTO> aprobaciones = List.of(
                new NominaAprobacionDTO(1L, 1L, 1L, 1L, "APROBADA", LocalDateTime.of(2025, 1, 15, 10, 30), "Aprobada por usuario")
        );
        Page<NominaAprobacionDTO> page = new PageImpl<>(aprobaciones, PageRequest.of(0, 10), aprobaciones.size());

        when(nominaAprobacionService.filtrarPorUsuarioYFecha(eq(idUsuario), eq(desde), eq(hasta), any(Pageable.class)))
                .thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/nomina-aprobacion/usuario/{idUsuario}/filtro-fecha", idUsuario)
                        .param("desde", "2025-01-01T00:00:00")
                        .param("hasta", "2025-01-31T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idUsuario").value(1L))
                .andExpect(jsonPath("$.content[0].decision").value("APROBADA"));
    }

    @Test
    void filtrarPorUsuarioYFecha_WithoutDates_ShouldReturnFilteredAprobaciones() throws Exception {
        // Given
        Long idUsuario = 1L;

        List<NominaAprobacionDTO> aprobaciones = List.of(
                new NominaAprobacionDTO(1L, 1L, 1L, 1L, "APROBADA", LocalDateTime.of(2025, 1, 15, 10, 30), "Aprobada por usuario")
        );
        Page<NominaAprobacionDTO> page = new PageImpl<>(aprobaciones, PageRequest.of(0, 10), aprobaciones.size());

        when(nominaAprobacionService.filtrarPorUsuarioYFecha(eq(idUsuario), eq(null), eq(null), any(Pageable.class)))
                .thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/nomina-aprobacion/usuario/{idUsuario}/filtro-fecha", idUsuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idUsuario").value(1L));
    }
}
