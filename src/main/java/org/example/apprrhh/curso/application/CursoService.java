package org.example.apprrhh.curso.application;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.curso.application.dto.CursoDTO;
import org.example.apprrhh.curso.application.dto.CursoRequest;
import org.example.apprrhh.curso.application.mapper.CursoMapper;
import org.example.apprrhh.curso.domain.Curso;
import org.example.apprrhh.curso.domain.CursoRepository;
import org.example.apprrhh.curso.infrastructure.CursoBusinessException;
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
public class CursoService {
    private final CursoRepository cursoRepository;
    private final CursoMapper cursoMapper;


    @Transactional(readOnly = true)
    public Page<CursoDTO> findAll(Pageable pageable) {
        return cursoRepository.findAll(pageable)
                .map(cursoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Optional<CursoDTO> findById(Long id) {
        return cursoRepository.findById(id)
                .map(cursoMapper::toDto);
    }


    @Transactional
    public CursoDTO create(CursoRequest request) {
        CursoRequest requestSanitizado = sanitizarRequest(request);
        validateBusinessRules(requestSanitizado);
        Curso curso = cursoMapper.toEntity(requestSanitizado);
        curso = cursoRepository.save(curso);
        return cursoMapper.toDto(curso);
    }

    @Transactional
    public Optional<CursoDTO> update(Long id, CursoRequest request) {
        CursoRequest requestSanitizado = sanitizarRequest(request);
        validateBusinessRules(requestSanitizado);
        return cursoRepository.findById(id)
                .map(curso -> {
                    cursoMapper.updateEntityFromRequest(requestSanitizado, curso);
                    Curso updatedCurso = cursoRepository.save(curso);
                    return cursoMapper.toDto(updatedCurso);
                });
    }

    @Transactional
    public void deleteById(Long id) {
        cursoRepository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public Page<CursoDTO> findByCategoria(String categoria, Pageable pageable) {
        return cursoRepository.findByCategoriaIgnoreCase(categoria, pageable)

                .map(cursoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Page<CursoDTO> findByProveedor(String proveedor, Pageable pageable) {
        return cursoRepository.findByProveedorIgnoreCase(proveedor, pageable)

                .map(cursoMapper::toDto)
                ;
    }

    @Transactional(readOnly = true)
    public Page<CursoDTO> findByDuracionBetween(Integer minHoras, Integer maxHoras, Pageable pageable) {
        return cursoRepository.findByDuracionHorasBetween(minHoras, maxHoras, pageable)
                .map(cursoMapper::toDto)
                ;
    }

    private void validateBusinessRules(CursoRequest request) {
        validateUnicidadTitulo(request);
        validateCategoria(request.categoria());
    }

    private void validateUnicidadTitulo(CursoRequest request) {
        if (cursoRepository.existsByTituloAndProveedor(request.titulo(), request.proveedor())) {
            throw new CursoBusinessException(
                    "Ya existe un curso con el título '" + request.titulo() +
                            "' para el proveedor '" + request.proveedor() + "'"
            );
        }
    }

    private void validateCategoria(String categoria) {
        List<String> categoriasPermitidas = List.of(
                "TECNOLOGIA", "DESARROLLO", "GESTION",
                "LIDERAZGO", "VENTAS", "MARKETING",
                "RECURSOS_HUMANOS", "FINANZAS", "OPERACIONES"
        );

        if (!categoriasPermitidas.contains(categoria.toUpperCase())) {
            throw new CursoBusinessException(
                    "Categoría no válida. Valores permitidos: " + String.join(", ", categoriasPermitidas)
            );
        }
    }
    private CursoRequest sanitizarRequest(CursoRequest request) {
        String tituloSanitizado = ValidationUtils.sanitizeXSS(request.titulo());
        String proveedorSanitizado = ValidationUtils.sanitizeXSS(request.proveedor());
        String categoriaSanitizada = ValidationUtils.sanitizeXSS(request.categoria());
        return new CursoRequest(
                tituloSanitizado,
                proveedorSanitizado,
                categoriaSanitizada,
                request.duracionHoras()
        );
    }
}