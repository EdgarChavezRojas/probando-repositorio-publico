package org.example.apprrhh.documento.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.documento.application.DocumentoService;
import org.example.apprrhh.documento.application.DocumentoAuditoriaService;
import org.example.apprrhh.documento.application.dto.DocumentoDTO;
import org.example.apprrhh.documento.application.dto.DocumentoRequest;
import org.example.apprrhh.documento.domain.TipoDocumento;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentoController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class DocumentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DocumentoService service;

    @MockBean
    private DocumentoAuditoriaService auditoriaService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCrear() throws Exception {
        DocumentoRequest request = new DocumentoRequest(1L, TipoDocumento.CONTRATO, "/path/to/doc");
        DocumentoDTO response = new DocumentoDTO(1L, 1L, TipoDocumento.CONTRATO, "/path/to/doc", LocalDateTime.now());

        when(service.crear(any(DocumentoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/documentos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDocumento").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L))
                .andExpect(jsonPath("$.tipo").value("CONTRATO"));
    }

    @Test
    void testObtener() throws Exception {
        DocumentoDTO response = new DocumentoDTO(1L, 1L, TipoDocumento.CONTRATO, "/path/to/doc", LocalDateTime.now());

        when(service.obtener(1L)).thenReturn(response);

        mockMvc.perform(get("/api/documentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDocumento").value(1L))
                .andExpect(jsonPath("$.idEmpleado").value(1L));
    }

    @Test
    void testActualizar() throws Exception {
        DocumentoRequest request = new DocumentoRequest(1L, TipoDocumento.CONTRATO, "/path/to/updated/doc");
        DocumentoDTO response = new DocumentoDTO(1L, 1L, TipoDocumento.CONTRATO, "/path/to/updated/doc", LocalDateTime.now());

        when(service.actualizar(eq(1L), any(DocumentoRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/documentos/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ruta").value("/path/to/updated/doc"));
    }

    @Test
    void testEliminar() throws Exception {
        mockMvc.perform(delete("/api/documentos/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void testListarPorEmpleado() throws Exception {
        List<DocumentoDTO> documentos = Arrays.asList(
                new DocumentoDTO(1L, 1L, TipoDocumento.CONTRATO, "/path/to/doc1", LocalDateTime.now()),
                new DocumentoDTO(2L, 1L, TipoDocumento.CERTIFICADO, "/path/to/doc2", LocalDateTime.now())
        );
        Page<DocumentoDTO> page = new PageImpl<>(documentos);

        when(service.listarPorEmpleado(eq(1L), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/documentos/empleado/1")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1L))
                .andExpect(jsonPath("$.content[1].tipo").value("CERTIFICADO"));
    }

    @Test
    void testListarPorTipo() throws Exception {
        List<DocumentoDTO> documentos = List.of(
                new DocumentoDTO(1L, 1L, TipoDocumento.CONTRATO, "/path/to/doc", LocalDateTime.now())
        );
        Page<DocumentoDTO> page = new PageImpl<>(documentos);

        when(service.listarPorTipo(eq(TipoDocumento.CONTRATO), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/documentos/tipo/CONTRATO")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tipo").value("CONTRATO"));
    }

    @Test
    void testObtenerPorId() throws Exception {
        DocumentoDTO response = new DocumentoDTO(1L, 1L, TipoDocumento.CONTRATO, "/path/to/doc", LocalDateTime.now());

        when(service.obtenerPorId(eq(1L), eq(1L), eq("USER"))).thenReturn(response);

        mockMvc.perform(get("/api/documentos/1/detalle")
                .param("usuarioId", "1")
                .param("rol", "USER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDocumento").value(1L));
    }

    @Test
    void testListar() throws Exception {
        List<DocumentoDTO> documentos = List.of(
                new DocumentoDTO(1L, 1L, TipoDocumento.CONTRATO, "/path/to/doc", LocalDateTime.now())
        );
        Page<DocumentoDTO> page = new PageImpl<>(documentos);

        when(service.listar(eq(1L), eq("USER"), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/documentos")
                .param("usuarioId", "1")
                .param("rol", "USER")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }
}
