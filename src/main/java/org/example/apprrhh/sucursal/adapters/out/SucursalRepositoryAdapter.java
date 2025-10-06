package org.example.apprrhh.sucursal.adapters.out;

import lombok.RequiredArgsConstructor;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.example.apprrhh.sucursal.domain.SucursalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SucursalRepositoryAdapter implements SucursalRepository {
    private final SucursalJpaRepository jpa;

    @Override
    public Sucursal save(Sucursal sucursal) {
        return jpa.save(sucursal);
    }

    @Override
    public Optional<Sucursal> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Page<Sucursal> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public void deleteById(Long id) {
        jpa.deleteById(id);
    }

    @Override
    public Optional<Sucursal> findByNombreAndDireccionAndCiudadAndPais(String nombre, String direccion, String ciudad, String pais) {
        return jpa.findByNombreAndDireccionAndCiudadAndPais(nombre, direccion, ciudad, pais);
    }

    @Override
    public Page<Sucursal> findByEstado(Boolean estado, Pageable pageable) {
        return jpa.findByEstado(estado, pageable);
    }
}
