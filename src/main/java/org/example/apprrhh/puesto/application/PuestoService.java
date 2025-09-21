package org.example.apprrhh.puesto.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.puesto.application.dto.PuestoDTO;
import org.example.apprrhh.puesto.application.dto.PuestoRequest;
import org.example.apprrhh.puesto.application.mapper.PuestoMapper;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.puesto.domain.PuestoRepository;
import org.example.apprrhh.puesto.infrastructure.PuestoBusinessException;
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

    public PuestoDTO create(PuestoRequest request) {
        validatePuestoBusinessRules(request);
        Puesto puesto = puestoMapper.toEntity(request);
        puesto = puestoRepository.save(puesto);
        return puestoMapper.toDto(puesto);
    }

    public Optional<PuestoDTO> update(Long id, PuestoRequest request) {
        validatePuestoBusinessRules(request);
        return puestoRepository.findById(id).map(puesto -> {
                    puestoMapper.updateEntityFromRequest(request, puesto);
                    Puesto updatedPuesto = puestoRepository.save(puesto);
                    return puestoMapper.toDto(updatedPuesto);
                });
    }

    public void deleteById(Long id) {
        puestoRepository.deleteById(id);
    }
    private void validatePuestoBusinessRules(PuestoRequest request) {

        if (request.salarioBase() < 1000) {
            throw new PuestoBusinessException(
                    String.format("El salario base no puede ser menor a %.2f", 1000.00)
            );
        }


        if (!List.of("JR", "SSR", "SR", "Lead", "Manager").contains(request.nivel().toUpperCase())) {
            throw new PuestoBusinessException(
                    "Nivel inválido. Valores permitidos: JR, SSR, SR, Lead, Manager"
            );
        }


        if (contienePalabrasProhibidas(request.descripcion())) {
            throw new PuestoBusinessException(
                    "La descripción contiene términos no permitidos"
            );
        }
    }

    private boolean contienePalabrasProhibidas(String descripcion) {
        List<String> palabrasProhibidas = List.of("temporal", "provisional", "sin beneficios");
        return palabrasProhibidas.stream()
                .anyMatch(palabra -> descripcion.toLowerCase().contains(palabra));
    }
}