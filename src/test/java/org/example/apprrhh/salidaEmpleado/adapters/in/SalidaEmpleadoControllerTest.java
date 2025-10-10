package org.example.apprrhh.salidaEmpleado.adapters.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.apprrhh.salidaEmpleado.application.SalidaEmpleadoService;
import org.example.apprrhh.salidaEmpleado.application.dto.ConsolidadoAutorizadorDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoDTO;
import org.example.apprrhh.salidaEmpleado.application.dto.SalidaEmpleadoRequest;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SalidaEmpleadoController.class)
@WithMockUser(username = "admin", roles = {"ADMIN"})
class SalidaEmpleadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SalidaEmpleadoService service;
    @MockBean
    private org.example.apprrhh.LogSistema.application.LogSistemaService logSistemaService;
    @MockBean
    private org.example.apprrhh.notificacion.infrastructure.AlertingService alertingService;
    @Autowired
    private ObjectMapper objectMapper;

    private SalidaEmpleadoDTO salidaDTO;
    private SalidaEmpleadoRequest salidaRequest;
    private Page<SalidaEmpleadoDTO> salidaPage;
    private List<ConsolidadoAutorizadorDTO> consolidadoList;

    @BeforeEach
    void setUp() {
        salidaDTO = new SalidaEmpleadoDTO(
                1L, 1L, "12345678", 1L, "Cita médica",
                LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(11, 0), 1L, "Admin User"
        );

        salidaRequest = new SalidaEmpleadoRequest(
                1L, 1L, LocalDate.now(), LocalTime.of(9, 0), LocalTime.of(11, 0), 1L
        );

        salidaPage = new PageImpl<>(Collections.singletonList(salidaDTO));

        consolidadoList = Arrays.asList(
                new ConsolidadoAutorizadorDTO(1L, 5L),
                new ConsolidadoAutorizadorDTO(2L, 3L)
        );
    }

    @Test
    void testCrear() throws Exception {
        when(service.crear(any(SalidaEmpleadoRequest.class))).thenReturn(salidaDTO);

        mockMvc.perform(post("/api/salida-empleado")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(salidaRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSalida").value(1))
                .andExpect(jsonPath("$.idEmpleado").value(1))
                .andExpect(jsonPath("$.nroDoc").value("12345678"))
                .andExpect(jsonPath("$.descTipoSalida").value("Cita médica"));

        verify(service).crear(any(SalidaEmpleadoRequest.class));
    }

    @Test
    void testActualizar() throws Exception {
        when(service.actualizar(eq(1L), any(SalidaEmpleadoRequest.class))).thenReturn(salidaDTO);

        mockMvc.perform(put("/api/salida-empleado/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(salidaRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idSalida").value(1));

        verify(service).actualizar(eq(1L), any(SalidaEmpleadoRequest.class));
    }

    @Test
    void testListar() throws Exception {
        when(service.listar(any(Pageable.class))).thenReturn(salidaPage);

        mockMvc.perform(get("/api/salida-empleado")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSalida").value(1))
                .andExpect(jsonPath("$.content[0].idEmpleado").value(1));

        verify(service).listar(any(Pageable.class));
    }

    @Test
    void testBuscarPorEmpleado() throws Exception {
        when(service.buscarPorEmpleado(eq(1L), any(Pageable.class))).thenReturn(salidaPage);

        mockMvc.perform(get("/api/salida-empleado/empleado/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSalida").value(1));

        verify(service).buscarPorEmpleado(eq(1L), any(Pageable.class));
    }

    @Test
    void testBuscarPorPeriodo() throws Exception {
        LocalDate desde = LocalDate.of(2024, 1, 1);
        LocalDate hasta = LocalDate.of(2024, 12, 31);
        when(service.buscarPorPeriodo(eq(desde), eq(hasta), any(Pageable.class))).thenReturn(salidaPage);

        mockMvc.perform(get("/api/salida-empleado/periodo")
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-12-31")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSalida").value(1));

        verify(service).buscarPorPeriodo(eq(desde), eq(hasta), any(Pageable.class));
    }

    @Test
    void testBuscarPorAutorizador() throws Exception {
        when(service.buscarPorAutorizador(eq(1L), any(Pageable.class))).thenReturn(salidaPage);

        mockMvc.perform(get("/api/salida-empleado/autorizador/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSalida").value(1));

        verify(service).buscarPorAutorizador(eq(1L), any(Pageable.class));
    }

    @Test
    void testAuditoriaAvanzada() throws Exception {
        when(service.auditoriaAvanzada(any(), any(), any(), any(), any(), any(Pageable.class))).thenReturn(salidaPage);

        mockMvc.perform(get("/api/salida-empleado/auditoria")
                        .param("idEmpleado", "1")
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-12-31")
                        .param("idTipoSalida", "1")
                        .param("autorizadoPor", "1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].idSalida").value(1));

        verify(service).auditoriaAvanzada(any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    void testConsolidadoAutorizador() throws Exception {
        LocalDate desde = LocalDate.of(2024, 1, 1);
        LocalDate hasta = LocalDate.of(2024, 12, 31);
        when(service.consolidadoPorAutorizador(eq(desde), eq(hasta))).thenReturn(consolidadoList);

        mockMvc.perform(get("/api/salida-empleado/consolidado/autorizador")
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].idAutorizador").value(1))
                .andExpect(jsonPath("$[0].cantidadSalidas").value(5))
                .andExpect(jsonPath("$[1].idAutorizador").value(2))
                .andExpect(jsonPath("$[1].cantidadSalidas").value(3));

        verify(service).consolidadoPorAutorizador(eq(desde), eq(hasta));
    }

    @Test
    void testTotalSalidasEmpleado() throws Exception {
        LocalDate desde = LocalDate.of(2024, 1, 1);
        LocalDate hasta = LocalDate.of(2024, 12, 31);
        when(service.contarSalidasEmpleado(eq(1L), eq(desde), eq(hasta))).thenReturn(10L);

        mockMvc.perform(get("/api/salida-empleado/consolidado/empleado/1")
                        .param("desde", "2024-01-01")
                        .param("hasta", "2024-12-31"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("10"));

        verify(service).contarSalidasEmpleado(eq(1L), eq(desde), eq(hasta));
    }

    @Test
    void testEliminar() throws Exception {
        doNothing().when(service).eliminar(1L);

        mockMvc.perform(delete("/api/salida-empleado/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }
}
