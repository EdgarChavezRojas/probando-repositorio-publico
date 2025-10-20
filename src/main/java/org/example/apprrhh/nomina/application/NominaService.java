package org.example.apprrhh.nomina.application;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.apprrhh.TipoPago.domain.TipoPago;
import org.example.apprrhh.TipoPago.domain.TipoPagoRepository;
import org.example.apprrhh.boletaPago.domain.BoletaPago;
import org.example.apprrhh.boletaPago.domain.BoletaPagoRepository;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacion;
import org.example.apprrhh.flujoAprobacion.domain.FlujoAprobacionRepository;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanilla;
import org.example.apprrhh.grupoPlanilla.domain.GrupoPlanillaRepository;
import org.example.apprrhh.nomina.application.dto.ExportResult;
import org.example.apprrhh.nomina.application.dto.NominaDTO;
import org.example.apprrhh.nomina.application.dto.NominaRequest;
import org.example.apprrhh.nomina.application.mapper.NominaMapper;
import org.example.apprrhh.nomina.domain.EstadoNomina;
import org.example.apprrhh.nomina.domain.Nomina;
import org.example.apprrhh.nomina.domain.NominaRepository;
import org.example.apprrhh.nomina.infrastructure.NominaException;
import org.example.apprrhh.notificacion.application.event.NominaEstadoEvent;
import org.example.apprrhh.plantillaPlanilla.domain.PlantillaPlanillaRepository;
import org.example.apprrhh.shared.config.PaginationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;


@Service
@RequiredArgsConstructor
public class NominaService {

    private final NominaRepository nominaRepo;
    private final GrupoPlanillaRepository grupoRepo;
    private final TipoPagoRepository tipoPagoRepo;
    private final NominaMapper mapper;
    private final FlujoAprobacionRepository flujoRepo;
    private final BoletaPagoRepository boletaRepo;
    private final PlantillaPlanillaRepository plantillaPlanillaRepository;
    private final ApplicationEventPublisher publisher;
    private final PaginationProperties paginationProperties;

    @Transactional
    public NominaDTO crear(NominaRequest request) {
        GrupoPlanilla grupo = getGrupo(request.idGrupo());
        TipoPago tipoPago = getTipoPago(request.idTipoPago());
        PlantillaPlanilla plantillaPlanilla = getPlantilla(request.idPlantillaPlanilla());
        FlujoAprobacion flujo = getFlujo(request.idFlujoAprobacion());

        assertPeriodoUnico(grupo.getIdGrupoPlanilla(), request.periodo(), null);
        Nomina nomina = mapper.toEntity(request);
        nomina.setGrupoPlanilla(grupo);
        nomina.setTipoPago(tipoPago);
        nomina.setFlujoAprobacion(flujo);
        nomina.setEstado(EstadoNomina.BORRADOR);
        nomina.setPlantillaPlanilla(plantillaPlanilla);
        return mapper.toDTO(nominaRepo.save(nomina));
    }

