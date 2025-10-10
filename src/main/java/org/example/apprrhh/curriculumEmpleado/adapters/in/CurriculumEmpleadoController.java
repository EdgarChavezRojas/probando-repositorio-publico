package org.example.apprrhh.curriculumEmpleado.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curriculumEmpleado.application.CurriculumEmpleadoService;
import org.example.apprrhh.curriculumEmpleado.application.dto.CurriculumEmpleadoDTO;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


@RestController
@RequestMapping("/api/curriculum-empleado")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class CurriculumEmpleadoController {

    private final CurriculumEmpleadoService service;

    @Operation(summary = "Subir curriculum de empleado", description = "Sube un archivo PDF de curriculum para un empleado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curriculum subido", content = @Content(schema = @Schema(implementation = CurriculumEmpleadoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CurriculumEmpleadoDTO> upload(
            @RequestParam Long idEmpleado,
            @RequestParam(required = false) String modelo,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(service.crearDesdeUpload(idEmpleado, file, modelo));
    }

    @Operation(summary = "Obtener curriculum por ID", description = "Obtiene un curriculum de empleado por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curriculum encontrado", content = @Content(schema = @Schema(implementation = CurriculumEmpleadoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CurriculumEmpleadoDTO> obtener(@PathVariable Long id,
                                                         @RequestParam(name = "includePdf", defaultValue = "false") boolean includePdf) {
        return ResponseEntity.ok(service.obtener(id, includePdf));
    }

    @Operation(summary = "Listar curriculums por empleado", description = "Lista todos los curriculums de un empleado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de curriculums", content = @Content(schema = @Schema(implementation = CurriculumEmpleadoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<CurriculumEmpleadoDTO>> listarPorEmpleado(@PathVariable Long idEmpleado,
                                                                         @RequestParam(name = "includePdf", defaultValue = "false") boolean includePdf) {
        return ResponseEntity.ok(service.listarPorEmpleado(idEmpleado, includePdf));
    }

    @Operation(summary = "Obtener curriculum activo por empleado", description = "Obtiene el curriculum activo de un empleado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curriculum activo encontrado", content = @Content(schema = @Schema(implementation = CurriculumEmpleadoDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/empleado/{idEmpleado}/activo")
    public ResponseEntity<CurriculumEmpleadoDTO> obtenerActivo(@PathVariable Long idEmpleado,
                                                               @RequestParam(name = "includePdf", defaultValue = "false") boolean includePdf) {
        return ResponseEntity.ok(service.obtenerActivoPorEmpleado(idEmpleado, includePdf));
    }

    @Operation(summary = "Eliminar curriculum", description = "Elimina un curriculum por su ID.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reprocesar embeddings de curriculum", description = "Reprocesa los embeddings de un curriculum.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Reprocesamiento aceptado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/embeddings/reprocesar")
    public ResponseEntity<Void> reprocesar(@PathVariable Long id, @RequestParam(required = false) String modelo) {
        service.reprocesarEmbeddings(id, modelo);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Descargar PDF del curriculum", description = "Descarga el archivo PDF del curriculum de empleado.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "PDF encontrado"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Long id) {
        Path path = service.obtenerRutaArchivo(id);
        try {
            byte[] pdfBytes = Files.readAllBytes(path);
            String nombreArchivo = path.getFileName().toString();
            return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Actualizar curriculum", description = "Actualiza un curriculum existente y opcionalmente reemplaza el PDF.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Curriculum actualizado", content = @Content(schema = @Schema(implementation = CurriculumEmpleadoDTO.class))),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "No encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping(value = "/{idCvEmp}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CurriculumEmpleadoDTO actualizar(
            @PathVariable Long idCvEmp,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return service.actualizarConArchivo(idCvEmp, file);
    }

}
