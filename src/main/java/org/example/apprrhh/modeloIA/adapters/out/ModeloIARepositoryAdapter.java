package org.example.apprrhh.modeloIA.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.modeloIA.domain.ModeloIA;
import org.example.apprrhh.modeloIA.domain.ModeloIARepository;
import org.example.apprrhh.modeloIA.domain.TipoModelo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Service
@RequiredArgsConstructor
public class ModeloIARepositoryAdapter implements ModeloIARepository {
    private final ModeloIAJpaRepository jpaRepository;

    @Override
    public ModeloIA save(ModeloIA entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public Optional<ModeloIA> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public boolean existsByNombreAndVersion(String nombre, String version) {
        return jpaRepository.existsByNombreAndVersion(nombre, version);
    }

    @Override
    public Page<ModeloIA> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public List<ModeloIA> findVersionesByNombre(String nombre) {
        return jpaRepository.findVersionesByNombre(nombre);
    }

    @Override
    public Page<ModeloIA> findRecientes(Pageable pageable) {
        return jpaRepository.findRecientes(pageable);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public List<Object[]> obtenerEstadisticasGlobales() {
        return jpaRepository.obtenerEstadisticasGlobales();
    }

    @Override
    public Optional<ModeloIA> findByNombreAndVersion(String nombre, String version) {
        return jpaRepository.findByNombreAndVersion(nombre, version);
    }


    @Override
    public Page<ModeloIA> findByTipo(TipoModelo tipo, Pageable pageable) {
        return jpaRepository.findByTipo(tipo, pageable);
    }

    @Override
    public Page<ModeloIA> findByPeriodo(LocalDateTime desde, LocalDateTime hasta, Pageable pageable) {
        return jpaRepository.findByPeriodo(desde, hasta, pageable);
    }

}
