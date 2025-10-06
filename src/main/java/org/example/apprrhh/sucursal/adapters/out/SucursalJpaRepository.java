package org.example.apprrhh.sucursal.adapters.out;

import org.example.apprrhh.sucursal.domain.Sucursal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SucursalJpaRepository extends JpaRepository<Sucursal,Long> {
    Optional<Sucursal> findByNombreAndDireccionAndCiudadAndPais(String nombre, String direccion, String ciudad, String pais);
    Page<Sucursal> findByEstado(Boolean estado, Pageable pageable);
}
