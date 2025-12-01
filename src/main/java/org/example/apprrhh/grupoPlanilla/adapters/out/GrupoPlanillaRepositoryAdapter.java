package org.example.apprrhh.grupoPlanilla.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanillaRepository;
import org.example.apprrhh.grupoPlanilla.domain.TipoCiclo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GrupoPlanillaRepositoryAdapter implements GrupoPlanillaRepository {

    private final GrupoPlanillaJpaRepository jpa;

    @Override
    public GrupoPlanilla save(GrupoPlanilla entity) {
        return jpa.save(entity);
    }

    @Override
    public Optional<GrupoPlanilla> findById(Long idGrupo) {
        return jpa.findById(idGrupo);
    }

    @Override
    public Page<GrupoPlanilla> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long idGrupo) {
        jpa.deleteById(idGrupo);
    }

    @Override
    public boolean existsById(Long idGrupo) {
        return jpa.existsById(idGrupo);
    }

    @Override
    public Page<GrupoPlanilla> findByNombreContainingIgnoreCase(String nombre, Pageable pageable) {
        return jpa.findByNombreContainingIgnoreCase(nombre, pageable);
    }

    @Override
    public Page<GrupoPlanilla> findBySucursalId(Long idSucursal, Pageable pageable) {
        return jpa.findBySucursal_IdSucursal(idSucursal, pageable);
    }

    @Override
    public Page<GrupoPlanilla> findByTipoCiclo(TipoCiclo tipoCiclo, Pageable pageable) {
        return jpa.findByTipoCiclo(tipoCiclo, pageable);
    }

    @Override
    public boolean existsNombreBySucursal(Long idSucursal, String nombre) {
        return jpa.existsBySucursal_IdSucursalAndNombreIgnoreCase(idSucursal, nombre);
    }

    @Override
    public Optional<GrupoPlanilla> findByIdWithEmpleados(Long id) {
        return jpa.findByIdWithEmpleados(id);
    }
}