package org.example.apprrhh.boletaPago.application;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoDTO;
import org.example.apprrhh.boletaPago.application.dto.BoletaPagoRequest;
import org.example.apprrhh.boletaPago.application.mapper.BoletaPagoMapper;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.boletaPago.infrastructure.BoletaPagoException;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EmpleadoRepository;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoleta;
import org.example.apprrhh.plantillaBoleta.domain.PlantillaBoletaRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoletaPagoService {

    private final BoletaPagoRepository repo;
    private final NominaRepository nominaRepo;
    private final EmpleadoRepository empleadoRepo;
    private final BoletaPagoMapper mapper;
    private final PlantillaBoletaRepository plantillaBoletaRepo;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public BoletaPagoDTO crear(BoletaPagoRequest request) {
        Nomina nomina = nominaRepo.findById(request.idNomina())
                .orElseThrow(() -> new BoletaPagoException("Nómina no encontrada"));
        Empleado empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new BoletaPagoException("Empleado no encontrado"));
        PlantillaBoleta plantillaBoleta = plantillaBoletaRepo.findById(request.idPlantillaBoleta()).orElseThrow(
                () -> new BoletaPagoException("PlantillaBoleta no encontrada")
        );
        if (repo.existsByNominaAndEmpleado(nomina.getIdNomina(), empleado.getIdEmpleado())) {
            throw new BoletaPagoException("Ya existe una boleta para este empleado en la nómina");
        }

        validarValores(request.salarioBase(), request.horasExtras(), request.bonos(), request.deducciones());

        BoletaPago boleta = mapper.toEntity(request);
        boleta.setNomina(nomina);
        boleta.setEmpleado(empleado);
        boleta.setNeto(calcularNeto(
                request.salarioBase(),
                request.horasExtras(),
                request.bonos(),
                request.deducciones()
        ));
        boleta.setPlantillaBoleta(plantillaBoleta);
        boleta = repo.save(boleta);

        // Evento: boleta disponible
        publisher.publishEvent(new org.example.apprrhh.notificacion.application.event.BoletaPagoDisponibleEvent(
                boleta.getEmpleado().getIdEmpleado(),
                boleta.getIdBoletaPago(),
                boleta.getNomina().getPeriodo()
        ));
        return mapper.toDTO(boleta);
    }

    @Transactional
    public BoletaPagoDTO actualizar(Long idBoleta, BoletaPagoRequest request) {
        BoletaPago boleta = repo.findById(idBoleta)
                .orElseThrow(() -> new BoletaPagoException("Boleta no encontrada"));

        Nomina nomina = nominaRepo.findById(request.idNomina())
                .orElseThrow(() -> new BoletaPagoException("Nómina no encontrada"));
        Empleado empleado = empleadoRepo.findById(request.idEmpleado())
                .orElseThrow(() -> new BoletaPagoException("Empleado no encontrado"));
        PlantillaBoleta plantillaBoleta = plantillaBoletaRepo.findById(request.idPlantillaBoleta()).orElseThrow(
                () -> new BoletaPagoException("PlantillaBoleta no encontrada")
        );
        validarValores(request.salarioBase(), request.horasExtras(), request.bonos(), request.deducciones());

        boleta.setNomina(nomina);
        boleta.setEmpleado(empleado);
        boleta.setSalarioBase(request.salarioBase());
        boleta.setHorasExtras(request.horasExtras() != null ? request.horasExtras() : 0.0);
        boleta.setBonos(request.bonos() != null ? request.bonos() : 0.0);
        boleta.setDeducciones(request.deducciones() != null ? request.deducciones() : 0.0);
        boleta.setNeto(setNeto(boleta));
        boleta.setPlantillaBoleta(plantillaBoleta);

        boleta = repo.save(boleta);
        // Re-publicar evento por actualización
        publisher.publishEvent(new org.example.apprrhh.notificacion.application.event.BoletaPagoDisponibleEvent(
                boleta.getEmpleado().getIdEmpleado(),
                boleta.getIdBoletaPago(),
                boleta.getNomina().getPeriodo()
        ));
        return mapper.toDTO(boleta);
    }

    @Transactional
    public void eliminar(Long idBoleta) {
        if (!repo.existsById(idBoleta)) {
            throw new BoletaPagoException("Boleta no encontrada");
        }
        repo.deleteById(idBoleta);
    }

    @Transactional
    public BoletaPagoDTO obtener(Long idBoleta) {
        return repo.findById(idBoleta).map(mapper::toDTO)
                .orElseThrow(() -> new BoletaPagoException("Boleta no encontrada"));
    }

    @Transactional
    public List<BoletaPagoDTO> listar(Pageable pageable) {
        return repo.findAll(pageable).stream().map(mapper::toDTO).toList();
    }

    @Transactional
    public List<BoletaPagoDTO> buscarPorEmpleadoDoc(String nroDoc, Pageable pageable) {
        return repo.findByEmpleadoNroDoc(nroDoc, pageable)
                .stream().map(mapper::toDTO).toList();
    }

    @Transactional
    public List<BoletaPagoDTO> listarPorNomina(Long idNomina) {
        return repo.findByNomina(idNomina)
                .stream().map(mapper::toDTO).toList();
    }


    private void validarValores(Double base, Double extras, Double bonos, Double deducciones) {
        if (base == null || base < 0) {
            throw new BoletaPagoException("El salario base es obligatorio y no puede ser negativo");
        }
        if (extras != null && extras < 0) {
            throw new BoletaPagoException("Las horas extras no pueden ser negativas");
        }
        if (bonos != null && bonos < 0) {
            throw new BoletaPagoException("Los bonos no pueden ser negativos");
        }
        if (deducciones != null && deducciones < 0) {
            throw new BoletaPagoException("Las deducciones no pueden ser negativas");
        }
    }
    private double setNeto(BoletaPago boleta) {
        return calcularNeto(
                boleta.getSalarioBase(),
                boleta.getHorasExtras(),
                boleta.getBonos(),
                boleta.getDeducciones()
        );

    }
    private double calcularNeto(Double base, Double extras, Double bonos, Double deducciones) {
        double neto = (base != null ? base : 0.0)
                + (extras != null ? extras : 0.0)
                + (bonos != null ? bonos : 0.0)
                - (deducciones != null ? deducciones : 0.0);

        if (neto < 0) {
            throw new BoletaPagoException("El neto no puede ser negativo");
        }
        return neto;
    }
}