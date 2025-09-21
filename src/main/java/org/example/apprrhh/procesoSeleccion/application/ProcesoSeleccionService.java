package org.example.apprrhh.procesoSeleccion.application;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.candidato.domain.CandidatoRepository;
import org.example.apprrhh.procesoSeleccion.application.dto.EstadoRequest;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionDTO;
import org.example.apprrhh.procesoSeleccion.application.dto.ProcesoSeleccionRequest;
import org.example.apprrhh.procesoSeleccion.application.mapper.ProcesoSeleccionMapper;
import org.example.apprrhh.procesoSeleccion.domain.EstadoProceso;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccion;
import org.example.apprrhh.procesoSeleccion.domain.ProcesoSeleccionRepository;
import org.example.apprrhh.procesoSeleccion.infrastructure.ProcesoSeleccionException;
import org.example.apprrhh.vacante.domain.VacanteRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.notificacion.application.event.ProcesoSeleccionEstadoEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.example.apprrhh.shared.config.PaginationProperties;

@Service
@RequiredArgsConstructor
@Transactional
public class ProcesoSeleccionService {

    private final ProcesoSeleccionRepository repository;
    private final VacanteRepository vacanteRepository;
    private final CandidatoRepository candidatoRepository;
    private final ProcesoSeleccionMapper mapper;
    private final ApplicationEventPublisher publisher;
    private final EmpleadoRepository empleadoRepository;
    private final PaginationProperties paginationProperties;

    @Transactional
    public ProcesoSeleccionDTO crear(ProcesoSeleccionRequest request) {
        validarRequest(request);

        var vacante = vacanteRepository.findById(request.idVacante())
                .orElseThrow(() -> new ProcesoSeleccionException("Vacante no encontrada"));

        var candidato = candidatoRepository.findById(request.idCandidato())
                .orElseThrow(() -> new ProcesoSeleccionException("Candidato no encontrado"));

        ProcesoSeleccion entity = mapper.toEntity(request);
        entity.setVacante(vacante);
        entity.setCandidato(candidato);

        return saveNotifyAllAndMap(entity);
    }

    @Transactional
    public ProcesoSeleccionDTO actualizar(Long id, ProcesoSeleccionRequest request) {
        validarRequest(request);

        var proceso = repository.findById(id)
                .orElseThrow(() -> new ProcesoSeleccionException("Proceso no encontrado con id=" + id));

        var vacante = vacanteRepository.findById(request.idVacante())
                .orElseThrow(() -> new ProcesoSeleccionException("Vacante no encontrada"));

        var candidato = candidatoRepository.findById(request.idCandidato())
                .orElseThrow(() -> new ProcesoSeleccionException("Candidato no encontrado"));

        proceso.setVacante(vacante);
        proceso.setCandidato(candidato);
        proceso.setPuntajeTotal(request.puntajeTotal());
        proceso.setObservaciones(request.observaciones());
        // estado se mantiene / cambia según mapper en otras operaciones (no modificado aquí deliberadamente)

        return saveAndMap(proceso);
    }

    @Transactional(readOnly = true)
    public ProcesoSeleccionDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new ProcesoSeleccionException("Proceso no encontrado con id=" + id));
    }

    @Transactional(readOnly = true)
    public Page<ProcesoSeleccionDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new ProcesoSeleccionException("No se puede eliminar: proceso no encontrado con id=" + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public ProcesoSeleccionDTO cambiarEstado(Long id, EstadoRequest request) {
        var proceso = repository.findById(id)
                .orElseThrow(() -> new ProcesoSeleccionException("Proceso no encontrado con id=" + id));

        if (proceso.getEstado() == EstadoProceso.DESCARTADO || proceso.getEstado() == EstadoProceso.CERRADO) {
            throw new ProcesoSeleccionException("No se puede modificar un proceso finalizado o descartado");
        }

        EstadoProceso nuevoEstado;
        try {
            nuevoEstado = ValidationUtils.validarEnum(EstadoProceso.class, request.nuevoEstado(), "estado");
        } catch (IllegalArgumentException e) {
            throw new ProcesoSeleccionException(e.getMessage());
        }

        // Validar transición
        switch (proceso.getEstado()) {
            case EN_REVISION -> {
                if (!(nuevoEstado == EstadoProceso.ENTREVISTAS || nuevoEstado == EstadoProceso.DESCARTADO)) {
                    throw new ProcesoSeleccionException("Solo puede pasar de EN_REVISION a ENTREVISTAS o DESCARTADO");
                }
            }
            case ENTREVISTAS -> {
                if (!(nuevoEstado == EstadoProceso.OFERTA || nuevoEstado == EstadoProceso.DESCARTADO)) {
                    throw new ProcesoSeleccionException("Solo puede pasar de ENTREVISTAS a OFERTA o DESCARTADO");
                }
            }
            case OFERTA -> {
                if (!(nuevoEstado == EstadoProceso.CERRADO || nuevoEstado == EstadoProceso.DESCARTADO)) {
                    throw new ProcesoSeleccionException("Solo puede pasar de OFERTA a CERRADO o DESCARTADO");
                }
            }
        }

        proceso.setEstado(nuevoEstado);

        return saveNotifyAllAndMap(proceso);
    }

    private void validarRequest(ProcesoSeleccionRequest request) {
        try {
            ValidationUtils.validarRango(request.puntajeTotal(), 0, 100, "puntajeTotal");
            ValidationUtils.validarEnum(EstadoProceso.class, request.estado(), "estado");
        } catch (IllegalArgumentException e) {
            throw new ProcesoSeleccionException(e.getMessage());
        }
    }
    private void notificarAVigentes(ProcesoSeleccion proceso) {
        int page = 0;
        Page<org.example.apprrhh.empleado.domain.Empleado> empleadosPage;
        do {
            empleadosPage = empleadoRepository.findByEstado(EstadoEmpleado.VIGENTE, PageRequest.of(page, paginationProperties.getPageSizeEvents()));
            empleadosPage.forEach(e ->
                    publisher.publishEvent(new ProcesoSeleccionEstadoEvent(
                            e.getIdEmpleado(),
                            proceso.getIdProceso(),
                            proceso.getEstado()
                    ))
            );
            page++;
        } while (empleadosPage.hasNext());
    }

    private ProcesoSeleccionDTO saveAndMap(ProcesoSeleccion proceso) {
        return mapper.toDTO(repository.save(proceso));
    }

    private ProcesoSeleccionDTO saveNotifyAllAndMap(ProcesoSeleccion proceso) {
        proceso = repository.save(proceso);
        notificarAVigentes(proceso);
        return mapper.toDTO(proceso);
    }
}