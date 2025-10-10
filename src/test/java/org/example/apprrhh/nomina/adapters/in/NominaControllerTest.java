package org.example.apprrhh.nomina.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.nomina.application.NominaService;
import org.example.apprrhh.nomina.application.NominaAuditoriaService;
import org.example.apprrhh.nomina.application.dto.ExportResult;
import org.example.apprrhh.nomina.application.dto.NominaAuditoriaResponse;
import org.example.apprrhh.nomina.application.dto.NominaDTO;
import org.example.apprrhh.nomina.application.dto.NominaRequest;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NominaController.class)
@WithMockUser(roles = "USER")
class NominaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NominaService nominaService;

    @MockBean
    private NominaAuditoriaService nominaAuditoriaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crear_ShouldReturnCreatedNomina() throws Exception {
        // Given
        NominaRequest request = new NominaRequest(
                1L,
                1L,
                "2025-01",
                LocalDate.of(2025, 1, 31),
                1L,
                1L
        );

        NominaDTO response = new NominaDTO(
                1L,
                1L,
                1L,
                "2025-01",
                LocalDate.of(2025, 1, 31),
                "CREADA",
                1L,
                1L
        );

        when(nominaService.crear(any(NominaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/nomina")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idNomina").value(1L))
                .andExpect(jsonPath("$.periodo").value("2025-01"))
                .andExpect(jsonPath("$.estado").value("CREADA"));
    }

    @Test
    void actualizar_ShouldReturnUpdatedNomina() throws Exception {
        // Given
        Long idNomina = 1L;
        NominaRequest request = new NominaRequest(
                1L,
                1L,
                "2025-02",
                LocalDate.of(2025, 2, 28),
                1L,
                1L
        );

        NominaDTO response = new NominaDTO(
                1L,
                1L,
                1L,
                "2025-02",
                LocalDate.of(2025, 2, 28),
                "ACTUALIZADA",
                1L,
                1L
        );

        when(nominaService.actualizar(eq(idNomina), any(NominaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/nomina/{idNomina}", idNomina)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periodo").value("2025-02"))
                .andExpect(jsonPath("$.estado").value("ACTUALIZADA"));
    }

    @Test
    void eliminar_ShouldReturnNoContent() throws Exception {
        // Given
        Long idNomina = 1L;

        // When & Then
        mockMvc.perform(delete("/api/nomina/{idNomina}", idNomina)
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void obtener_ShouldReturnNomina() throws Exception {
        // Given
        Long idNomina = 1L;
        NominaDTO response = new NominaDTO(
                1L,
                1L,
                1L,
                "2025-01",
                LocalDate.of(2025, 1, 31),
                "APROBADA",
                1L,
                1L
        );

        when(nominaService.obtener(idNomina)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/nomina/{idNomina}", idNomina))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idNomina").value(1L))
                .andExpect(jsonPath("$.estado").value("APROBADA"));
    }

    @Test
    void listar_ShouldReturnListOfNominas() throws Exception {
        // Given
        List<NominaDTO> nominas = List.of(
                new NominaDTO(1L, 1L, 1L, "2025-01", LocalDate.of(2025, 1, 31), "APROBADA", 1L, 1L),
                new NominaDTO(2L, 1L, 1L, "2025-02", LocalDate.of(2025, 2, 28), "GENERADA", 1L, 1L)
        );

        when(nominaService.listar()).thenReturn(nominas);

        // When & Then
        mockMvc.perform(get("/api/nomina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].periodo").value("2025-01"))
                .andExpect(jsonPath("$[1].periodo").value("2025-02"));
    }

    @Test
    void buscarPorPeriodo_ShouldReturnNominasByPeriodo() throws Exception {
        // Given
        String periodo = "2025-01";
        List<NominaDTO> nominas = List.of(
                new NominaDTO(1L, 1L, 1L, "2025-01", LocalDate.of(2025, 1, 31), "APROBADA", 1L, 1L)
        );

        when(nominaService.buscarPorPeriodo(periodo)).thenReturn(nominas);

        // When & Then
        mockMvc.perform(get("/api/nomina/search")
                        .param("periodo", periodo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].periodo").value("2025-01"));
    }

    @Test
    void generar_ShouldReturnGeneratedNomina() throws Exception {
        // Given
        Long idNomina = 1L;
        NominaDTO response = new NominaDTO(
                1L,
                1L,
                1L,
                "2025-01",
                LocalDate.of(2025, 1, 31),
                "GENERADA",
                1L,
                1L
        );

        when(nominaService.generar(idNomina)).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/nomina/{idNomina}/generar", idNomina)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("GENERADA"));
    }

    @Test
    void aprobar_ShouldReturnApprovedNomina() throws Exception {
        // Given
        Long idNomina = 1L;
        NominaDTO response = new NominaDTO(
                1L,
                1L,
                1L,
                "2025-01",
                LocalDate.of(2025, 1, 31),
                "APROBADA",
                1L,
                1L
        );

        when(nominaService.aprobar(idNomina)).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/nomina/{idNomina}/aprobar", idNomina)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));
    }

    @Test
    void contabilizar_ShouldReturnContabilizedNomina() throws Exception {
        // Given
        Long idNomina = 1L;
        NominaDTO response = new NominaDTO(
                1L,
                1L,
                1L,
                "2025-01",
                LocalDate.of(2025, 1, 31),
                "CONTABILIZADA",
                1L,
                1L
        );

        when(nominaService.contabilizar(idNomina)).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/nomina/{idNomina}/contabilizar", idNomina)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONTABILIZADA"));
    }

    @Test
    void revertir_ShouldReturnRevertedNomina() throws Exception {
        // Given
        Long idNomina = 1L;
        NominaDTO response = new NominaDTO(
                1L,
                1L,
                1L,
                "2025-01",
                LocalDate.of(2025, 1, 31),
                "REVERTIDA",
                1L,
                1L
        );

        when(nominaService.revertir(idNomina)).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/nomina/{idNomina}/revertir", idNomina)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("REVERTIDA"));
    }

    @Test
    void exportar_ShouldReturnExportedFile() throws Exception {
        // Given
        Long idNomina = 1L;
        String formato = "PDF";
        byte[] fileContent = "Test PDF content".getBytes();
        ExportResult exportResult = new ExportResult("nomina_2025_01.pdf", fileContent, "application/pdf");

        when(nominaService.exportar(idNomina, formato)).thenReturn(exportResult);

        // When & Then
        mockMvc.perform(get("/api/nomina/{idNomina}/exportar", idNomina)
                        .param("formato", formato))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=nomina_2025_01.pdf"))
                .andExpect(header().string("Content-Type", "application/pdf"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerHistorialAuditoria_ShouldReturnAuditHistory() throws Exception {
        // Given
        Long id = 1L;
        List<NominaAuditoriaResponse> historial = List.of(
                new NominaAuditoriaResponse(1L, id, "2025-01", "2025-01-15", "PROCESADA", 1L, 1L, 1L, 1L, "CREATE", "estado", null, "PROCESADA", LocalDateTime.now(), "Usuario1"),
                new NominaAuditoriaResponse(2L, id, "2025-01", "2025-01-15", "PROCESADA", 1L, 1L, 1L, 1L, "UPDATE", "estado", "BORRADOR", "PROCESADA", LocalDateTime.now(), "Usuario2")
        );

        when(nominaAuditoriaService.obtenerAuditoriaPorNomina(id)).thenReturn(historial);

        // When & Then
        mockMvc.perform(get("/api/nomina/{id}/auditoria", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].accion").value("CREATE"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void obtenerHistorialAuditoriaPaginado_ShouldReturnPagedAuditHistory() throws Exception {
        // Given
        Long id = 1L;
        List<NominaAuditoriaResponse> historial = List.of(
                new NominaAuditoriaResponse(1L, id, "2025-01", "2025-01-15", "PROCESADA", 1L, 1L, 1L, 1L, "CREATE", "estado", null, "PROCESADA", LocalDateTime.now(), "Usuario1")
        );
        Page<NominaAuditoriaResponse> page = new PageImpl<>(historial, PageRequest.of(0, 10), historial.size());

        when(nominaAuditoriaService.obtenerAuditoriaPorNominaConPaginacion(eq(id), any(Pageable.class))).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/nomina/{id}/auditoria/paginado", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].accion").value("CREATE"));
    }
}
