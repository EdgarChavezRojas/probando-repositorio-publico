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

    private static final String MSG_VACANTE_NO_ENCONTRADA = "Vacante no encontrada";
    private static final String MSG_CANDIDATO_NO_ENCONTRADO = "Candidato no encontrado";
    private static final String MSG_PROCESO_NO_ENCONTRADO = "Proceso no encontrado con id=";
    private static final String MSG_NO_ELIMINAR = "No se puede eliminar: proceso no encontrado con id=";
    private static final String MSG_FINALIZADO_DESCARTADO = "No se puede modificar un proceso finalizado o descartado";
    private static final String MSG_TRANSICION_REVISION = "Solo puede pasar de EN_REVISION a ENTREVISTAS o DESCARTADO";
    private static final String MSG_TRANSICION_ENTREVISTAS = "Solo puede pasar de ENTREVISTAS a OFERTA o DESCARTADO";
    private static final String MSG_TRANSICION_OFERTA = "Solo puede pasar de OFERTA a CERRADO o DESCARTADO";

    @Transactional
    public ProcesoSeleccionDTO crear(ProcesoSeleccionRequest request) {
        validarRequest(request);

        var vacante = vacanteRepository.findById(request.idVacante())
                .orElseThrow(() -> new ProcesoSeleccionException(MSG_VACANTE_NO_ENCONTRADA));

        var candidato = candidatoRepository.findById(request.idCandidato())
                .orElseThrow(() -> new ProcesoSeleccionException(MSG_CANDIDATO_NO_ENCONTRADO));

        ProcesoSeleccion entity = mapper.toEntity(request);
        entity.setVacante(vacante);
        entity.setCandidato(candidato);

        return saveNotifyAllAndMap(entity);
    }

    @Transactional
    public ProcesoSeleccionDTO actualizar(Long id, ProcesoSeleccionRequest request) {
        validarRequest(request);

        var proceso = repository.findById(id)
                .orElseThrow(() -> new ProcesoSeleccionException(MSG_PROCESO_NO_ENCONTRADO + id));

        var vacante = vacanteRepository.findById(request.idVacante())
                .orElseThrow(() -> new ProcesoSeleccionException(MSG_VACANTE_NO_ENCONTRADA));

        var candidato = candidatoRepository.findById(request.idCandidato())
                .orElseThrow(() -> new ProcesoSeleccionException(MSG_CANDIDATO_NO_ENCONTRADO));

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
                .orElseThrow(() -> new ProcesoSeleccionException(MSG_PROCESO_NO_ENCONTRADO + id));
    }

    @Transactional(readOnly = true)
    public Page<ProcesoSeleccionDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new ProcesoSeleccionException(MSG_NO_ELIMINAR + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public ProcesoSeleccionDTO cambiarEstado(Long id, EstadoRequest request) {
        var proceso = repository.findById(id)
                .orElseThrow(() -> new ProcesoSeleccionException(MSG_PROCESO_NO_ENCONTRADO + id));

        if (proceso.getEstado() == EstadoProceso.DESCARTADO || proceso.getEstado() == EstadoProceso.CERRADO) {
            throw new ProcesoSeleccionException(MSG_FINALIZADO_DESCARTADO);
        }

        EstadoProceso nuevoEstado;
        try {
            nuevoEstado = ValidationUtils.validarEnum(EstadoProceso.class, request.nuevoEstado(), "estado");
        } catch (IllegalArgumentException e) {
            throw new ProcesoSeleccionException(e.getMessage());
        }

        // Validar transición
        // NOTA: No se puede usar 'when' en switch-case con enums en Java estándar (ni siquiera en Java 21 sin preview),
        // por lo que se usa guard clause (if negativo) dentro de cada case. Esto es robusto y portable.
        switch (proceso.getEstado()) {
            case EN_REVISION -> {
                if (nuevoEstado != EstadoProceso.ENTREVISTAS && nuevoEstado != EstadoProceso.DESCARTADO) {
                    throw new ProcesoSeleccionException(MSG_TRANSICION_REVISION);
                }
            }
            case ENTREVISTAS -> {
                if (nuevoEstado != EstadoProceso.OFERTA && nuevoEstado != EstadoProceso.DESCARTADO) {
                    throw new ProcesoSeleccionException(MSG_TRANSICION_ENTREVISTAS);
                }
            }
            case OFERTA -> {
                if (nuevoEstado != EstadoProceso.CERRADO && nuevoEstado != EstadoProceso.DESCARTADO) {
                    throw new ProcesoSeleccionException(MSG_TRANSICION_OFERTA);
                }
            }
            default -> throw new ProcesoSeleccionException("Transición de estado no permitida para el estado actual: %s".formatted(proceso.getEstado()));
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