package org.example.apprrhh.analisisSentimiento.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.analisisSentimiento.application.AnalisisSentimientoService;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoRequest;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;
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

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AnalisisSentimientoController.class)
@WithMockUser(roles = "USER")
class AnalisisSentimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AnalisisSentimientoService service;

    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;

    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;

    @Autowired
    private ObjectMapper objectMapper;

    private AnalisisSentimientoDTO analisisDTO;
    private AnalisisSentimientoRequest analisisRequest;
    private AnalisisSentimiento analisis;

    @BeforeEach
    void setUp() {
        analisisDTO = new AnalisisSentimientoDTO(
                1L,
                1L,
                OrigenSentimiento.ANONIMO,
                "Texto de prueba",
                0.85,
                LocalDateTime.now()
        );

        analisisRequest = new AnalisisSentimientoRequest(
                1L,
                OrigenSentimiento.ANONIMO,
                "Texto de prueba",
                0.85
        );

        analisis = new AnalisisSentimiento();
        // Configuración básica del análisis
    }

    @Test
    void crear_DeberiaCrearAnalisis() throws Exception {
        when(service.crear(any(AnalisisSentimientoRequest.class))).thenReturn(analisisDTO);

        mockMvc.perform(post("/api/analisis-sentimiento")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(analisisRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idSent").value(1L))
                .andExpect(jsonPath("$.texto").value("Texto de prueba"))
                .andExpect(jsonPath("$.score").value(0.85));

        verify(service).crear(any(AnalisisSentimientoRequest.class));
    }

    @Test
    void actualizar_DeberiaActualizarAnalisis() throws Exception {
        when(service.actualizar(eq(1L), any(AnalisisSentimientoRequest.class))).thenReturn(analisisDTO);

        mockMvc.perform(put("/api/analisis-sentimiento/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(analisisRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idSent").value(1L));

        verify(service).actualizar(eq(1L), any(AnalisisSentimientoRequest.class));
    }

    @Test
    void eliminar_DeberiaEliminarAnalisis() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/analisis-sentimiento/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void listar_DeberiaRetornarAnalisisPaginados() throws Exception {
        Page<AnalisisSentimientoDTO> page = new PageImpl<>(Collections.singletonList(analisisDTO));
        when(service.listar(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/analisis-sentimiento")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idSent").value(1L));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void listarPorEmpleado_DeberiaRetornarAnalisisPorEmpleado() throws Exception {
        Page<AnalisisSentimientoDTO> page = new PageImpl<>(Collections.singletonList(analisisDTO));
        when(service.listarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/analisis-sentimiento/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idSent").value(1L));

        verify(service).listarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    void estadisticasPorOrigen_DeberiaRetornarEstadisticas() throws Exception {
        List<Object[]> estadisticas = Collections.singletonList(new Object[]{"TEST", 5});
        when(service.estadisticasPorOrigen()).thenReturn(estadisticas);

        mockMvc.perform(get("/api/analisis-sentimiento/estadisticas/origen"))
                .andExpect(status().isOk());

        verify(service).estadisticasPorOrigen();
    }

    @Test
    void tendenciaDiaria_DeberiaRetornarTendencia() throws Exception {
        List<Object[]> tendencia = Collections.singletonList(new Object[]{"2023-10-01", 3});
        when(service.tendenciaDiaria()).thenReturn(tendencia);

        mockMvc.perform(get("/api/analisis-sentimiento/estadisticas/tendencia"))
                .andExpect(status().isOk());

        verify(service).tendenciaDiaria();
    }

    @Test
    void obtenerPorOrigen_DeberiaRetornarAnalisisPorOrigen() throws Exception {
        Page<AnalisisSentimiento> page = new PageImpl<>(Collections.singletonList(analisis));
        when(service.obtenerPorOrigen(eq("TEST"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/analisis-sentimiento/origen/TEST")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(service).obtenerPorOrigen(eq("TEST"), any(Pageable.class));
    }

    @Test
    void obtenerPorRangoFechas_DeberiaRetornarAnalisisPorRango() throws Exception {
        Page<AnalisisSentimiento> page = new PageImpl<>(Collections.singletonList(analisis));
        LocalDateTime desde = LocalDateTime.now().minusDays(1);
        LocalDateTime hasta = LocalDateTime.now();

        when(service.obtenerPorRangoFechas(any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/analisis-sentimiento/rango")
                        .param("desde", desde.toString())
                        .param("hasta", hasta.toString())
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(service).obtenerPorRangoFechas(any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class));
    }


}
