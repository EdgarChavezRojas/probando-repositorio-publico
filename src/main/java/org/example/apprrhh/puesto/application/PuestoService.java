package org.example.apprrhh.puesto.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.puesto.application.dto.PuestoDTO;
import org.example.apprrhh.puesto.application.dto.PuestoRequest;
import org.example.apprrhh.puesto.application.mapper.PuestoMapper;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.puesto.domain.PuestoRepository;
import org.example.apprrhh.puesto.infrastructure.PuestoBusinessException;
import org.example.apprrhh.shared.infrastructure.ValidationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PuestoService {
    private final PuestoRepository puestoRepository;
    private final PuestoMapper puestoMapper;

    private static final String MSG_PUESTO_NO_ENCONTRADO = "Puesto no encontrado";
    private static final String MSG_PUESTO_YA_EXISTE = "Ya existe un puesto con ese título y nivel";
    private static final String MSG_PUESTO_YA_EXISTE_OTRO = "Ya existe otro puesto con ese título y nivel";
    private static final String MSG_PUESTO_YA_INACTIVO = "El puesto ya está inactivo";
    private static final String MSG_PUESTO_YA_ACTIVO = "El puesto ya está activo";
    private static final String MSG_SALARIO_POSITIVO = "El salario base debe ser positivo";
    private static final String MSG_NIVEL_INVALIDO = "Nivel inválido. Valores permitidos: JR, SSR, SR, Lead, Manager";
    private static final String MSG_DESCRIPCION_PROHIBIDA = "La descripción contiene términos no permitidos";

    @Transactional(readOnly = true)
    public Page<PuestoDTO> findAll(Pageable pageable) {
        return puestoRepository.findAll(pageable)
                .map(puestoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Optional<PuestoDTO> findById(Long id) {
        return puestoRepository.findById(id)
                .map(puestoMapper::toDto);
    }

    @Transactional
    public PuestoDTO create(PuestoRequest request) {
        PuestoRequest safeRequest = sanitizeRequest(request);
        validatePuestoBusinessRules(safeRequest);
        if (puestoRepository.existsByTituloAndNivel(safeRequest.titulo(), safeRequest.nivel())) {
            throw new PuestoBusinessException(MSG_PUESTO_YA_EXISTE);
        }
        Puesto puesto = puestoMapper.toEntity(safeRequest);
        puesto.setEstado(true); // Siempre activo al crear
        puesto = puestoRepository.save(puesto);
        return puestoMapper.toDto(puesto);
    }
    @Transactional
    public Optional<PuestoDTO> update(Long id, PuestoRequest request) {
        PuestoRequest safeRequest = sanitizeRequest(request);
        validatePuestoBusinessRules(safeRequest);
        Puesto puesto = puestoRepository.findById(id)
                .orElseThrow(() -> new PuestoBusinessException(MSG_PUESTO_NO_ENCONTRADO));
        Puesto otro = puestoRepository.findByTituloAndNivel(safeRequest.titulo(), safeRequest.nivel());
        if (otro != null && !otro.getIdPuesto().equals(id)) {
            throw new PuestoBusinessException(MSG_PUESTO_YA_EXISTE_OTRO);
        }
        puesto.setTitulo(safeRequest.titulo());
        puesto.setNivel(safeRequest.nivel());
        puesto.setSalarioBase(safeRequest.salarioBase());
        puesto.setDescripcion(safeRequest.descripcion());
        puesto.setEstado(true);
        puesto = puestoRepository.save(puesto);
        return Optional.of(puestoMapper.toDto(puesto));
    }
    @Transactional
    public void eliminar(Long id) {
        Puesto puesto = puestoRepository.findById(id)
                .orElseThrow(() -> new PuestoBusinessException(MSG_PUESTO_NO_ENCONTRADO));
        if (Boolean.FALSE.equals(puesto.getEstado())) {
            throw new PuestoBusinessException(MSG_PUESTO_YA_INACTIVO);
        }
        puesto.setEstado(false);
        puestoRepository.save(puesto);
    }
    @Transactional
    public void activar(Long id) {
        Puesto puesto = puestoRepository.findById(id)
                .orElseThrow(() -> new PuestoBusinessException(MSG_PUESTO_NO_ENCONTRADO));
        if (Boolean.TRUE.equals(puesto.getEstado())) {
            throw new PuestoBusinessException(MSG_PUESTO_YA_ACTIVO);
        }
        puesto.setEstado(true);
        puestoRepository.save(puesto);
    }

    private void validatePuestoBusinessRules(PuestoRequest request) {
        if (request.salarioBase() <= 0) {
            throw new PuestoBusinessException(MSG_SALARIO_POSITIVO);
        }


        if (!List.of("JR", "SSR", "SR", "LEAD", "MANAGER").contains(request.nivel().toUpperCase())) {
            throw new PuestoBusinessException(MSG_NIVEL_INVALIDO);
        }


        if (contienePalabrasProhibidas(request.descripcion())) {
            throw new PuestoBusinessException(MSG_DESCRIPCION_PROHIBIDA);
        }
    }

    private boolean contienePalabrasProhibidas(String descripcion) {
        List<String> palabrasProhibidas = List.of("temporal", "provisional", "sin beneficios");
        return palabrasProhibidas.stream()
                .anyMatch(palabra -> descripcion.toLowerCase().contains(palabra));
    }
    private PuestoRequest sanitizeRequest(PuestoRequest request) {
        String titulo = ValidationUtils.sanitizeXSS(request.titulo());
        String nivel = ValidationUtils.sanitizeXSS(request.nivel());
        String descripcion = ValidationUtils.sanitizeXSS(request.descripcion());
        return new PuestoRequest(
                titulo,
                nivel,
                request.salarioBase(),
                descripcion
        );
    }
}