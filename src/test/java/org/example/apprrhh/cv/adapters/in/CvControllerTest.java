package org.example.apprrhh.cv.adapters.in;

import org.example.apprrhh.cv.application.CvService;
import org.example.apprrhh.cv.application.dto.CvDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CvController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class CvControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CvService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Test
    void testUpload() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", "PDF content".getBytes());
        CvDTO response = new CvDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", "cv.pdf", null);

        when(service.crearDesdeUpload(eq(1L), any(), eq("v1"))).thenReturn(response);

        mockMvc.perform(multipart("/api/cv/upload")
                .file(file)
                .param("idCandidato", "1")
                .param("modelo", "v1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCv").value(1L))
                .andExpect(jsonPath("$.idCandidato").value(1L))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void testObtener() throws Exception {
        CvDTO response = new CvDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", "cv.pdf", null);

        when(service.obtener(eq(1L), eq(false))).thenReturn(response);

        mockMvc.perform(get("/api/cv/1")
                .param("includePdf", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCv").value(1L))
                .andExpect(jsonPath("$.idCandidato").value(1L));
    }

    @Test
    void testObtenerConPdf() throws Exception {
        String pdfBase64 = "base64pdfcontent";
        CvDTO response = new CvDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", "cv.pdf", pdfBase64);

        when(service.obtener(eq(1L), eq(true))).thenReturn(response);

        mockMvc.perform(get("/api/cv/1")
                .param("includePdf", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCv").value(1L))
                .andExpect(jsonPath("$.contenidoPdfBase64").exists());
    }

    @Test
    void testListarPorCandidato() throws Exception {
        List<CvDTO> cvs = Arrays.asList(
                new CvDTO(1L, 1L, "/path/to/cv1", "Texto CV 1", LocalDate.now(), 1, true, 1024L, "hash123", "cv1.pdf", null),
                new CvDTO(2L, 1L, "/path/to/cv2", "Texto CV 2", LocalDate.now().minusDays(1), 2, false, 2048L, "hash456", "cv2.pdf", null)
        );

        when(service.listarPorCandidato(eq(1L), eq(false))).thenReturn(cvs);

        mockMvc.perform(get("/api/cv/candidato/1")
                .param("includePdf", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idCv").value(1L))
                .andExpect(jsonPath("$[0].activo").value(true))
                .andExpect(jsonPath("$[1].activo").value(false));
    }

    @Test
    void testActivo() throws Exception {
        CvDTO response = new CvDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", "cv.pdf", null);

        when(service.obtenerActivoPorCandidato(eq(1L), eq(false))).thenReturn(response);

        mockMvc.perform(get("/api/cv/candidato/1/activo")
                .param("includePdf", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCv").value(1L))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void testReprocesar() throws Exception {
        mockMvc.perform(post("/api/cv/1/embeddings/reprocesar")
                .param("modelo", "v1")
                .with(csrf()))
                .andExpect(status().isAccepted());
    }
}
