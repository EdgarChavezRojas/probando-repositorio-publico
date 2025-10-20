package org.example.apprrhh.boletaEgreso.application;

import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoDTO;
import org.example.apprrhh.boletaEgreso.application.dto.BoletaEgresoRequest;
import org.example.apprrhh.boletaEgreso.application.mapper.BoletaEgresoMapper;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgreso;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoId;
import org.example.apprrhh.boletaEgreso.domain.BoletaEgresoRepository;
import org.example.apprrhh.boletaEgreso.infrastructure.BoletaEgresoException;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.egresoEmpleado.application.dto.ConsolidadoEgresoDTO;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleado;
import org.example.apprrhh.egresoEmpleado.domain.EgresoEmpleadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BoletaEgresoService {

    private final BoletaEgresoRepository repository;
    private final BoletaPagoRepository boletaPagoRepository;
    private final EgresoEmpleadoRepository egresoEmpleadoRepository;
    private final BoletaEgresoMapper mapper;



    @Transactional
    public BoletaEgresoDTO crear(BoletaEgresoRequest request) {
        validarRequest(request);

        BoletaPago boleta = boletaPagoRepository.findById(request.idBoleta())
                .orElseThrow(() -> new BoletaEgresoException("No se encontró la boleta"));

        EgresoEmpleado egreso = egresoEmpleadoRepository.findById(request.idEgreso())
                .orElseThrow(() -> new BoletaEgresoException("No se encontró el egreso"));

        // Evitar duplicados (PK compuesta)
        if (repository.existsById_IdBoletaAndId_IdEgreso(request.idBoleta(), request.idEgreso())) {
            throw new BoletaEgresoException("Ya existe un registro para esta boleta y egreso");
        }

        BoletaEgreso entity = mapper.toEntity(request);
        entity.setBoletaPago(boleta);
        entity.setEgresoEmpleado(egreso);

        return mapper.toDTO(repository.save(entity));
    }


    @Transactional(readOnly = true)
    public BoletaEgresoDTO buscarPorId(Long idBoleta, Long idEgreso) {
        BoletaEgresoId id = new BoletaEgresoId(idBoleta, idEgreso);
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new BoletaEgresoException("No existe relación Boleta-Egreso"));
    }


    @Transactional(readOnly = true)
    public Page<BoletaEgresoDTO> listar(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional
    public BoletaEgresoDTO actualizar(Long idBoleta, Long idEgreso, BigDecimal nuevoMonto) {
        if (nuevoMonto == null || nuevoMonto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BoletaEgresoException("El monto debe ser mayor a 0");
        }

        BoletaEgresoId id = new BoletaEgresoId(idBoleta, idEgreso);
        BoletaEgreso existente = repository.findById(id)
                .orElseThrow(() -> new BoletaEgresoException("No existe la relación Boleta-Egreso"));

        existente.setMonto(nuevoMonto);

        return mapper.toDTO(repository.save(existente));
    }

    @Transactional
    public void eliminar(Long idBoleta, Long idEgreso) {
        BoletaEgresoId id = new BoletaEgresoId(idBoleta, idEgreso);
        if (!repository.existsById(id)) {
            throw new BoletaEgresoException("No existe la relación para eliminar");
        }
        repository.deleteById(id);
    }
    @Transactional(readOnly = true)
    public Page<BoletaEgresoDTO> obtenerPorBoleta(Long idBoleta, Pageable pageable) {
        return repository.findByBoleta(idBoleta, pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<BoletaEgresoDTO> obtenerPorEgreso(Long idEgreso, Pageable pageable) {
        return repository.findByEgreso(idEgreso, pageable).map(mapper::toDTO);
    }
    @Transactional(readOnly = true)
    public List<ConsolidadoEgresoDTO> obtenerConsolidadoEmpleado(Long idEmpleado) {
        if (idEmpleado == null || idEmpleado <= 0) {
            throw new BoletaEgresoException("El idEmpleado es inválido");
        }
        return repository.obtenerConsolidadoPorEmpleado(idEmpleado);
    }
    @Transactional(readOnly = true)
    public byte[] generarReportePorBoleta(Long idBoletaPago) throws IOException {
        BoletaPago boleta = boletaPagoRepository.findById(idBoletaPago)
                .orElseThrow(() -> new BoletaEgresoException("Boleta no encontrada"));

        List<BoletaEgreso> egresos = repository.findById_IdBoleta(idBoletaPago);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.beginText();
                cs.newLineAtOffset(50, 750);
                cs.showText("Reporte de Egresos - Boleta");
                cs.endText();

                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.beginText();
                cs.newLineAtOffset(50, 720);
                cs.showText("Empleado: " + boleta.getEmpleado().getNroDoc());
                cs.newLineAtOffset(0, -20);
                cs.showText("Salario: " + boleta.getSalarioBase());
                cs.newLineAtOffset(0, -20);
                cs.showText("Horas Extra : " + boleta.getHorasExtras());
                cs.newLineAtOffset(0, -20);
                cs.showText("Bonos: " + boleta.getBonos());
                cs.newLineAtOffset(0, -20);
                cs.showText("Deducciones: " + boleta.getDeducciones());
                cs.newLineAtOffset(0, -20);
                cs.showText("Neto: " + boleta.getNeto());
                cs.endText();

                // Tabla de egresos
                int y = 600;
                cs.setFont(PDType1Font.HELVETICA, 10);
                for (BoletaEgreso e : egresos) {
                    cs.beginText();
                    cs.newLineAtOffset(50, y);
                    cs.showText("Egreso: " + e.getEgresoEmpleado().getMotivo()
                            + " | Monto: " + e.getMonto()
                            + " | Tipo Egreso: " + (e.getEgresoEmpleado().getTipoEgreso() != null ? e.getEgresoEmpleado().getTipoEgreso().getNombre() : "N/A")
                            + " | Descripcion: " + (e.getEgresoEmpleado().getTipoEgreso() != null ? e.getEgresoEmpleado().getTipoEgreso().getDescripcion() : "N/A")
                    );
                    cs.endText();
                    y -= 20;
                }

                // Total consolidado
                BigDecimal total = egresos.stream()
                        .map(BoletaEgreso::getMonto)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                cs.beginText();
                cs.newLineAtOffset(50, y - 20);
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.showText("Total Egresos: " + total);
                cs.endText();
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }



    // 🔸 Validaciones críticas reutilizables
    private void validarRequest(BoletaEgresoRequest request) {
        // 1. Verificar duplicados
        if (repository.existsById_IdBoletaAndId_IdEgreso(request.idBoleta(), request.idEgreso())) {
            throw new BoletaEgresoException("El egreso ya fue imputado en esta boleta.");
        }

        BoletaPago boleta = boletaPagoRepository.findById(request.idBoleta())
                .orElseThrow(() -> new BoletaEgresoException("Boleta no encontrada"));

        EgresoEmpleado egreso = egresoEmpleadoRepository.findById(request.idEgreso())
                .orElseThrow(() -> new BoletaEgresoException("Egreso no encontrado"));

        // 2. Validar que pertenezcan al mismo empleado
        if (!boleta.getEmpleado().getIdEmpleado().equals(egreso.getEmpleado().getIdEmpleado())) {
            throw new BoletaEgresoException("La boleta y el egreso no corresponden al mismo empleado.");
        }

        // 3. Validar monto
        if (request.monto() == null || request.monto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BoletaEgresoException("El monto debe ser mayor a 0.");
        }

        if (request.monto().compareTo(egreso.getMonto()) > 0) {
            throw new BoletaEgresoException("El monto aplicado excede el egreso original.");
        }
    }
}