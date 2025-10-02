package org.example.apprrhh.chatbotLog.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.chatbotLog.application.ChatbotLogService;
import org.example.apprrhh.chatbotLog.application.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Logs de Chatbot", description = "Operaciones relacionadas con el registro y consulta de logs del chatbot")
@RestController
@RequestMapping("/api/chatbot-log")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ChatbotLogController {

    private final ChatbotLogService service;


    @Operation(summary = "Crear log de chatbot", description = "Crea un nuevo log de chatbot.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Log creado", content = @Content(schema = @Schema(implementation = ChatbotLogDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    public ChatbotLogDTO crear(@RequestBody ChatbotLogRequest request) {
        return service.crear(request);
    }

    @Operation(summary = "Listar logs de chatbot", description = "Lista todos los logs de chatbot paginados.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ChatbotLogDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public Page<ChatbotLogDTO> listar(Pageable pageable) {
        return service.listar(pageable);
    }

    @Operation(summary = "Obtener log de chatbot por ID", description = "Obtiene un log de chatbot por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Log encontrado", content = @Content(schema = @Schema(implementation = ChatbotLogDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ChatbotLogDTO obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @Operation(summary = "Actualizar log de chatbot", description = "Actualiza un log de chatbot existente.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Log actualizado", content = @Content(schema = @Schema(implementation = ChatbotLogDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    public ChatbotLogDTO actualizar(@PathVariable Long id, @RequestBody ChatbotLogRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Eliminar log de chatbot", description = "Elimina un log de chatbot por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @Operation(summary = "Filtrar logs por usuario", description = "Filtra logs de chatbot por ID de usuario.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ChatbotLogDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/usuario/{idUsuario}")
    public Page<ChatbotLogDTO> filtrarPorUsuario(@PathVariable Long idUsuario, Pageable pageable) {
        return service.filtrarPorUsuario(idUsuario, pageable);
    }

    @Operation(summary = "Filtrar logs por fechas", description = "Filtra logs de chatbot por rango de fechas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ChatbotLogDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/fecha")
    public Page<ChatbotLogDTO> filtrarPorFechas(@RequestParam LocalDateTime inicio,
                                                @RequestParam LocalDateTime fin,
                                                Pageable pageable) {
        return service.filtrarPorFechas(inicio, fin, pageable);
    }

    @Operation(summary = "Buscar logs por pregunta", description = "Busca logs de chatbot por palabra clave en la pregunta.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado paginado", content = @Content(schema = @Schema(implementation = ChatbotLogDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/buscar")
    public Page<ChatbotLogDTO> buscarPorPregunta(@RequestParam String keyword, Pageable pageable) {
        return service.buscarPorPregunta(keyword, pageable);
    }

    @Operation(summary = "Top usuarios activos", description = "Obtiene el top de usuarios activos en el chatbot.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Top usuarios activos"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/reportes/top-usuarios")
    public List<Object[]> topUsuarios() {
        return service.topUsuariosActivos();
    }

    @Operation(summary = "Preguntas frecuentes", description = "Obtiene las preguntas más frecuentes del chatbot.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Preguntas frecuentes"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/reportes/preguntas-frecuentes")
    public List<Object[]> preguntasFrecuentes() {
        return service.preguntasFrecuentes();
    }

    @Operation(summary = "Exportar logs a CSV", description = "Exporta los logs de chatbot a un archivo CSV.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "CSV generado", content = @Content(mediaType = "text/csv")),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportarCSV(Pageable pageable) {
        String csv = service.exportarCSV(pageable);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=chatbot_logs.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @Operation(summary = "Conteo de logs por día", description = "Obtiene el conteo de logs por día.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conteo por día", content = @Content(schema = @Schema(implementation = ConteoTemporalView.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/conteo-por-dia")
    public ResponseEntity<List<ConteoTemporalView>> conteoPorDia() {
        return ResponseEntity.ok(service.obtenerConteoPorDia());
    }

    @Operation(summary = "Alertas de preguntas recurrentes", description = "Detecta preguntas recurrentes en un rango de fechas.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Alertas encontradas", content = @Content(schema = @Schema(implementation = AlertaPreguntaDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/alertas")
    public ResponseEntity<List<AlertaPreguntaDTO>> alertas(
            @RequestParam LocalDateTime desde,
            @RequestParam LocalDateTime hasta,
            @RequestParam(defaultValue = "5") Long umbral
    ) {
        return ResponseEntity.ok(service.detectarPreguntasRecurrentes(desde, hasta, umbral));
    }
}