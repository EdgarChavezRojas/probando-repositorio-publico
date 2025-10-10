package org.example.apprrhh.tipoEgreso.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.tipoEgreso.application.TipoEgresoService;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoDTO;
import org.example.apprrhh.tipoEgreso.application.dto.TipoEgresoRequest;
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

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TipoEgresoController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class TipoEgresoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TipoEgresoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private TipoEgresoDTO tipoEgresoDTO;
    private TipoEgresoRequest tipoEgresoRequest;
    private Page<TipoEgresoDTO> tipoEgresoPage;

    @BeforeEach
    void setUp() {
        tipoEgresoDTO = new TipoEgresoDTO(
                1L, "Renuncia", "Renuncia voluntaria del empleado"
        );

        tipoEgresoRequest = new TipoEgresoRequest(
                "Renuncia", "Renuncia voluntaria del empleado"
        );

        tipoEgresoPage = new PageImpl<>(Arrays.asList(tipoEgresoDTO));
    }

    @Test
    void testCreate() throws Exception {
        when(service.create(any(TipoEgresoRequest.class))).thenReturn(tipoEgresoDTO);

        mockMvc.perform(post("/api/tipo-egreso")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoEgresoRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoEg").value(1))
                .andExpect(jsonPath("$.nombre").value("Renuncia"))
                .andExpect(jsonPath("$.descripcion").value("Renuncia voluntaria del empleado"));

        verify(service).create(any(TipoEgresoRequest.class));
    }

    @Test
    void testFindById() throws Exception {
        when(service.findById(1L)).thenReturn(tipoEgresoDTO);

        mockMvc.perform(get("/api/tipo-egreso/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoEg").value(1))
                .andExpect(jsonPath("$.nombre").value("Renuncia"));

        verify(service).findById(1L);
    }

    @Test
    void testFindAll() throws Exception {
        when(service.findAll(any(Pageable.class))).thenReturn(tipoEgresoPage);

        mockMvc.perform(get("/api/tipo-egreso")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idTipoEg").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Renuncia"));

        verify(service).findAll(any(Pageable.class));
    }

    @Test
    void testUpdate() throws Exception {
        when(service.update(eq(1L), any(TipoEgresoRequest.class))).thenReturn(tipoEgresoDTO);

        mockMvc.perform(put("/api/tipo-egreso/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tipoEgresoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idTipoEg").value(1));

        verify(service).update(eq(1L), any(TipoEgresoRequest.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/tipo-egreso/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
