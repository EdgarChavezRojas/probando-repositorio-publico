package org.example.apprrhh.recomendacionCurso.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curso.domain.CursoRepository;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.recomendacionCurso.application.dto.CursoDuracionDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoDTO;
import org.example.apprrhh.recomendacionCurso.application.dto.RecomendacionCursoRequest;
import org.example.apprrhh.recomendacionCurso.application.mapper.RecomendacionCursoMapper;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCurso;
import org.example.apprrhh.recomendacionCurso.domain.RecomendacionCursoRepository;
import org.example.apprrhh.recomendacionCurso.infrastructure.RecomendacionCursoException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecomendacionCursoService {

    private final RecomendacionCursoRepository repository;
    private final RecomendacionCursoMapper mapper;
    private final EmpleadoRepository empleadoRepository;
    private final CursoRepository cursoRepository;
    private final ModeloIARepository modeloIARepository;
    private final ApplicationEventPublisher publisher;
    @Transactional
    public RecomendacionCursoDTO crear(RecomendacionCursoRequest request) {
        validarRequest(request);

        RecomendacionCurso entity = mapper.toEntity(request);
        entity.setAceptada(null); // siempre inicia sin decisión
        var saved = repository.save(entity);

        // Evento (por ejemplo, creada/finalizada)
        publisher.publishEvent(new org.example.apprrhh.notificacion.application.event.RecomendacionCursoEvent(
                saved.getEmpleado().getIdEmpleado(),
                "CREADA",
                saved.getCurso().getTitulo(),
                saved.getCurso().getIdCurso()
        ));
        return mapper.toDTO(saved);
    }
    @Transactional
    public RecomendacionCursoDTO actualizarDecision(Long idRec, Boolean aceptada) {
        RecomendacionCurso rec = repository.findById(idRec)
                .orElseThrow(() -> new RecomendacionCursoException("No existe recomendación con ID " + idRec));

        if (rec.getAceptada() != null) {
            throw new RecomendacionCursoException("La recomendación ya tiene una decisión registrada");
        }

        rec.setAceptada(aceptada);
        return mapper.toDTO(repository.save(rec));
    }
    @Transactional
    public RecomendacionCursoDTO actualizar(Long id, RecomendacionCursoRequest request) {
        validarRequest(request);

        RecomendacionCurso existente = repository.findById(id)
                .orElseThrow(() -> new RecomendacionCursoException("Recomendación no encontrada"));

        existente.setEmpleado(empleadoRepository.findById(request.idEmpleado())
                .orElseThrow(() -> new RecomendacionCursoException("Empleado no existe")));
        existente.setCurso(cursoRepository.findById(request.idCurso())
                .orElseThrow(() -> new RecomendacionCursoException("Curso no existe")));
        existente.setModeloIA(modeloIARepository.findById(request.idModelo())
                .orElseThrow(() -> new RecomendacionCursoException("Modelo no existe")));
        existente.setScore(request.score());
        existente.setFecha(request.fecha());

        return mapper.toDTO(repository.save(existente));
    }
    @Transactional
    public RecomendacionCursoDTO recomendar(RecomendacionCursoRequest req) {
        var rec = mapper.toEntity(req);
        repository.save(rec);

        // Evento de recomendación
        publisher.publishEvent(new org.example.apprrhh.notificacion.application.event.RecomendacionCursoEvent(
                rec.getEmpleado().getIdEmpleado(),
                "RECOMENDADA",
                rec.getCurso().getTitulo(),
                rec.getCurso().getIdCurso()
        ));

        return mapper.toDTO(rec);
    }
    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) { // corregido
            throw new RecomendacionCursoException("Recomendación no encontrada");
        }
        repository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> listarPorEmpleado(Long idEmpleado, Pageable pageable) {
        return repository.findByEmpleado(idEmpleado, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> listarPorCurso(Long idCurso, Pageable pageable) {
        return repository.findByCurso(idCurso, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> listarPorModelo(Long idModelo, Pageable pageable) {
        return repository.findByModelo(idModelo, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<CursoDuracionDTO> topCursosPorDuracion() {
        return repository.topCursosDuracion();
    }
    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> filtrarPorDuracion(Integer min, Integer max, Pageable pageable) {
        return repository.findByCurso_DuracionHorasBetween(min, max, pageable)
                .map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> filtrarPorPeriodo(LocalDate desde, LocalDate hasta, Pageable pageable) {
        return repository.findByFechaBetween(desde, hasta, pageable)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> recomendacionesAceptadas(Long idEmpleado, Pageable pageable) {
        return repository.findAceptadasByEmpleado(idEmpleado, pageable)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<RecomendacionCursoDTO> recomendacionesRechazadas(Pageable pageable) {
        return repository.findRechazadas(pageable)
                .map(mapper::toDTO);
    }
    private void validarRequest(RecomendacionCursoRequest r) {
        if (r == null) throw new RecomendacionCursoException("Request nulo");
        try {
            ValidationUtils.validarId(r.idEmpleado(), "idEmpleado");
            ValidationUtils.validarId(r.idCurso(), "idCurso");
            ValidationUtils.validarId(r.idModelo(), "idModelo");
            ValidationUtils.validarRango(r.score(), 0.0, 1.0, "score");
            ValidationUtils.validarFechaNoFutura(r.fecha(), "fecha");
        } catch (IllegalArgumentException e) {
            throw new RecomendacionCursoException(e.getMessage());
        }
    }
}