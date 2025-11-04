package org.example.apprrhh.vacante.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.departamento.domain.DepartamentoRepository;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.notificacion.application.event.VacanteEstadoEvent;
import org.example.apprrhh.puesto.domain.PuestoRepository;
import org.example.apprrhh.vacante.application.dto.VacanteDTO;
import org.example.apprrhh.vacante.application.dto.VacanteRequest;
import org.example.apprrhh.vacante.application.mapper.VacanteMapper;
import org.example.apprrhh.vacante.domain.EstadoVacante;
import org.example.apprrhh.vacante.domain.Vacante;
import org.example.apprrhh.vacante.domain.VacanteRepository;
import org.example.apprrhh.vacante.infrastructure.VacanteException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.apprrhh.shared.infrastructure.ValidationUtils; // nuevo
import org.example.apprrhh.shared.config.PaginationProperties;

@Service
@RequiredArgsConstructor
@Transactional
public class VacanteService {

    private final VacanteRepository repository;
    private final DepartamentoRepository departamentoRepository;
    private final PuestoRepository puestoRepository;
    private final VacanteMapper mapper;
    private final ApplicationEventPublisher publisher;
    private final EmpleadoRepository empleadoRepository;
    private final PaginationProperties paginationProperties;

    private static final String MSG_DEPARTAMENTO_NO_ENCONTRADO = "Departamento no encontrado";
    private static final String MSG_PUESTO_NO_ENCONTRADO = "Puesto no encontrado";
    private static final String MSG_VACANTE_NO_ENCONTRADA = "Vacante no encontrada con id=";
    private static final String MSG_NO_SE_PUEDE_ELIMINAR = "No se puede eliminar: vacante no encontrada con id=";
    private static final String MSG_TITULO_OBLIGATORIO = "El título de la vacante es obligatorio";
    private static final String MSG_ESTADO_OBLIGATORIO = "El estado de la vacante es obligatorio";
    private static final String MSG_LA_VACANTE_YA_CERRADA = "La vacante ya está cerrada";

    @Transactional
    public VacanteDTO crear(VacanteRequest request) {
        validarRequest(request);

        var departamento = departamentoRepository.findById(request.idDepartamento())
                .orElseThrow(() -> new VacanteException(MSG_DEPARTAMENTO_NO_ENCONTRADO));
        var puesto = puestoRepository.findById(request.idPuesto())
                .orElseThrow(() -> new VacanteException(MSG_PUESTO_NO_ENCONTRADO));

        Vacante vacante = mapper.toEntity(request);
        vacante.setDepartamento(departamento);
        vacante.setPuesto(puesto);

        return getVacanteDTO(vacante);
    }

    @Transactional(readOnly = true)
    public VacanteDTO obtener(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new VacanteException(MSG_VACANTE_NO_ENCONTRADA + id));
    }

    @Transactional(readOnly = true)
    public Page<VacanteDTO> listar(Pageable pageable) {
        return repository.findAll(pageable
        ).map(mapper::toDTO);
    }

    @Transactional
    public VacanteDTO actualizar(Long id, VacanteRequest request) {
        validarRequest(request);

        Vacante vacante = repository.findById(id)
                .orElseThrow(() -> new VacanteException(MSG_VACANTE_NO_ENCONTRADA + id));

        var departamento = departamentoRepository.findById(request.idDepartamento())
                .orElseThrow(() -> new VacanteException(MSG_DEPARTAMENTO_NO_ENCONTRADO));
        var puesto = puestoRepository.findById(request.idPuesto())
                .orElseThrow(() -> new VacanteException(MSG_PUESTO_NO_ENCONTRADO));

        var prevEstado = vacante.getEstado();
        vacante.setTitulo(request.titulo());
        vacante.setDescripcion(request.descripcion());
        vacante.setEstado(validarEstado(request.estado()));
        vacante.setDepartamento(departamento);
        vacante.setPuesto(puesto);

        vacante = repository.save(vacante);
        // Notificar si cambió el estado
        if (prevEstado != vacante.getEstado()) {
            publicarVacanteAVigentes(vacante);
        }
        return mapper.toDTO(vacante);
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new VacanteException(MSG_NO_SE_PUEDE_ELIMINAR + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<VacanteDTO> buscarPorEstado(String estado, Pageable pageable) {
        EstadoVacante estadoValido = validarEstado(estado);
        return repository.findByEstado(estadoValido, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<VacanteDTO> buscarPorTitulo(String titulo, Pageable pageable) {
        try {
            ValidationUtils.notBlank(titulo, "El título de búsqueda no puede estar vacío");
        } catch (IllegalArgumentException e) {
            throw new VacanteException(e.getMessage());
        }
        return repository.findByTituloContainingIgnoreCase(titulo, pageable).map(mapper::toDTO);
    }

    @Transactional
    public VacanteDTO cerrarVacante(Long id) {
        Vacante vacante = repository.findById(id)
                .orElseThrow(() -> new VacanteException(MSG_VACANTE_NO_ENCONTRADA + id));

        if (vacante.getEstado() == EstadoVacante.CERRADA) {
            throw new VacanteException(MSG_LA_VACANTE_YA_CERRADA);
        }

        vacante.setEstado(EstadoVacante.CERRADA);
        return getVacanteDTO(vacante);
    }

    private VacanteDTO getVacanteDTO(Vacante vacante) {
        vacante = repository.save(vacante);
        publicarVacanteAVigentes(vacante);
        return mapper.toDTO(vacante);
    }

    private void publicarVacanteAVigentes(Vacante vacante) {
        int page = 0;
        Page<Empleado> empleadosPage;
        do {
            empleadosPage = empleadoRepository.findByEstado(EstadoEmpleado.VIGENTE, PageRequest.of(page, paginationProperties.getPageSizeEvents()));
            empleadosPage.forEach(e ->
                publisher.publishEvent(new VacanteEstadoEvent(
                        e.getIdEmpleado(),
                        vacante.getIdVacante(),
                        vacante.getEstado(),
                        vacante.getTitulo()
                ))
            );
            page++;
        } while (empleadosPage.hasNext());
    }

    private void validarRequest(VacanteRequest request) {
        try {
            ValidationUtils.notBlank(request.titulo(), MSG_TITULO_OBLIGATORIO);
            ValidationUtils.notBlank(request.estado(), MSG_ESTADO_OBLIGATORIO);
            validarEstado(request.estado());
        } catch (IllegalArgumentException e) {
            throw new VacanteException(e.getMessage());
        }
    }

    private EstadoVacante validarEstado(String estado) {
        try {
            return ValidationUtils.validarEnum(EstadoVacante.class, estado, "estado");
        } catch (IllegalArgumentException e) {
            throw new VacanteException(e.getMessage());
        }
    }
}