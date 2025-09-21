package org.example.apprrhh.boletaEgreso.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoletaEgresoId implements Serializable {

    @Column(name = "id_boleta")
    private Long idBoleta;

    @Column(name = "id_egreso")
    private Long idEgreso;
}