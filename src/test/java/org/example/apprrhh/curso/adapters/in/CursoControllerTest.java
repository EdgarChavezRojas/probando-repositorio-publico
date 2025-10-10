package org.example.apprrhh.curso.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.curso.application.CursoService;
import org.example.apprrhh.curso.application.dto.CursoDTO;
import org.example.apprrhh.curso.application.dto.CursoRequest;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CursoController.class)
@WithMockUser(authorities = {"ROLE_USER"})
class CursoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CursoService cursoService;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAll() throws Exception {
        List<CursoDTO> cursos = Arrays.asList(
                new CursoDTO(1L, "Curso Java", "Oracle", "Programación", 40),
                new CursoDTO(2L, "Curso Python", "Python Institute", "Programación", 35)
        );
        Page<CursoDTO> page = new PageImpl<>(cursos);

        when(cursoService.findAll(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/cursos")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idCurso").value(1L))
                .andExpect(jsonPath("$.content[0].titulo").value("Curso Java"))
                .andExpect(jsonPath("$.content[1].titulo").value("Curso Python"));
    }

    @Test
    void testGetById() throws Exception {
        CursoDTO curso = new CursoDTO(1L, "Curso Java", "Oracle", "Programación", 40);

        when(cursoService.findById(1L)).thenReturn(Optional.of(curso));

        mockMvc.perform(get("/api/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCurso").value(1L))
                .andExpect(jsonPath("$.titulo").value("Curso Java"))
                .andExpect(jsonPath("$.proveedor").value("Oracle"));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        when(cursoService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/cursos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreate() throws Exception {
        CursoRequest request = new CursoRequest("Curso Spring", "Spring Team", "Framework", 30);
        CursoDTO response = new CursoDTO(1L, "Curso Spring", "Spring Team", "Framework", 30);

        when(cursoService.create(any(CursoRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/cursos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idCurso").value(1L))
                .andExpect(jsonPath("$.titulo").value("Curso Spring"))
                .andExpect(jsonPath("$.duracionHoras").value(30));
    }

    @Test
    void testUpdate() throws Exception {
        CursoRequest request = new CursoRequest("Curso Spring Actualizado", "Spring Team", "Framework Avanzado", 35);
        CursoDTO response = new CursoDTO(1L, "Curso Spring Actualizado", "Spring Team", "Framework Avanzado", 35);

        when(cursoService.update(eq(1L), any(CursoRequest.class))).thenReturn(Optional.of(response));

        mockMvc.perform(put("/api/cursos/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Curso Spring Actualizado"))
                .andExpect(jsonPath("$.duracionHoras").value(35));
    }

    @Test
    void testUpdateNotFound() throws Exception {
        CursoRequest request = new CursoRequest("Curso Inexistente", "Proveedor", "Categoría", 30);

        when(cursoService.update(eq(999L), any(CursoRequest.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/cursos/999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/cursos/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
