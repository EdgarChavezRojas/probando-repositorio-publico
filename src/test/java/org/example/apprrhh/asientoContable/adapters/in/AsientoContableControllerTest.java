package org.example.apprrhh.asientoContable.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.asientoContable.application.AsientoContableService;
import org.example.apprrhh.asientoContable.application.dto.AsientoContableDTO;
import org.example.apprrhh.asientoContable.application.dto.AsientoContableRequest;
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

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AsientoContableController.class)
@WithMockUser(roles = "USER")
class AsientoContableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AsientoContableService service;

    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private AsientoContableDTO asientoDTO;
    private AsientoContableRequest asientoRequest;

    @BeforeEach
    void setUp() {
        asientoDTO = new AsientoContableDTO(
                1L,
                "123456",
                BigDecimal.valueOf(1000),
                BigDecimal.ZERO,
                "Asiento de prueba",
                1L
        );

        asientoRequest = new AsientoContableRequest(
                "123456",
                BigDecimal.valueOf(1000),
                BigDecimal.ZERO,
                "Asiento de prueba",
                1L
        );
    }

    @Test
    void crear_DeberiaCrearAsiento() throws Exception {
        when(service.crear(any(AsientoContableRequest.class))).thenReturn(asientoDTO);

        mockMvc.perform(post("/api/asiento-contable")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(asientoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAsientoContable").value(1L))
                .andExpect(jsonPath("$.cuenta").value("123456"))
                .andExpect(jsonPath("$.glosa").value("Asiento de prueba"))
                .andExpect(jsonPath("$.debe").value(1000));

        verify(service).crear(any(AsientoContableRequest.class));
    }

    @Test
    void actualizar_DeberiaActualizarAsiento() throws Exception {
        when(service.actualizar(eq(1L), any(AsientoContableRequest.class))).thenReturn(asientoDTO);

        mockMvc.perform(put("/api/asiento-contable/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(asientoRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAsientoContable").value(1L));

        verify(service).actualizar(eq(1L), any(AsientoContableRequest.class));
    }

    @Test
    void obtener_DeberiaRetornarAsientoPorId() throws Exception {
        when(service.obtenerPorId(1L)).thenReturn(asientoDTO);

        mockMvc.perform(get("/api/asiento-contable/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAsientoContable").value(1L))
                .andExpect(jsonPath("$.cuenta").value("123456"));

        verify(service).obtenerPorId(1L);
    }

    @Test
    void eliminar_DeberiaEliminarAsiento() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/asiento-contable/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void listarPorComprobante_DeberiaRetornarAsientosPorComprobante() throws Exception {
        Page<AsientoContableDTO> page = new PageImpl<>(Collections.singletonList(asientoDTO));
        when(service.listarPorComprobante(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/asiento-contable/comprobante/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idAsientoContable").value(1L));

        verify(service).listarPorComprobante(eq(1L), any(Pageable.class));
    }

    @Test
    void exportarPdf_DeberiaExportarAsientosPDF() throws Exception {
        byte[] pdfBytes = "PDF content".getBytes();
        when(service.exportarPdfPorComprobante(eq(1L), any(Pageable.class))).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/asiento-contable/comprobante/1/exportar-pdf")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                    "inline; filename=\"comprobante-1-asientos.pdf\""));

        verify(service).exportarPdfPorComprobante(eq(1L), any(Pageable.class));
    }
}
