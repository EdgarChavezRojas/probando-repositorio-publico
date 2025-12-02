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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.ByteArrayOutputStream;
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
    public Page<BoletaPagoDTO> listarPorNomina(Long idNomina, Pageable pageable) {
        return repo.findByNomina(idNomina, pageable).map(mapper::toDTO);
    }

    public byte[] exportarPDF(Long idBoleta) {
        BoletaPago boleta = repo.findById(idBoleta)
                .orElseThrow(() -> new BoletaPagoException("Boleta no encontrada"));
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                content.setFont(PDType1Font.HELVETICA_BOLD, 16);
                content.beginText();
                content.setLeading(18f);
                content.newLineAtOffset(50, 750);
                escribirTitulo(content);
                escribirDatosBoleta(content, boleta);
                escribirDatosNomina(content, boleta.getNomina());
                escribirDatosEmpleado(content, boleta.getEmpleado());
                content.endText();
            }
            doc.save(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new BoletaPagoException("Error al generar PDF: %s".formatted(e.getMessage()));
        }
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



    private void escribirTitulo(PDPageContentStream content) throws Exception {
        content.showText("Boleta de Pago");
        content.newLine();
        content.setFont(PDType1Font.HELVETICA, 12);
    }

    private void escribirDatosBoleta(PDPageContentStream content, BoletaPago boleta) throws Exception {
        content.showText("ID Boleta: %d".formatted(boleta.getIdBoletaPago()));
        content.newLine();
        content.showText("Salario Base: %.2f".formatted(boleta.getSalarioBase()));
        content.newLine();
        content.showText("Horas Extras: %.2f".formatted(boleta.getHorasExtras()));
        content.newLine();
        content.showText("Bonos: %.2f".formatted(boleta.getBonos()));
        content.newLine();
        content.showText("Deducciones: %.2f".formatted(boleta.getDeducciones()));
        content.newLine();
        content.showText("Neto: %.2f".formatted(boleta.getNeto()));
        content.newLine();
    }

    private void escribirDatosNomina(PDPageContentStream content, Nomina nomina) throws Exception {
        content.showText("Periodo Nómina: %s".formatted(nomina.getPeriodo()));
        content.newLine();
        content.showText("Estado Nómina: %s".formatted(nomina.getEstado()));
        content.newLine();
    }

    private void escribirDatosEmpleado(PDPageContentStream content, Empleado empleado) throws Exception {
        content.showText("Empleado: Documento %s, Tipo %s".formatted(empleado.getNroDoc(), empleado.getTipoDoc()));
        content.newLine();
    }
}
