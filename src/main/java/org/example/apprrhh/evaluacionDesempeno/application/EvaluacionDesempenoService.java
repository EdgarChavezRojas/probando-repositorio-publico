package org.example.apprrhh.evaluacionDesempeno.application;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.example.apprrhh.evaluacionDesempeno.application.dto.ConsolidadoEvaluacionDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoDTO;
import org.example.apprrhh.evaluacionDesempeno.application.dto.EvaluacionDesempenoRequest;
import org.example.apprrhh.evaluacionDesempeno.application.mapper.EvaluacionDesempenoMapper;
import org.example.apprrhh.evaluacionDesempeno.domain.EvaluacionDesempenoRepository;
import org.example.apprrhh.evaluacionDesempeno.infrastructure.EvaluacionDesempenoException;
import org.example.apprrhh.notificacion.application.NotificacionService;
import org.example.apprrhh.notificacion.application.dto.EnviarNotificacionRequest;
import org.example.apprrhh.notificacion.domain.CanalNotificacion;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EvaluacionDesempenoService {

    private final EvaluacionDesempenoRepository repository;
    private final EvaluacionDesempenoMapper mapper;
    private final NotificacionService notificacionService;
    @Transactional
    public EvaluacionDesempenoDTO crear(EvaluacionDesempenoRequest request) {
        validar(request);
        var eval = mapper.toEntity(request);
        repository.save(eval);

        // 🔔 Notificación
        notificacionService.enviar(new EnviarNotificacionRequest(
                eval.getEmpleado().getIdEmpleado(),
                CanalNotificacion.PUSH,
                "Evaluación disponible",
                "Ya puedes revisar tu evaluación del período " + eval.getPeriodo(),
                null
        ));

        return mapper.toDTO(eval);
    }
    @Transactional
    public EvaluacionDesempenoDTO actualizar(Long id, EvaluacionDesempenoRequest request) {
        validar(request);
        var existente = repository.findById(id)
                .orElseThrow(() -> new EvaluacionDesempenoException("Evaluación no encontrada"));

        mapper.updateFromRequest(request, existente);

        return mapper.toDTO(repository.save(existente));
    }
    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new EvaluacionDesempenoException("Evaluación no encontrada");
        }
        repository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public Page<EvaluacionDesempenoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<EvaluacionDesempenoDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<EvaluacionDesempenoDTO> listarPorPeriodo(String periodo, Pageable pageable) {
        return repository.findByPeriodo(periodo, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<ConsolidadoEvaluacionDTO> obtenerConsolidado() {
        return repository.obtenerConsolidado();
    }
    @Transactional(readOnly = true)
    public Optional<EvaluacionDesempenoDTO> findById(Long id) {
        return repository.findById(id).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public byte[] exportarConsolidadoPdf() {
        List<ConsolidadoEvaluacionDTO> consolidado = repository.obtenerConsolidado();

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDPageContentStream content = new PDPageContentStream(document, page);

            // Título
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 16);
            content.newLineAtOffset(200, 780);
            content.showText("Consolidado Evaluaciones de Desempeño");
            content.endText();

            // Encabezados de tabla
            float y = 740;
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, 12);
            content.newLineAtOffset(40, y);
            content.showText("Empleado   | Promedio | Total | Último Comentario");
            content.endText();

            // Filas de datos
            y -= 20;
            content.setFont(PDType1Font.HELVETICA, 11);

            for (ConsolidadoEvaluacionDTO dto : consolidado) {
                content.beginText();
                content.newLineAtOffset(50, y);
                String comentario = dto.ultimoComentario() != null ? dto.ultimoComentario() : "N/A";
                content.showText(dto.nroDoc() + " | " +
                        String.format("%.2f", dto.promedioPuntaje()) + " | " +
                        dto.totalEvaluaciones() + " | " +
                        comentario);
                content.endText();
                y -= 18;
            }

            content.close();
            document.save(baos);
            return baos.toByteArray();

        } catch (Exception e) {
            throw new EvaluacionDesempenoException("Error exportando consolidado a PDF: " + e.getMessage());
        }
    }
    private void validar(EvaluacionDesempenoRequest request) {
        ValidationUtils.notNull(request.idEmpleado(), "El empleado es obligatorio");
        ValidationUtils.notBlank(request.periodo(), "El periodo es obligatorio");
        ValidationUtils.isTrue(request.puntajeTotal() >= 0 && request.puntajeTotal() <= 100,
                "El puntaje debe estar entre 0 y 100");
    }
}