    @Transactional
    public NominaDTO actualizar(Long idNomina, NominaRequest request) {
        Nomina nomina = nominaRepo.findById(idNomina)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));

        TipoPago tipoPago = getTipoPago(request.idTipoPago());
        GrupoPlanilla grupo = getGrupo(request.idGrupo());
        PlantillaPlanilla plantillaPlanilla = getPlantilla(request.idPlantillaPlanilla());
        FlujoAprobacion flujo = null;
        if (request.idFlujoAprobacion() != null) {
            flujo = getFlujo(request.idFlujoAprobacion());
        }
        assertPeriodoUnico(grupo.getIdGrupoPlanilla(), request.periodo(), idNomina);
        nomina.setGrupoPlanilla(grupo);
        nomina.setTipoPago(tipoPago);
        nomina.setPeriodo(request.periodo());
        nomina.setFechaProceso(request.fechaProceso());
        nomina.setFlujoAprobacion(flujo);
        nomina.setPlantillaPlanilla(plantillaPlanilla);

        return mapper.toDTO(nominaRepo.save(nomina));
    }

    @Transactional
    public void eliminar(Long idNomina) {
        var n = nominaRepo.findById(idNomina)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));
        assertEditable(n);

        if (isBoletasGeneradas(idNomina)) {
            throw new NominaException("No se puede eliminar: la nómina ya tiene boletas generadas");
        }
        nominaRepo.deleteById(idNomina);
    }

    @Transactional
    public NominaDTO obtener(Long idNomina) {
        return nominaRepo.findById(idNomina).map(mapper::toDTO)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));
    }

    @Transactional
    public List<NominaDTO> listar() {
        return nominaRepo.findAll().stream().map(mapper::toDTO).toList();
    }


    @Transactional
    public NominaDTO generar(Long idNomina) {
        var nomina = nominaRepo.findById(idNomina)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));
        if (nomina.getEstado() != EstadoNomina.BORRADOR && nomina.getEstado() != EstadoNomina.REVERTIDA) {
            throw new NominaException("Solo se puede generar desde BORRADOR o REVERTIDA");
        }


        nomina.setFechaProceso(LocalDate.now());
        nomina.setEstado(EstadoNomina.PENDIENTE);

        return getNominaDTO(idNomina, nomina);
    }


    @Transactional
    public NominaDTO aprobar(Long idNomina) {
        var n = nominaRepo.findById(idNomina)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));

        if (n.getEstado() != EstadoNomina.PENDIENTE) {
            throw new NominaException("Solo se puede aprobar una nómina en estado PENDIENTE");
        }
        if (!isBoletasGeneradas(idNomina)) {
            throw new NominaException("No se puede aprobar: la nómina no tiene boletas generadas");
        }

        n.setEstado(EstadoNomina.APROBADA);
        return getNominaDTO(idNomina, n);
    }

    private NominaDTO getNominaDTO(Long idNomina, Nomina n) {
        nominaRepo.save(n);
        publicarEventosNomina(idNomina, n.getEstado(), n.getPeriodo());
        return mapper.toDTO(n);
    }


    @Transactional
    public NominaDTO contabilizar(Long idNomina) {
        var n = nominaRepo.findById(idNomina)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));

        if (n.getEstado() != EstadoNomina.APROBADA) {
            throw new NominaException("Solo se puede contabilizar una nómina APROBADA");
        }
        if (!isBoletasGeneradas(idNomina)) {
            throw new NominaException("No se puede contabilizar: no hay boletas generadas");
        }

        n.setEstado(EstadoNomina.CONTABILIZADA);
        n = nominaRepo.save(n);
        publicarEventosNomina(idNomina, n.getEstado(), n.getPeriodo());
        return mapper.toDTO(n);
    }


    @Transactional
    public NominaDTO revertir(Long idNomina) {
        var n = nominaRepo.findById(idNomina)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));

        if (n.getEstado() == EstadoNomina.BORRADOR) {
            throw new NominaException("La nómina ya está en BORRADOR");
        }

        // Publicar evento de reversión antes de dejarla en BORRADOR
        publicarEventosNomina(idNomina, EstadoNomina.REVERTIDA, n.getPeriodo());

        n.setEstado(EstadoNomina.BORRADOR);
        n = nominaRepo.save(n);
        publicarEventosNomina(idNomina, n.getEstado(), n.getPeriodo());
        return mapper.toDTO(n);
    }



    @Transactional
    public List<NominaDTO> buscarPorPeriodo(String periodoLike) {
        return nominaRepo.findByPeriodoContainingIgnoreCase(periodoLike)
                .stream().map(mapper::toDTO).toList();
    }

    @Transactional
    public ExportResult exportar(Long idNomina, String formato) {
        var n = nominaRepo.findById(idNomina)
                .orElseThrow(() -> new NominaException("Nómina no encontrada"));
        if (!isBoletasGeneradas(idNomina)) {
            throw new NominaException("No se puede exportar: no hay boletas generadas");
        }
        // Obtener información enriquecida de las entidades relacionadas usando los repository
        var grupo = n.getGrupoPlanilla() != null ? grupoRepo.findById(n.getGrupoPlanilla().getIdGrupoPlanilla()).orElse(null) : null;
        var tipoPago = n.getTipoPago() != null ? tipoPagoRepo.findById(n.getTipoPago().getIdTipoPago()).orElse(null) : null;
        var plantilla = n.getPlantillaPlanilla() != null ? plantillaPlanillaRepository.findById(n.getPlantillaPlanilla().getIdPlantillaPlanilla()).orElse(null) : null;
        var flujo = n.getFlujoAprobacion() != null ? flujoRepo.findById(n.getFlujoAprobacion().getIdFlujoAprobacion()).orElse(null) : null;
        String base = String.format(
                "NOMINA %d\nGRUPO: %d - %s\nPERIODO: %s\nESTADO: %s\nFECHA_PROCESO: %s\nTIPO PAGO: %d - %s\nPLANTILLA: %d - %s\nFLUJO APROBACION: %s\n",
                n.getIdNomina(),
                grupo != null ? grupo.getIdGrupoPlanilla() : Objects.requireNonNull(n.getGrupoPlanilla()).getIdGrupoPlanilla(),
                grupo != null ? grupo.getNombre() : "",
                n.getPeriodo(),
                n.getEstado(),
                n.getFechaProceso(),
                tipoPago != null ? tipoPago.getIdTipoPago() : Objects.requireNonNull(n.getTipoPago()).getIdTipoPago(),
                tipoPago != null ? tipoPago.getNombre() : "",
                plantilla != null ? plantilla.getIdPlantillaPlanilla() : Objects.requireNonNull(n.getPlantillaPlanilla()).getIdPlantillaPlanilla(),
                plantilla != null ? plantilla.getNombre() : "",
                flujo != null ? flujo.getNombre() : "No aplica"
        );
        String fileName;
        String contentType;
        byte[] bytes;
        if ("pdf".equalsIgnoreCase(formato)) {
            fileName = "nomina-" + n.getIdNomina() + ".pdf";
            contentType = "application/pdf";
            try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                PDPageContentStream contentStream = new PDPageContentStream(document, page);
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 750);
                for (String line : base.split("\\n")) {
                    contentStream.showText(line);
                    contentStream.newLineAtOffset(0, -20);
                }
                contentStream.endText();
                contentStream.close();
                document.save(out);
                bytes = out.toByteArray();
            } catch (Exception e) {
                throw new NominaException("Error generando PDF: " + e.getMessage());
            }
        } else if ("excel".equalsIgnoreCase(formato) || "xlsx".equalsIgnoreCase(formato)) {
            fileName = "nomina-" + n.getIdNomina() + ".xlsx";
            contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            bytes = base.getBytes();
        } else {
            throw new NominaException("Formato inválido. Usa 'pdf' o 'excel'");
        }
        return new ExportResult(fileName, bytes, contentType);
    }


    private boolean isBoletasGeneradas(Long idNomina) {
        return boletaRepo.existsByNomina_IdNomina(idNomina);
    }

    private void assertEditable(Nomina n) {
        if (n.getEstado() != EstadoNomina.BORRADOR) {
            throw new NominaException("Solo se puede editar o eliminar una nómina en estado BORRADOR");
        }
    }

    private void assertPeriodoUnico(Long idGrupo, String periodo, Long excluirIdNomina) {
        boolean exists = nominaRepo.existsByGrupoPlanillaAndPeriodo(idGrupo, periodo);
        if (!exists) return;

        if (excluirIdNomina == null) {
            throw new NominaException("Ya existe una nómina para el grupo y periodo especificados");
        }
        // validar que el existente no sea ésta misma
        var repetidas = nominaRepo.findByPeriodoContainingIgnoreCase(periodo).stream()
                .filter(n -> Objects.equals(n.getGrupoPlanilla().getIdGrupoPlanilla(), idGrupo))
                .toList();
        if (!repetidas.isEmpty() && !Objects.equals(repetidas.getFirst().getIdNomina(), excluirIdNomina)) {
            throw new NominaException("Ya existe una nómina para el grupo y periodo especificados");
        }
    }


    private GrupoPlanilla getGrupo(Long idGrupo) {
        return grupoRepo.findById(idGrupo)
                .orElseThrow(() -> new NominaException("Grupo de planilla no encontrado"));
    }
    private TipoPago getTipoPago(Long idTipoPago) {
        return tipoPagoRepo.findById(idTipoPago)
                .orElseThrow(() -> new NominaException("Tipo de pago no encontrado"));
    }
    private PlantillaPlanilla getPlantilla(Long idPlantilla) {
        return plantillaPlanillaRepository.findById(idPlantilla)
                .orElseThrow(() -> new NominaException("Plantilla de planilla no encontrada"));
    }
    private FlujoAprobacion getFlujo(Long idFlujo) {
        return flujoRepo.findById(idFlujo)
                .orElseThrow(() -> new NominaException("Flujo de aprobación no encontrado"));
    }


    private void publicarEventosNomina(Long idNomina, EstadoNomina estado, String periodo) {
        int page = 0;
        Page<BoletaPago> boletasPage;
        do {
            boletasPage = boletaRepo.findByNomina(idNomina, PageRequest.of(page, paginationProperties.getPageSizeEvents()));
            boletasPage.forEach(b -> publisher.publishEvent(new NominaEstadoEvent(
                    b.getEmpleado().getIdEmpleado(),
                    idNomina,
                    estado,
                    periodo
            )));
            page++;
        } while (boletasPage.hasNext());
    }
}
