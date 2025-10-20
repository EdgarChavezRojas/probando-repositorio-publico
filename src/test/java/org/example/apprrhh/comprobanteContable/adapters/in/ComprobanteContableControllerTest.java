package org.example.apprrhh.comprobanteContable.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.comprobanteContable.application.ComprobanteContableService;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableDTO;
import org.example.apprrhh.comprobanteContable.application.dto.ComprobanteContableRequest;
import org.example.apprrhh.comprobanteContable.domain.EstadoComprobante;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ComprobanteContableController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class ComprobanteContableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ComprobanteContableService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        ComprobanteContableRequest request = new ComprobanteContableRequest(1L, "COMP001", LocalDate.now(), BigDecimal.valueOf(1000), BigDecimal.valueOf(1000), "BORRADOR");
        ComprobanteContableDTO response = new ComprobanteContableDTO(1L, 1L, "COMP001", LocalDate.now(), BigDecimal.valueOf(1000), BigDecimal.valueOf(1000), EstadoComprobante.BORRADOR, null);

        when(service.crear(any(ComprobanteContableRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/comprobante-contable")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idComprobante").value(1L))
                .andExpect(jsonPath("$.numero").value("COMP001"))
                .andExpect(jsonPath("$.estado").value("BORRADOR"));
    }

    @Test
    void testActualizar() throws Exception {
        ComprobanteContableRequest request = new ComprobanteContableRequest(1L, "COMP002", LocalDate.now(), BigDecimal.valueOf(1500), BigDecimal.valueOf(1500), "EMITIDO");
        ComprobanteContableDTO response = new ComprobanteContableDTO(1L, 1L, "COMP002", LocalDate.now(), BigDecimal.valueOf(1500), BigDecimal.valueOf(1500), EstadoComprobante.EMITIDO, null);

        when(service.actualizar(eq(1L), any(ComprobanteContableRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/comprobante-contable/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("COMP002"))
                .andExpect(jsonPath("$.totalDebito").value(1500));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/comprobante-contable/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void testListar() throws Exception {
        List<ComprobanteContableDTO> comprobantes = Arrays.asList(
                new ComprobanteContableDTO(1L, 1L, "COMP001", LocalDate.now(), BigDecimal.valueOf(1000), BigDecimal.valueOf(1000), EstadoComprobante.BORRADOR, null),
                new ComprobanteContableDTO(2L, 2L, "COMP002", LocalDate.now(), BigDecimal.valueOf(2000), BigDecimal.valueOf(2000), EstadoComprobante.EMITIDO, null)
        );
        Page<ComprobanteContableDTO> page = new PageImpl<>(comprobantes);

        when(service.listar(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/comprobante-contable")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idComprobante").value(1L))
                .andExpect(jsonPath("$.content[1].estado").value("EMITIDO"));
    }

    @Test
    void testFiltrarPorEstado() throws Exception {
        List<ComprobanteContableDTO> comprobantes = List.of(
                new ComprobanteContableDTO(1L, 1L, "COMP001", LocalDate.now(), BigDecimal.valueOf(1000), BigDecimal.valueOf(1000), EstadoComprobante.BORRADOR, null)
        );
        Page<ComprobanteContableDTO> page = new PageImpl<>(comprobantes);

        when(service.filtrarPorEstado(eq(EstadoComprobante.BORRADOR), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/comprobante-contable/estado/BORRADOR")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].estado").value("BORRADOR"));
    }

    @Test
    void testFiltrarPorFecha() throws Exception {
        List<ComprobanteContableDTO> comprobantes = List.of(
                new ComprobanteContableDTO(1L, 1L, "COMP001", LocalDate.now(), BigDecimal.valueOf(1000), BigDecimal.valueOf(1000), EstadoComprobante.BORRADOR, null)
        );
        Page<ComprobanteContableDTO> page = new PageImpl<>(comprobantes);

        when(service.filtrarPorFecha(any(LocalDate.class), any(LocalDate.class), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/comprobante-contable/fecha")
                .param("desde", "2024-01-01")
                .param("hasta", "2024-12-31")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testObtenerPorNomina() throws Exception {
        List<ComprobanteContableDTO> comprobantes = List.of(
                new ComprobanteContableDTO(1L, 1L, "COMP001", LocalDate.now(), BigDecimal.valueOf(1000), BigDecimal.valueOf(1000), EstadoComprobante.BORRADOR, null)
        );
        Page<ComprobanteContableDTO> page = new PageImpl<>(comprobantes);

        when(service.filtrarPorNomina(eq(1L), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/comprobante-contable/nomina/1")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idNomina").value(1L));
    }

    @Test
    void testRevertir() throws Exception {
        ComprobanteContableDTO response = new ComprobanteContableDTO(1L, 1L, "COMP001", LocalDate.now(), BigDecimal.valueOf(1000), BigDecimal.valueOf(1000), EstadoComprobante.ANULADO, null);

        when(service.revertir(1L)).thenReturn(response);

        mockMvc.perform(post("/api/comprobante-contable/1/revertir")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ANULADO"));
    }

    @Test
    void testExportarPdfPorNomina() throws Exception {
        byte[] pdfBytes = "PDF-DUMMY-CONTENT".getBytes();
        when(service.exportarComprobantesPorNomina(eq(1L), any(PageRequest.class))).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/comprobante-contable/nomina/1/pdf")
                .param("page", "0")
                .param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=comprobantes_nomina_1.pdf"))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(content().bytes(pdfBytes));
    }
}
