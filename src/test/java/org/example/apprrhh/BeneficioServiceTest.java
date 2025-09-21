package org.example.apprrhh;



import org.example.apprrhh.beneficio.application.BeneficioService;
import org.example.apprrhh.beneficio.application.dto.BeneficioDTO;
import org.example.apprrhh.beneficio.application.dto.BeneficioRequest;
import org.example.apprrhh.beneficio.application.mapper.BeneficioMapper;
import org.example.apprrhh.beneficio.domain.Beneficio;
import org.example.apprrhh.beneficio.domain.BeneficioRepository;
import org.example.apprrhh.beneficio.infrastructure.BeneficioBusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock
    private BeneficioRepository beneficioRepository;

    @Mock
    private BeneficioMapper beneficioMapper;

    @InjectMocks
    private BeneficioService beneficioService;

    @Test
    void findAllReturnsMappedBeneficios() {
        Pageable pageable = PageRequest.of(0, 10);
        PageImpl<Beneficio> beneficiosPage = new PageImpl<>(List.of(new Beneficio()));
        BeneficioDTO beneficioDTO = new BeneficioDTO(1L, "nombre", "descripcion", "SALUD");

        when(beneficioRepository.findAll(pageable)).thenReturn(beneficiosPage);
        when(beneficioMapper.toDto(any(Beneficio.class))).thenReturn(beneficioDTO);

        List<BeneficioDTO> result = beneficioService.findAll(pageable);

        assertEquals(1, result.size());
        assertEquals(beneficioDTO, result.getFirst());
    }

    @Test
    void findByIdReturnsMappedBeneficioWhenExists() {
        Long id = 1L;
        Beneficio beneficio = new Beneficio();
        BeneficioDTO beneficioDTO = new BeneficioDTO(1L, "nombre", "descripcion", "SALUD");

        when(beneficioRepository.findById(id)).thenReturn(Optional.of(beneficio));
        when(beneficioMapper.toDto(beneficio)).thenReturn(beneficioDTO);

        Optional<BeneficioDTO> result = beneficioService.findById(id);

        assertTrue(result.isPresent());
        assertEquals(beneficioDTO, result.get());
    }

    @Test
    void findByIdReturnsEmptyWhenNotExists() {
        Long id = 1L;

        when(beneficioRepository.findById(id)).thenReturn(Optional.empty());

        Optional<BeneficioDTO> result = beneficioService.findById(id);

        assertTrue(result.isEmpty());
    }

    @Test
    void createThrowsExceptionForInvalidTipo() {
        BeneficioRequest request = new BeneficioRequest("nombre", "descripcion", "INVALIDO");

        Exception exception = assertThrows(BeneficioBusinessException.class, () -> {
            beneficioService.create(request);
        });

        assertEquals("Tipo de beneficio no válido. Valores permitidos: [SALUD, COMEDOR, TRANSPORTE, EDUCACION, OTROS]", exception.getMessage());
    }

    @Test
    void createThrowsExceptionForDuplicateNombre() {
        BeneficioRequest request = new BeneficioRequest("nombre", "descripcion", "SALUD");

        when(beneficioRepository.existsByNombreIgnoreCase(request.nombre())).thenReturn(true);

        Exception exception = assertThrows(BeneficioBusinessException.class, () -> beneficioService.create(request));

        assertEquals("Ya existe un beneficio con el mismo nombre", exception.getMessage());
    }

    @Test
    void createThrowsExceptionForProhibitedWordsInDescripcion() {
        BeneficioRequest request = new BeneficioRequest("nombre", "descripcion provisional", "SALUD");

        Exception exception = assertThrows(BeneficioBusinessException.class, () -> {
            beneficioService.create(request);
        });

        assertEquals("La descripción contiene términos no permitidos", exception.getMessage());
    }

    @Test
    void createSavesAndReturnsMappedBeneficio() {
        BeneficioRequest request = new BeneficioRequest("nombre", "descripcion", "SALUD");
        Beneficio beneficio = new Beneficio();
        BeneficioDTO beneficioDTO = new BeneficioDTO(1L, "nombre", "descripcion", "SALUD");

        when(beneficioMapper.toEntity(request)).thenReturn(beneficio);
        when(beneficioRepository.save(beneficio)).thenReturn(beneficio);
        when(beneficioMapper.toDto(beneficio)).thenReturn(beneficioDTO);

        BeneficioDTO result = beneficioService.create(request);

        assertEquals(beneficioDTO, result);
    }

    @Test
    void updateReturnsUpdatedBeneficioWhenExists() {
        Long id = 1L;
        BeneficioRequest request = new BeneficioRequest("nombre", "descripcion", "SALUD");
        Beneficio beneficio = new Beneficio();
        Beneficio updatedBeneficio = new Beneficio();
        BeneficioDTO beneficioDTO = new BeneficioDTO(1L, "nombre", "descripcion", "SALUD");

        when(beneficioRepository.findById(id)).thenReturn(Optional.of(beneficio));
        when(beneficioRepository.save(beneficio)).thenReturn(updatedBeneficio);
        when(beneficioMapper.toDto(updatedBeneficio)).thenReturn(beneficioDTO);

        Optional<BeneficioDTO> result = beneficioService.update(id, request);

        assertTrue(result.isPresent());
        assertEquals(beneficioDTO, result.get());
    }

    @Test
    void updateReturnsEmptyWhenBeneficioNotExists() {
        Long id = 1L;
        BeneficioRequest request = new BeneficioRequest("nombre", "descripcion", "SALUD");

        when(beneficioRepository.findById(id)).thenReturn(Optional.empty());

        Optional<BeneficioDTO> result = beneficioService.update(id, request);

        assertTrue(result.isEmpty());
    }

    @Test
    void deleteByIdDeletesBeneficio() {
        Long id = 1L;

        beneficioService.deleteById(id);

        verify(beneficioRepository).deleteById(id);
    }

    @Test
    void searchByNombreReturnsMappedPage() {
        String query = "nombre";
        Pageable pageable = PageRequest.of(0, 10);
        PageImpl<Beneficio> beneficiosPage = new PageImpl<>(List.of(new Beneficio()));
        BeneficioDTO beneficioDTO = new BeneficioDTO(1L, "nombre", "descripcion", "SALUD");

        when(beneficioRepository.searchByNombre(query, pageable)).thenReturn(beneficiosPage);
        when(beneficioMapper.toDto(any(Beneficio.class))).thenReturn(beneficioDTO);

        Page<BeneficioDTO> result = beneficioService.searchByNombre(query, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(beneficioDTO, result.getContent().getFirst());
    }

    @Test
    void searchByTipoReturnsMappedPage() {
        String tipo = "SALUD";
        Pageable pageable = PageRequest.of(0, 10);
        PageImpl<Beneficio> beneficiosPage = new PageImpl<>(List.of(new Beneficio()));
        BeneficioDTO beneficioDTO = new BeneficioDTO(1L, "nombre", "descripcion", "SALUD");

        when(beneficioRepository.searchByTipo(tipo, pageable)).thenReturn(beneficiosPage);
        when(beneficioMapper.toDto(any(Beneficio.class))).thenReturn(beneficioDTO);

        Page<BeneficioDTO> result = beneficioService.searchByTipo(tipo, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(beneficioDTO, result.getContent().getFirst());
    }
}
