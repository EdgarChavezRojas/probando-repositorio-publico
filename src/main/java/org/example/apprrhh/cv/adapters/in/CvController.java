package org.example.apprrhh.cv.adapters.in;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.cv.application.CvService;
import org.example.apprrhh.cv.application.dto.CvDTO;
import org.example.apprrhh.cv.application.dto.CvSearchHit;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/cv")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class CvController {

    private final CvService service;

    @Operation(summary = "Subir un CV en PDF", description = "Sube un archivo PDF y lo asocia a un candidato.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "CV subido correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CvDTO> upload(@RequestParam Long idCandidato,
                                        @RequestParam(required = false) String modelo,
                                        @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(service.crearDesdeUpload(idCandidato, file, modelo));
    }

    @Operation(summary = "Obtener un CV por ID", description = "Devuelve el CV y opcionalmente el PDF.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "CV encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "CV no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CvDTO> obtener(@PathVariable Long id,
                                          @RequestParam(name = "includePdf", defaultValue = "false") boolean includePdf) {
        return ResponseEntity.ok(service.obtener(id, includePdf));
    }

    @Operation(summary = "Listar CVs de un candidato", description = "Devuelve todos los CVs asociados a un candidato.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de CVs"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/candidato/{idCandidato}")
    public ResponseEntity<List<CvDTO>> listarPorCandidato(@PathVariable Long idCandidato,
                                                           @RequestParam(name = "includePdf", defaultValue = "false") boolean includePdf) {
        return ResponseEntity.ok(service.listarPorCandidato(idCandidato, includePdf));
    }

    @Operation(summary = "Obtener CV activo de un candidato", description = "Devuelve el CV activo del candidato.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "CV activo encontrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "CV no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/candidato/{idCandidato}/activo")
    public ResponseEntity<CvDTO> activo(@PathVariable Long idCandidato,
                                        @RequestParam(name = "includePdf", defaultValue = "false") boolean includePdf) {
        return ResponseEntity.ok(service.obtenerActivoPorCandidato(idCandidato, includePdf));
    }

    @Operation(summary = "Reprocesar embeddings de un CV", description = "Reprocesa los embeddings del CV si cambió el hash.")
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Embeddings reprocesados"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "CV no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{id}/embeddings/reprocesar")
    public ResponseEntity<Void> reprocesar(@PathVariable Long id,
                                           @RequestParam(required = false) String modelo) {
        service.reprocesarEmbeddings(id, modelo);
        return ResponseEntity.accepted().build();
    }

    @Operation(summary = "Descargar el PDF de un CV", description = "Devuelve el archivo PDF binario del CV.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "PDF descargado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "Archivo no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping(value = "/{id}/archivo", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargar(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) return ResponseEntity.notFound().build();
            var path = service.obtenerRutaArchivo(id);
            Path root = Path.of("data", "cvs").toAbsolutePath().normalize();
            Path absPath = path.toAbsolutePath().normalize();
            if (!absPath.startsWith(root)) return ResponseEntity.notFound().build();
            byte[] bytes = Files.readAllBytes(absPath);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + absPath.getFileName())
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(bytes.length)
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Búsqueda semántica de CVs", description = "Busca CVs usando semántica y modelo especificado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados de búsqueda"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/buscar")
    public ResponseEntity<List<CvSearchHit>> buscarSemantico(@RequestParam String query,
                                                             @RequestParam String modelo,
                                                             @RequestParam(defaultValue = "5") int k) {
        return ResponseEntity.ok(service.buscarSemantico(query, modelo, k));
    }

    @Operation(summary = "Eliminar un CV", description = "Elimina el CV por ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "CV eliminado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "CV no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Actualizar un CV", description = "Actualiza el CV por ID con el archivo PDF proporcionado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "CV actualizado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido"),
        @ApiResponse(responseCode = "404", description = "CV no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping(value = "/{idCv}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CvDTO actualizarCv(
            @PathVariable Long idCv,
            @RequestPart("file") MultipartFile file) {
        return service.actualizarConArchivo(idCv, file);
    }
}