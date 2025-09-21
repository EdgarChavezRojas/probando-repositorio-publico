package org.example.apprrhh.entrevista.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.entrevista.application.dto.EntrevistaDTO;
import org.example.apprrhh.entrevista.application.dto.EntrevistaRequest;
import org.example.apprrhh.entrevista.application.mapper.EntrevistaMapper;
import org.example.apprrhh.entrevista.domain.Entrevista;
import org.example.apprrhh.entrevista.domain.EntrevistaRepository;
import org.example.apprrhh.entrevista.infrastructure.EntrevistaException;
import org.example.apprrhh.procesoSeleccion.domain.EstadoProceso;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class EntrevistaService {

    private final EntrevistaRepository repository;
    private final ProcesoSeleccionRepository procesoRepository;
    private final EntrevistaMapper mapper;

    

    @Transactional
    public EntrevistaDTO crear(EntrevistaRequest request) {
        validarCreacion(request);

        var proceso = procesoRepository.findById(request.idProceso())
                .orElseThrow(() -> new EntrevistaException("Proceso no encontrado"));

        if (proceso.getEstado() == EstadoProceso.DESCARTADO || proceso.getEstado() == EstadoProceso.CERRADO) {
            throw new EntrevistaException("No se pueden agendar entrevistas en procesos cerrados/descartados");
        }

        Entrevista entity = mapper.toEntity(request);
        entity.setProceso(proceso);

        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public EntrevistaDTO actualizar(Long id, EntrevistaRequest request) {
        var existente = repository.findById(id)
                .orElseThrow(() -> new EntrevistaException("Entrevista no encontrada"));
        validarUpdate(request, existente);

        // Si cambian el proceso, validar que el nuevo proceso permita gestionar entrevistas
        if (!existente.getProceso().getIdProceso().equals(request.idProceso())) {
            assertProcesoPermitidoAgendar(request.idProceso());
            var nuevoProceso = procesoRepository.findById(request.idProceso())
                    .orElseThrow(() -> new EntrevistaException("Proceso destino no encontrado"));
            existente.setProceso(nuevoProceso);
        } else {
            // Aun si no cambian, validar que el proceso actual no esté cerrado/descartado si cambian fecha/puntaje
            assertProcesoPermitidoAgendar(existente.getProceso().getIdProceso());
        }

        existente.setFecha(request.fecha());
        existente.setEntrevistador(request.entrevistador());
        existente.setPuntaje(request.puntaje());
        existente.setComentarios(request.comentarios());

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional(readOnly = true)
    public EntrevistaDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new EntrevistaException("Entrevista no encontrada"));
    }

    @Transactional(readOnly = true)
    public Page<EntrevistaDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new EntrevistaException("No se puede eliminar: entrevista no encontrada");
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<EntrevistaDTO> listarPorProceso(Long idProceso, Pageable pageable) {
        return repository.findByProcesoId(idProceso, pageable).map(mapper::toDTO);
    }

    private void validarCreacion(EntrevistaRequest request) {
        if (request.fecha().isBefore(LocalDateTime.now())) {
            throw new EntrevistaException("La fecha de entrevista no puede estar en el pasado");
        }
        if (request.puntaje() != null && (request.puntaje() < 0 || request.puntaje() > 100)) {
            throw new EntrevistaException("El puntaje debe estar entre 0 y 100");
        }
    }

    /** Para update: si cambian la fecha, no permitir setear una nueva fecha en el pasado.
     *  Si la fecha no cambia (ej: solo actualizan puntaje/comentarios), se permite conservar una fecha ya pasada. */
    private void validarUpdate(EntrevistaRequest request, Entrevista existente) {
        if (request.puntaje() != null && (request.puntaje() < 0 || request.puntaje() > 100)) {
            throw new EntrevistaException("El puntaje debe estar entre 0 y 100");
        }
        boolean cambiaFecha = !request.fecha().equals(existente.getFecha());
        if (cambiaFecha && request.fecha().isBefore(LocalDateTime.now())) {
            throw new EntrevistaException("No se puede reprogramar la entrevista a una fecha pasada");
        }
    }

    private void assertProcesoPermitidoAgendar(Long idProceso) {
        var proceso = procesoRepository.findById(idProceso)
                .orElseThrow(() -> new EntrevistaException("Proceso no encontrado"));
        if (proceso.getEstado() == EstadoProceso.DESCARTADO || proceso.getEstado() == EstadoProceso.CERRADO) {
            throw new EntrevistaException("No se pueden gestionar entrevistas en procesos cerrados/descartados");
        }
    }
}