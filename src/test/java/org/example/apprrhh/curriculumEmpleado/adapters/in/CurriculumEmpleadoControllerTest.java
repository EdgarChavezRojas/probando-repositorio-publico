package org.example.apprrhh.curriculumEmpleado.adapters.in;

import org.example.apprrhh.curriculumEmpleado.application.CurriculumEmpleadoService;
import org.example.apprrhh.curriculumEmpleado.application.dto.CurriculumEmpleadoDTO;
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

@WebMvcTest(CurriculumEmpleadoController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class CurriculumEmpleadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurriculumEmpleadoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Test
    void testUpload() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "cv.pdf", "application/pdf", "PDF content".getBytes());
        CurriculumEmpleadoDTO response = new CurriculumEmpleadoDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", null);

        when(service.crearDesdeUpload(eq(1L), any(), eq("v1"))).thenReturn(response);

        mockMvc.perform(multipart("/api/curriculum-empleado/upload")
                .file(file)
                .param("idEmpleado", "1")
                .param("modelo", "v1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCvEmp").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void testObtener() throws Exception {
        CurriculumEmpleadoDTO response = new CurriculumEmpleadoDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", null);

        when(service.obtener(eq(1L), eq(false))).thenReturn(response);

        mockMvc.perform(get("/api/curriculum-empleado/1")
                .param("includePdf", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCvEmp").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L));
    }

    @Test
    void testObtenerConPdf() throws Exception {
        String pdfBase64 = "base64pdfcontent";
        CurriculumEmpleadoDTO response = new CurriculumEmpleadoDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", pdfBase64);

        when(service.obtener(eq(1L), eq(true))).thenReturn(response);

        mockMvc.perform(get("/api/curriculum-empleado/1")
                .param("includePdf", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCvEmp").value(1L))
                .andExpect(jsonPath("$.pdfBase64").exists());
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        List<CurriculumEmpleadoDTO> curriculums = Arrays.asList(
                new CurriculumEmpleadoDTO(1L, 1L, "/path/to/cv1", "Texto CV 1", LocalDate.now(), 1, true, 1024L, "hash123", null),
                new CurriculumEmpleadoDTO(2L, 1L, "/path/to/cv2", "Texto CV 2", LocalDate.now().minusDays(1), 2, false, 2048L, "hash456", null)
        );

        when(service.listarPorEmpleado(eq(1L), eq(false))).thenReturn(curriculums);

        mockMvc.perform(get("/api/curriculum-empleado/empleado/1")
                .param("includePdf", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].idCvEmp").value(1L))
                .andExpect(jsonPath("$[0].activo").value(true))
                .andExpect(jsonPath("$[1].activo").value(false));
    }

    @Test
    void testObtenerActivo() throws Exception {
        CurriculumEmpleadoDTO response = new CurriculumEmpleadoDTO(1L, 1L, "/path/to/cv", "Texto extraído del CV", LocalDate.now(), 1, true, 1024L, "hash123", null);

        when(service.obtenerActivoPorEmpleado(eq(1L), eq(false))).thenReturn(response);

        mockMvc.perform(get("/api/curriculum-empleado/empleado/1/activo")
                .param("includePdf", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCvEmp").value(1L))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/curriculum-empleado/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
