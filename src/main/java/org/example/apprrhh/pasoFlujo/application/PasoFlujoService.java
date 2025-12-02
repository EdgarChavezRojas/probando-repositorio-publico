package org.example.apprrhh.pasoFlujo.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacionRepository;
import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoDTO;
import org.example.apprrhh.pasoFlujo.application.dto.PasoFlujoRequest;
import org.example.apprrhh.pasoFlujo.application.mapper.PasoFlujoMapper;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujo;
import org.example.apprrhh.pasoFlujo.domain.PasoFlujoRepository;
import org.example.apprrhh.pasoFlujo.infrastructure.PasoFlujoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PasoFlujoService {

    private final PasoFlujoRepository repository;
    private final FlujoAprobacionRepository flujoRepository;
    private final PasoFlujoMapper mapper;

    private static final String MSG_NO_EXISTE_FLUJO = "No existe flujo con ID %d";
    private static final String MSG_NO_EXISTE_PASO = "No existe paso con ID %d";
    private static final String MSG_ORDEN_MAYOR_CERO = "El orden debe ser mayor que cero";
    private static final String MSG_PASO_DUPLICADO = "Ya existe un paso con orden %d en el flujo %d";


    @Transactional
    public PasoFlujoDTO crear(PasoFlujoRequest request) {
        validarRequest(request, null);
        PasoFlujo entity = mapper.toEntity(request);
        entity.setFlujoAprobacion(flujoRepository.findById(request.idFlujo()).orElseThrow(
                () -> new PasoFlujoException(MSG_NO_EXISTE_FLUJO.formatted(request.idFlujo()))
        ));
        return mapper.toDTO(repository.save(entity));
    }

    @Transactional
    public PasoFlujoDTO actualizar(Long id, PasoFlujoRequest request) {
        validarRequest(request, id);
        PasoFlujo existente = repository.findById(id)
                .orElseThrow(() -> new PasoFlujoException(MSG_NO_EXISTE_PASO.formatted(id)));

        mapper.updateFromRequest(request, existente);
        existente.setFlujoAprobacion(flujoRepository.findById(request.idFlujo()).orElseThrow(
                () -> new PasoFlujoException(MSG_NO_EXISTE_FLUJO.formatted(request.idFlujo()))
        ));

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new PasoFlujoException(MSG_NO_EXISTE_PASO.formatted(id));
        }
        repository.deleteById(id);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public PasoFlujoDTO obtenerPorId(Long id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new PasoFlujoException(MSG_NO_EXISTE_PASO.formatted(id)));
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<PasoFlujoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Page<PasoFlujoDTO> listarPorFlujo(Long idFlujo, Pageable pageable) {
        return repository.findByFlujo(idFlujo, pageable).map(mapper::toDTO);
    }
    private void validarRequest(PasoFlujoRequest request, Long idPasoActual) {
        if (request.orden() <= 0) {
            throw new PasoFlujoException(MSG_ORDEN_MAYOR_CERO);
        }

        flujoRepository.findById(request.idFlujo())
                .orElseThrow(() -> new PasoFlujoException(MSG_NO_EXISTE_FLUJO.formatted(request.idFlujo())));

        boolean existeDuplicado = repository.existsByFlujoAndOrden(request.idFlujo(), request.orden());

        if (existeDuplicado && (idPasoActual == null ||
                repository.findById(idPasoActual).map(p -> !p.getOrden().equals(request.orden())).orElse(true))) {
            throw new PasoFlujoException(MSG_PASO_DUPLICADO.formatted(request.orden(), request.idFlujo()));
        }
    }
}