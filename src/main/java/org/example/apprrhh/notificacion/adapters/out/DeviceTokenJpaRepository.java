package org.example.apprrhh.notificacion.adapters.out;

import org.example.apprrhh.notificacion.domain.DeviceToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceTokenJpaRepository extends JpaRepository<DeviceToken, Long> {
    List<DeviceToken> findByEmpleado_IdEmpleadoAndActivoTrue(Long idEmpleado);
    Optional<DeviceToken> findByToken(String token);
    boolean existsByToken(String token);
}