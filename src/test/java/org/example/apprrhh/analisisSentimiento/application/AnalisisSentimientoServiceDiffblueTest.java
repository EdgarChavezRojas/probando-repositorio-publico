package org.example.apprrhh.analisisSentimiento.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.example.apprrhh.analisisSentimiento.adapters.out.AnalisisSentimientoJpaRepository;
import org.example.apprrhh.analisisSentimiento.adapters.out.AnalisisSentimientoRepositoryAdapter;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO;
import org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoRequest;
import org.example.apprrhh.analisisSentimiento.application.mapper.AnalisisSentimientoMapperImpl;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimiento;
import org.example.apprrhh.analisisSentimiento.domain.AnalisisSentimientoRepository;
import org.example.apprrhh.analisisSentimiento.domain.OrigenSentimiento;
import org.example.apprrhh.analisisSentimiento.infrastructure.AnalisisSentimientoException;
import org.example.apprrhh.auth.domain.AuthProvider;
import org.example.apprrhh.auth.domain.Role;
import org.example.apprrhh.auth.domain.Usuario;
import org.example.apprrhh.departamento.domain.Departamento;
import org.example.apprrhh.empleado.domain.Empleado;
import org.example.apprrhh.empleado.domain.EstadoEmpleado;
import org.example.apprrhh.puesto.domain.Puesto;
import org.example.apprrhh.sucursal.domain.Sucursal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(
        classes = {AnalisisSentimientoService.class, AnalisisSentimientoMapperImpl.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class AnalisisSentimientoServiceDiffblueTest {

    @MockBean
    private AnalisisSentimientoRepository analisisSentimientoRepository;

    @Autowired
    private AnalisisSentimientoService analisisSentimientoService;

    /**
     * Test {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test crear(AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.crear(AnalisisSentimientoRequest)"
    })
    void testCrear() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.crear(
                                new AnalisisSentimientoRequest(1L, OrigenSentimiento.ENCUESTA, null, 10.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test crear(AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.crear(AnalisisSentimientoRequest)"
    })
    void testCrear2() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.crear(
                                new AnalisisSentimientoRequest(1L, OrigenSentimiento.ENCUESTA, "", 10.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test crear(AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.crear(AnalisisSentimientoRequest)"
    })
    void testCrear3() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.crear(
                                new AnalisisSentimientoRequest(
                                        1L, OrigenSentimiento.ENCUESTA, "alice.liddell@example.org", 10.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test crear(AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.crear(AnalisisSentimientoRequest)"
    })
    void testCrear4() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.crear(
                                new AnalisisSentimientoRequest(
                                        1L, OrigenSentimiento.ENCUESTA, "alice.liddell@example.org", null)));
    }

    /**
     * Test {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test crear(AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.crear(AnalisisSentimientoRequest)"
    })
    void testCrear5() {
        // Arrange
        AnalisisSentimientoRepositoryAdapter repository =
                new AnalisisSentimientoRepositoryAdapter(mock(AnalisisSentimientoJpaRepository.class));
        AnalisisSentimientoService analisisSentimientoService =
                new AnalisisSentimientoService(repository, new AnalisisSentimientoMapperImpl());

        // Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.crear(
                                new AnalisisSentimientoRequest(
                                        1L,
                                        OrigenSentimiento.ENCUESTA,
                                        "alice.liddell@example.org",
                                        -1.0000000000000002d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}.
     *
     * <ul>
     *   <li>Then return {@code null}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#crear(AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test crear(AnalisisSentimientoRequest); then return 'null'")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.crear(AnalisisSentimientoRequest)"
    })
    void testCrear_thenReturnNull() {
        // Arrange, Act and Assert
        assertNull(
                analisisSentimientoService.crear(
                        new AnalisisSentimientoRequest(
                                1L, OrigenSentimiento.ENCUESTA, "alice.liddell@example.org", -1.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#actualizar(Long, AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#actualizar(Long,
     * AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test actualizar(Long, AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.actualizar(Long, AnalisisSentimientoRequest)"
    })
    void testActualizar() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.actualizar(
                                1L,
                                new AnalisisSentimientoRequest(
                                        1L, OrigenSentimiento.ENCUESTA, "alice.liddell@example.org", 10.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#actualizar(Long, AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#actualizar(Long,
     * AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test actualizar(Long, AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.actualizar(Long, AnalisisSentimientoRequest)"
    })
    void testActualizar2() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.actualizar(
                                1L, new AnalisisSentimientoRequest(1L, OrigenSentimiento.ENCUESTA, null, 10.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#actualizar(Long, AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#actualizar(Long,
     * AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test actualizar(Long, AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.actualizar(Long, AnalisisSentimientoRequest)"
    })
    void testActualizar3() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.actualizar(
                                1L, new AnalisisSentimientoRequest(1L, OrigenSentimiento.ENCUESTA, "", 10.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#actualizar(Long, AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#actualizar(Long,
     * AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test actualizar(Long, AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.actualizar(Long, AnalisisSentimientoRequest)"
    })
    void testActualizar4() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.actualizar(
                                1L,
                                new AnalisisSentimientoRequest(
                                        1L, OrigenSentimiento.ENCUESTA, "alice.liddell@example.org", -1.0d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#actualizar(Long, AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#actualizar(Long,
     * AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test actualizar(Long, AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.actualizar(Long, AnalisisSentimientoRequest)"
    })
    void testActualizar5() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.actualizar(
                                1L,
                                new AnalisisSentimientoRequest(
                                        1L, OrigenSentimiento.ENCUESTA, "alice.liddell@example.org", null)));
    }

    /**
     * Test {@link AnalisisSentimientoService#actualizar(Long, AnalisisSentimientoRequest)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#actualizar(Long,
     * AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName("Test actualizar(Long, AnalisisSentimientoRequest)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.example.apprrhh.analisisSentimiento.application.dto.AnalisisSentimientoDTO AnalisisSentimientoService.actualizar(Long, AnalisisSentimientoRequest)"
    })
    void testActualizar6() {
        // Arrange
        AnalisisSentimientoRepositoryAdapter repository =
                new AnalisisSentimientoRepositoryAdapter(mock(AnalisisSentimientoJpaRepository.class));
        AnalisisSentimientoService analisisSentimientoService =
                new AnalisisSentimientoService(repository, new AnalisisSentimientoMapperImpl());

        // Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.actualizar(
                                1L,
                                new AnalisisSentimientoRequest(
                                        1L,
                                        OrigenSentimiento.ENCUESTA,
                                        "alice.liddell@example.org",
                                        -1.0000000000000002d)));
    }

    /**
     * Test {@link AnalisisSentimientoService#actualizar(Long, AnalisisSentimientoRequest)}.
     *
     * <ul>
     *   <li>Then return ts toLocalTime toString is {@code 00:00}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#actualizar(Long,
     * AnalisisSentimientoRequest)}
     */
    @Test
    @DisplayName(
            "Test actualizar(Long, AnalisisSentimientoRequest); then return ts toLocalTime toString is '00:00'")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "AnalisisSentimientoDTO AnalisisSentimientoService.actualizar(Long, AnalisisSentimientoRequest)"
    })
    void testActualizar_thenReturnTsToLocalTimeToStringIs0000() {
        // Arrange
        Empleado jefe = new Empleado();
        jefe.setContratos(new ArrayList<>());
        jefe.setDepartamento(new Departamento());
        jefe.setEstado(EstadoEmpleado.VIGENTE);
        jefe.setFechaIngreso(LocalDate.of(1970, 1, 1));
        jefe.setFechaNac(LocalDate.of(1970, 1, 1));
        jefe.setGenero("Genero");
        jefe.setIdEmpleado(1L);
        jefe.setNroDoc("Nro Doc");
        jefe.setPuesto(new Puesto(2000.0));
        jefe.setSolicitudVacaciones(new ArrayList<>());
        jefe.setSucursal(new Sucursal());
        jefe.setTipoDoc("Tipo Doc");
        jefe.setUsuario(new Usuario());
        Departamento departamento = new Departamento();
        departamento.setDescripcion("Descripcion");
        departamento.setEmpleados(new ArrayList<>());
        departamento.setIdDepartamento(1L);
        departamento.setJefe(jefe);
        departamento.setNombre("Nombre");
        Puesto puesto = new Puesto(2000.0);
        puesto.setDescripcion("Descripcion");
        puesto.setIdPuesto(1L);
        puesto.setNivel("Nivel");
        puesto.setSalarioBase(10.0d);
        puesto.setTitulo("Titulo");
        Sucursal sucursal = new Sucursal();
        sucursal.setCiudad("Ciudad");
        sucursal.setDireccion("Direccion");
        sucursal.setEmpleados(new ArrayList<>());
        sucursal.setEstado(true);
        sucursal.setFeriados(new ArrayList<>());
        sucursal.setIdSucursal(1L);
        sucursal.setNombre("Nombre");
        sucursal.setPais("Pais");
        Usuario usuario = new Usuario();
        usuario.setActivo(true);
        usuario.setCreadoEn(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        usuario.setEmail("jane.doe@example.org");
        usuario.setIdUsuario(1L);
        usuario.setPassword("iloveyou");
        usuario.setProvider(AuthProvider.LOCAL);
        usuario.setRole(Role.ADMIN);
        usuario.setUsername("janedoe");
        Empleado empleado = new Empleado();
        empleado.setContratos(new ArrayList<>());
        empleado.setDepartamento(departamento);
        empleado.setEstado(EstadoEmpleado.VIGENTE);
        empleado.setFechaIngreso(LocalDate.of(1970, 1, 1));
        empleado.setFechaNac(LocalDate.of(1970, 1, 1));
        empleado.setGenero("Genero");
        empleado.setIdEmpleado(1L);
        empleado.setNroDoc("Nro Doc");
        empleado.setPuesto(puesto);
        empleado.setSolicitudVacaciones(new ArrayList<>());
        empleado.setSucursal(sucursal);
        empleado.setTipoDoc("Tipo Doc");
        empleado.setUsuario(usuario);
        AnalisisSentimiento analisisSentimiento = new AnalisisSentimiento();
        analisisSentimiento.setEmpleado(empleado);
        analisisSentimiento.setIdSent(1L);
        analisisSentimiento.setOrigen(OrigenSentimiento.ENCUESTA);
        analisisSentimiento.setScore(10.0d);
        analisisSentimiento.setTexto("alice.liddell@example.org");
        analisisSentimiento.setTs(LocalDate.of(1970, 1, 1).atStartOfDay());
        analisisSentimiento.setVersion(1L);
        Optional<AnalisisSentimiento> ofResult = Optional.of(analisisSentimiento);
        Departamento departamento2 = new Departamento();
        departamento2.setDescripcion("Descripcion");
        departamento2.setEmpleados(new ArrayList<>());
        departamento2.setIdDepartamento(1L);
        departamento2.setJefe(new Empleado());
        departamento2.setNombre("Nombre");
        Puesto puesto2 = new Puesto(2000.0);
        puesto2.setDescripcion("Descripcion");
        puesto2.setIdPuesto(1L);
        puesto2.setNivel("Nivel");
        puesto2.setSalarioBase(10.0d);
        puesto2.setTitulo("Titulo");
        Sucursal sucursal2 = new Sucursal();
        sucursal2.setCiudad("Ciudad");
        sucursal2.setDireccion("Direccion");
        sucursal2.setEmpleados(new ArrayList<>());
        sucursal2.setEstado(true);
        sucursal2.setFeriados(new ArrayList<>());
        sucursal2.setIdSucursal(1L);
        sucursal2.setNombre("Nombre");
        sucursal2.setPais("Pais");
        Usuario usuario2 = new Usuario();
        usuario2.setActivo(true);
        usuario2.setCreadoEn(
                LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        usuario2.setEmail("jane.doe@example.org");
        usuario2.setIdUsuario(1L);
        usuario2.setPassword("iloveyou");
        usuario2.setProvider(AuthProvider.LOCAL);
        usuario2.setRole(Role.ADMIN);
        usuario2.setUsername("janedoe");
        Empleado jefe2 = new Empleado();
        jefe2.setContratos(new ArrayList<>());
        jefe2.setDepartamento(departamento2);
        jefe2.setEstado(EstadoEmpleado.VIGENTE);
        jefe2.setFechaIngreso(LocalDate.of(1970, 1, 1));
        jefe2.setFechaNac(LocalDate.of(1970, 1, 1));
        jefe2.setGenero("Genero");
        jefe2.setIdEmpleado(1L);
        jefe2.setNroDoc("Nro Doc");
        jefe2.setPuesto(puesto2);
        jefe2.setSolicitudVacaciones(new ArrayList<>());
        jefe2.setSucursal(sucursal2);
        jefe2.setTipoDoc("Tipo Doc");
        jefe2.setUsuario(usuario2);
        Departamento departamento3 = new Departamento();
        departamento3.setDescripcion("Descripcion");
        departamento3.setEmpleados(new ArrayList<>());
        departamento3.setIdDepartamento(1L);
        departamento3.setJefe(jefe2);
        departamento3.setNombre("Nombre");
        Puesto puesto3 = new Puesto(2000.0);
        puesto3.setDescripcion("Descripcion");
        puesto3.setIdPuesto(1L);
        puesto3.setNivel("Nivel");
        puesto3.setSalarioBase(10.0d);
        puesto3.setTitulo("Titulo");
        Sucursal sucursal3 = new Sucursal();
        sucursal3.setCiudad("Ciudad");
        sucursal3.setDireccion("Direccion");
        sucursal3.setEmpleados(new ArrayList<>());
        sucursal3.setEstado(true);
        sucursal3.setFeriados(new ArrayList<>());
        sucursal3.setIdSucursal(1L);
        sucursal3.setNombre("Nombre");
        sucursal3.setPais("Pais");
        Usuario usuario3 = new Usuario();
        usuario3.setActivo(true);
        usuario3.setCreadoEn(
                LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        usuario3.setEmail("jane.doe@example.org");
        usuario3.setIdUsuario(1L);
        usuario3.setPassword("iloveyou");
        usuario3.setProvider(AuthProvider.LOCAL);
        usuario3.setRole(Role.ADMIN);
        usuario3.setUsername("janedoe");
        Empleado empleado2 = new Empleado();
        empleado2.setContratos(new ArrayList<>());
        empleado2.setDepartamento(departamento3);
        empleado2.setEstado(EstadoEmpleado.VIGENTE);
        empleado2.setFechaIngreso(LocalDate.of(1970, 1, 1));
        empleado2.setFechaNac(LocalDate.of(1970, 1, 1));
        empleado2.setGenero("Genero");
        empleado2.setIdEmpleado(1L);
        empleado2.setNroDoc("Nro Doc");
        empleado2.setPuesto(puesto3);
        empleado2.setSolicitudVacaciones(new ArrayList<>());
        empleado2.setSucursal(sucursal3);
        empleado2.setTipoDoc("Tipo Doc");
        empleado2.setUsuario(usuario3);
        AnalisisSentimiento analisisSentimiento2 = new AnalisisSentimiento();
        analisisSentimiento2.setEmpleado(empleado2);
        analisisSentimiento2.setIdSent(1L);
        analisisSentimiento2.setOrigen(OrigenSentimiento.ENCUESTA);
        analisisSentimiento2.setScore(10.0d);
        analisisSentimiento2.setTexto("alice.liddell@example.org");
        LocalDate ofResult2 = LocalDate.of(1970, 1, 1);
        analisisSentimiento2.setTs(ofResult2.atStartOfDay());
        analisisSentimiento2.setVersion(1L);
        AnalisisSentimientoJpaRepository jpa = mock(AnalisisSentimientoJpaRepository.class);
        when(jpa.save(Mockito.<AnalisisSentimiento>any())).thenReturn(analisisSentimiento2);
        when(jpa.findById(Mockito.<Long>any())).thenReturn(ofResult);
        AnalisisSentimientoRepositoryAdapter repository = new AnalisisSentimientoRepositoryAdapter(jpa);
        AnalisisSentimientoService analisisSentimientoService =
                new AnalisisSentimientoService(repository, new AnalisisSentimientoMapperImpl());

        // Act
        AnalisisSentimientoDTO actualActualizarResult =
                analisisSentimientoService.actualizar(
                        1L,
                        new AnalisisSentimientoRequest(
                                1L, OrigenSentimiento.ENCUESTA, "alice.liddell@example.org", -1.0d));

        // Assert
        verify(jpa).findById(1L);
        verify(jpa).save(isA(AnalisisSentimiento.class));
        LocalDateTime tsResult = actualActualizarResult.ts();
        assertEquals("00:00", tsResult.toLocalTime().toString());
        LocalDate toLocalDateResult = tsResult.toLocalDate();
        assertEquals("1970-01-01", toLocalDateResult.toString());
        assertEquals("alice.liddell@example.org", actualActualizarResult.texto());
        assertEquals(10.0d, actualActualizarResult.score().doubleValue());
        assertEquals(1L, actualActualizarResult.idEmpleado().longValue());
        assertEquals(1L, actualActualizarResult.idSent().longValue());
        assertEquals(OrigenSentimiento.ENCUESTA, actualActualizarResult.origen());
        assertSame(ofResult2, toLocalDateResult);
    }

    /**
     * Test {@link AnalisisSentimientoService#eliminar(Long)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#eliminar(Long)}
     */
    @Test
    @DisplayName("Test eliminar(Long)")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({"void AnalisisSentimientoService.eliminar(Long)"})
    void testEliminar() {
        // Arrange
        when(analisisSentimientoRepository.findById(Mockito.<Long>any()))
                .thenThrow(new AnalisisSentimientoException("An error occurred"));

        // Act and Assert
        assertThrows(AnalisisSentimientoException.class, () -> analisisSentimientoService.eliminar(1L));
        verify(analisisSentimientoRepository).findById(1L);
    }

    /**
     * Test {@link AnalisisSentimientoService#eliminar(Long)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#eliminar(Long)}
     */
    @Test
    @DisplayName("Test eliminar(Long)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"void AnalisisSentimientoService.eliminar(Long)"})
    void testEliminar2() {
        // Arrange
        Empleado jefe = new Empleado();
        jefe.setContratos(new ArrayList<>());
        jefe.setDepartamento(new Departamento());
        jefe.setEstado(EstadoEmpleado.VIGENTE);
        jefe.setFechaIngreso(LocalDate.of(1970, 1, 1));
        jefe.setFechaNac(LocalDate.of(1970, 1, 1));
        jefe.setGenero("Genero");
        jefe.setIdEmpleado(1L);
        jefe.setNroDoc("Nro Doc");
        jefe.setPuesto(new Puesto(2000.0));
        jefe.setSolicitudVacaciones(new ArrayList<>());
        jefe.setSucursal(new Sucursal());
        jefe.setTipoDoc("Tipo Doc");
        jefe.setUsuario(new Usuario());

        Departamento departamento = new Departamento();
        departamento.setDescripcion("Descripcion");
        departamento.setEmpleados(new ArrayList<>());
        departamento.setIdDepartamento(1L);
        departamento.setJefe(jefe);
        departamento.setNombre("Nombre");

        Puesto puesto = new Puesto(2000.0);
        puesto.setDescripcion("Descripcion");
        puesto.setIdPuesto(1L);
        puesto.setNivel("Nivel");
        puesto.setSalarioBase(10.0d);
        puesto.setTitulo("Titulo");

        Sucursal sucursal = new Sucursal();
        sucursal.setCiudad("Ciudad");
        sucursal.setDireccion("Direccion");
        sucursal.setEmpleados(new ArrayList<>());
        sucursal.setEstado(true);
        sucursal.setFeriados(new ArrayList<>());
        sucursal.setIdSucursal(1L);
        sucursal.setNombre("Nombre");
        sucursal.setPais("Pais");

        Usuario usuario = new Usuario();
        usuario.setActivo(true);
        usuario.setCreadoEn(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        usuario.setEmail("jane.doe@example.org");
        usuario.setIdUsuario(1L);
        usuario.setPassword("iloveyou");
        usuario.setProvider(AuthProvider.LOCAL);
        usuario.setRole(Role.ADMIN);
        usuario.setUsername("janedoe");

        Empleado empleado = new Empleado();
        empleado.setContratos(new ArrayList<>());
        empleado.setDepartamento(departamento);
        empleado.setEstado(EstadoEmpleado.VIGENTE);
        empleado.setFechaIngreso(LocalDate.of(1970, 1, 1));
        empleado.setFechaNac(LocalDate.of(1970, 1, 1));
        empleado.setGenero("Genero");
        empleado.setIdEmpleado(1L);
        empleado.setNroDoc("Nro Doc");
        empleado.setPuesto(puesto);
        empleado.setSolicitudVacaciones(new ArrayList<>());
        empleado.setSucursal(sucursal);
        empleado.setTipoDoc("Tipo Doc");
        empleado.setUsuario(usuario);

        AnalisisSentimiento analisisSentimiento = new AnalisisSentimiento();
        analisisSentimiento.setEmpleado(empleado);
        analisisSentimiento.setIdSent(1L);
        analisisSentimiento.setOrigen(OrigenSentimiento.ENCUESTA);
        analisisSentimiento.setScore(10.0d);
        analisisSentimiento.setTexto("alice.liddell@example.org");
        analisisSentimiento.setTs(LocalDate.of(1970, 1, 1).atStartOfDay());
        analisisSentimiento.setVersion(1L);
        Optional<AnalisisSentimiento> ofResult = Optional.of(analisisSentimiento);
        doThrow(new AnalisisSentimientoException("An error occurred"))
                .when(analisisSentimientoRepository)
                .deleteById(Mockito.<Long>any());
        when(analisisSentimientoRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act and Assert
        assertThrows(AnalisisSentimientoException.class, () -> analisisSentimientoService.eliminar(1L));
        verify(analisisSentimientoRepository).deleteById(1L);
        verify(analisisSentimientoRepository).findById(1L);
    }

    /**
     * Test {@link AnalisisSentimientoService#eliminar(Long)}.
     *
     * <ul>
     *   <li>Given {@link AnalisisSentimientoRepository} {@link
     *       AnalisisSentimientoRepository#deleteById(Long)} does nothing.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#eliminar(Long)}
     */
    @Test
    @DisplayName(
            "Test eliminar(Long); given AnalisisSentimientoRepository deleteById(Long) does nothing")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"void AnalisisSentimientoService.eliminar(Long)"})
    void testEliminar_givenAnalisisSentimientoRepositoryDeleteByIdDoesNothing() {
        // Arrange
        Empleado jefe = new Empleado();
        jefe.setContratos(new ArrayList<>());
        jefe.setDepartamento(new Departamento());
        jefe.setEstado(EstadoEmpleado.VIGENTE);
        jefe.setFechaIngreso(LocalDate.of(1970, 1, 1));
        jefe.setFechaNac(LocalDate.of(1970, 1, 1));
        jefe.setGenero("Genero");
        jefe.setIdEmpleado(1L);
        jefe.setNroDoc("Nro Doc");
        jefe.setPuesto(new Puesto(2000.0));
        jefe.setSolicitudVacaciones(new ArrayList<>());
        jefe.setSucursal(new Sucursal());
        jefe.setTipoDoc("Tipo Doc");
        jefe.setUsuario(new Usuario());

        Departamento departamento = new Departamento();
        departamento.setDescripcion("Descripcion");
        departamento.setEmpleados(new ArrayList<>());
        departamento.setIdDepartamento(1L);
        departamento.setJefe(jefe);
        departamento.setNombre("Nombre");

        Puesto puesto = new Puesto(2000.0);
        puesto.setDescripcion("Descripcion");
        puesto.setIdPuesto(1L);
        puesto.setNivel("Nivel");
        puesto.setSalarioBase(10.0d);
        puesto.setTitulo("Titulo");

        Sucursal sucursal = new Sucursal();
        sucursal.setCiudad("Ciudad");
        sucursal.setDireccion("Direccion");
        sucursal.setEmpleados(new ArrayList<>());
        sucursal.setEstado(true);
        sucursal.setFeriados(new ArrayList<>());
        sucursal.setIdSucursal(1L);
        sucursal.setNombre("Nombre");
        sucursal.setPais("Pais");

        Usuario usuario = new Usuario();
        usuario.setActivo(true);
        usuario.setCreadoEn(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        usuario.setEmail("jane.doe@example.org");
        usuario.setIdUsuario(1L);
        usuario.setPassword("iloveyou");
        usuario.setProvider(AuthProvider.LOCAL);
        usuario.setRole(Role.ADMIN);
        usuario.setUsername("janedoe");

        Empleado empleado = new Empleado();
        empleado.setContratos(new ArrayList<>());
        empleado.setDepartamento(departamento);
        empleado.setEstado(EstadoEmpleado.VIGENTE);
        empleado.setFechaIngreso(LocalDate.of(1970, 1, 1));
        empleado.setFechaNac(LocalDate.of(1970, 1, 1));
        empleado.setGenero("Genero");
        empleado.setIdEmpleado(1L);
        empleado.setNroDoc("Nro Doc");
        empleado.setPuesto(puesto);
        empleado.setSolicitudVacaciones(new ArrayList<>());
        empleado.setSucursal(sucursal);
        empleado.setTipoDoc("Tipo Doc");
        empleado.setUsuario(usuario);

        AnalisisSentimiento analisisSentimiento = new AnalisisSentimiento();
        analisisSentimiento.setEmpleado(empleado);
        analisisSentimiento.setIdSent(1L);
        analisisSentimiento.setOrigen(OrigenSentimiento.ENCUESTA);
        analisisSentimiento.setScore(10.0d);
        analisisSentimiento.setTexto("alice.liddell@example.org");
        analisisSentimiento.setTs(LocalDate.of(1970, 1, 1).atStartOfDay());
        analisisSentimiento.setVersion(1L);
        Optional<AnalisisSentimiento> ofResult = Optional.of(analisisSentimiento);
        doNothing().when(analisisSentimientoRepository).deleteById(Mockito.<Long>any());
        when(analisisSentimientoRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act
        analisisSentimientoService.eliminar(1L);

        // Assert
        verify(analisisSentimientoRepository).deleteById(1L);
        verify(analisisSentimientoRepository).findById(1L);
    }

    /**
     * Test {@link AnalisisSentimientoService#eliminar(Long)}.
     *
     * <ul>
     *   <li>Given {@link AnalisisSentimientoRepository} {@link
     *       AnalisisSentimientoRepository#findById(Long)} return empty.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#eliminar(Long)}
     */
    @Test
    @DisplayName(
            "Test eliminar(Long); given AnalisisSentimientoRepository findById(Long) return empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"void AnalisisSentimientoService.eliminar(Long)"})
    void testEliminar_givenAnalisisSentimientoRepositoryFindByIdReturnEmpty() {
        // Arrange
        Optional<AnalisisSentimiento> emptyResult = Optional.empty();
        when(analisisSentimientoRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

        // Act and Assert
        assertThrows(AnalisisSentimientoException.class, () -> analisisSentimientoService.eliminar(1L));
        verify(analisisSentimientoRepository).findById(1L);
    }

    /**
     * Test {@link AnalisisSentimientoService#listar(Pageable)}.
     *
     * <ul>
     *   <li>Then throw {@link AnalisisSentimientoException}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#listar(Pageable)}
     */
    @Test
    @DisplayName("Test listar(Pageable); then throw AnalisisSentimientoException")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "org.springframework.data.domain.Page AnalisisSentimientoService.listar(Pageable)"
    })
    void testListar_thenThrowAnalisisSentimientoException() {
        // Arrange
        when(analisisSentimientoRepository.findAll(Mockito.<Pageable>any()))
                .thenThrow(new AnalisisSentimientoException("An error occurred"));

        // Act and Assert
        assertThrows(AnalisisSentimientoException.class, () -> analisisSentimientoService.listar(null));
        verify(analisisSentimientoRepository).findAll(isNull());
    }

    /**
     * Test {@link AnalisisSentimientoService#listarPorEmpleado(Long, Pageable)}.
     *
     * <ul>
     *   <li>Then return {@link PageImpl}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#listarPorEmpleado(Long, Pageable)}
     */
    @Test
    @DisplayName("Test listarPorEmpleado(Long, Pageable); then return PageImpl")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({"Page AnalisisSentimientoService.listarPorEmpleado(Long, Pageable)"})
    void testListarPorEmpleado_thenReturnPageImpl() {
        // Arrange
        when(analisisSentimientoRepository.findByEmpleado(Mockito.<Long>any(), Mockito.any()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        // Act
        Page<AnalisisSentimientoDTO> actualListarPorEmpleadoResult =
                analisisSentimientoService.listarPorEmpleado(1L, null);

        // Assert
        verify(analisisSentimientoRepository).findByEmpleado(eq(1L), isNull());
        assertTrue(actualListarPorEmpleadoResult instanceof PageImpl);
        assertTrue(actualListarPorEmpleadoResult.toList().isEmpty());
    }

    /**
     * Test {@link AnalisisSentimientoService#listarPorEmpleado(Long, Pageable)}.
     *
     * <ul>
     *   <li>Then throw {@link AnalisisSentimientoException}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#listarPorEmpleado(Long, Pageable)}
     */
    @Test
    @DisplayName("Test listarPorEmpleado(Long, Pageable); then throw AnalisisSentimientoException")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({"Page AnalisisSentimientoService.listarPorEmpleado(Long, Pageable)"})
    void testListarPorEmpleado_thenThrowAnalisisSentimientoException() {
        // Arrange
        when(analisisSentimientoRepository.findByEmpleado(Mockito.<Long>any(), Mockito.<Pageable>any()))
                .thenThrow(new AnalisisSentimientoException("An error occurred"));

        // Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () -> analisisSentimientoService.listarPorEmpleado(1L, null));
        verify(analisisSentimientoRepository).findByEmpleado(eq(1L), isNull());
    }

    /**
     * Test {@link AnalisisSentimientoService#estadisticasPorOrigen()}.
     *
     * <ul>
     *   <li>Then return Empty.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#estadisticasPorOrigen()}
     */
    @Test
    @DisplayName("Test estadisticasPorOrigen(); then return Empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List AnalisisSentimientoService.estadisticasPorOrigen()"})
    void testEstadisticasPorOrigen_thenReturnEmpty() {
        // Arrange
        when(analisisSentimientoRepository.estadisticasPorOrigen()).thenReturn(new ArrayList<>());

        // Act
        List<Object[]> actualEstadisticasPorOrigenResult =
                analisisSentimientoService.estadisticasPorOrigen();

        // Assert
        verify(analisisSentimientoRepository).estadisticasPorOrigen();
        assertTrue(actualEstadisticasPorOrigenResult.isEmpty());
    }

    /**
     * Test {@link AnalisisSentimientoService#estadisticasPorOrigen()}.
     *
     * <ul>
     *   <li>Then throw {@link AnalisisSentimientoException}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#estadisticasPorOrigen()}
     */
    @Test
    @DisplayName("Test estadisticasPorOrigen(); then throw AnalisisSentimientoException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List AnalisisSentimientoService.estadisticasPorOrigen()"})
    void testEstadisticasPorOrigen_thenThrowAnalisisSentimientoException() {
        // Arrange
        when(analisisSentimientoRepository.estadisticasPorOrigen())
                .thenThrow(new AnalisisSentimientoException("An error occurred"));

        // Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () -> analisisSentimientoService.estadisticasPorOrigen());
        verify(analisisSentimientoRepository).estadisticasPorOrigen();
    }

    /**
     * Test {@link AnalisisSentimientoService#tendenciaDiaria()}.
     *
     * <ul>
     *   <li>Then return Empty.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#tendenciaDiaria()}
     */
    @Test
    @DisplayName("Test tendenciaDiaria(); then return Empty")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List AnalisisSentimientoService.tendenciaDiaria()"})
    void testTendenciaDiaria_thenReturnEmpty() {
        // Arrange
        when(analisisSentimientoRepository.tendenciaDiaria()).thenReturn(new ArrayList<>());

        // Act
        List<Object[]> actualTendenciaDiariaResult = analisisSentimientoService.tendenciaDiaria();

        // Assert
        verify(analisisSentimientoRepository).tendenciaDiaria();
        assertTrue(actualTendenciaDiariaResult.isEmpty());
    }

    /**
     * Test {@link AnalisisSentimientoService#tendenciaDiaria()}.
     *
     * <ul>
     *   <li>Then throw {@link AnalisisSentimientoException}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#tendenciaDiaria()}
     */
    @Test
    @DisplayName("Test tendenciaDiaria(); then throw AnalisisSentimientoException")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({"List AnalisisSentimientoService.tendenciaDiaria()"})
    void testTendenciaDiaria_thenThrowAnalisisSentimientoException() {
        // Arrange
        when(analisisSentimientoRepository.tendenciaDiaria())
                .thenThrow(new AnalisisSentimientoException("An error occurred"));

        // Act and Assert
        assertThrows(
                AnalisisSentimientoException.class, () -> analisisSentimientoService.tendenciaDiaria());
        verify(analisisSentimientoRepository).tendenciaDiaria();
    }

    /**
     * Test {@link AnalisisSentimientoService#findById(Long)}.
     *
     * <ul>
     *   <li>Given {@link Empleado#Empleado()} Contratos is {@link ArrayList#ArrayList()}.
     *   <li>Then return of {@link AnalisisSentimiento#AnalisisSentimiento()}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#findById(Long)}
     */
    @Test
    @DisplayName(
            "Test findById(Long); given Empleado() Contratos is ArrayList(); then return of AnalisisSentimiento()")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({"Optional AnalisisSentimientoService.findById(Long)"})
    void testFindById_givenEmpleadoContratosIsArrayList_thenReturnOfAnalisisSentimiento() {
        // Arrange
        Empleado jefe = new Empleado();
        jefe.setContratos(new ArrayList<>());
        jefe.setDepartamento(new Departamento());
        jefe.setEstado(EstadoEmpleado.VIGENTE);
        jefe.setFechaIngreso(LocalDate.of(1970, 1, 1));
        jefe.setFechaNac(LocalDate.of(1970, 1, 1));
        jefe.setGenero("Genero");
        jefe.setIdEmpleado(1L);
        jefe.setNroDoc("Nro Doc");
        jefe.setPuesto(new Puesto(2000.0));
        jefe.setSolicitudVacaciones(new ArrayList<>());
        jefe.setSucursal(new Sucursal());
        jefe.setTipoDoc("Tipo Doc");
        jefe.setUsuario(new Usuario());
        Departamento departamento = new Departamento();
        departamento.setDescripcion("Descripcion");
        departamento.setEmpleados(new ArrayList<>());
        departamento.setIdDepartamento(1L);
        departamento.setJefe(jefe);
        departamento.setNombre("Nombre");
        Puesto puesto = new Puesto(2000.0);
        puesto.setDescripcion("Descripcion");
        puesto.setIdPuesto(1L);
        puesto.setNivel("Nivel");
        puesto.setSalarioBase(10.0d);
        puesto.setTitulo("Titulo");
        Sucursal sucursal = new Sucursal();
        sucursal.setCiudad("Ciudad");
        sucursal.setDireccion("Direccion");
        sucursal.setEmpleados(new ArrayList<>());
        sucursal.setEstado(true);
        sucursal.setFeriados(new ArrayList<>());
        sucursal.setIdSucursal(1L);
        sucursal.setNombre("Nombre");
        sucursal.setPais("Pais");
        Usuario usuario = new Usuario();
        usuario.setActivo(true);
        usuario.setCreadoEn(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant());
        usuario.setEmail("jane.doe@example.org");
        usuario.setIdUsuario(1L);
        usuario.setPassword("iloveyou");
        usuario.setProvider(AuthProvider.LOCAL);
        usuario.setRole(Role.ADMIN);
        usuario.setUsername("janedoe");
        Empleado empleado = new Empleado();
        empleado.setContratos(new ArrayList<>());
        empleado.setDepartamento(departamento);
        empleado.setEstado(EstadoEmpleado.VIGENTE);
        empleado.setFechaIngreso(LocalDate.of(1970, 1, 1));
        empleado.setFechaNac(LocalDate.of(1970, 1, 1));
        empleado.setGenero("Genero");
        empleado.setIdEmpleado(1L);
        empleado.setNroDoc("Nro Doc");
        empleado.setPuesto(puesto);
        empleado.setSolicitudVacaciones(new ArrayList<>());
        empleado.setSucursal(sucursal);
        empleado.setTipoDoc("Tipo Doc");
        empleado.setUsuario(usuario);
        AnalisisSentimiento analisisSentimiento = new AnalisisSentimiento();
        analisisSentimiento.setEmpleado(empleado);
        analisisSentimiento.setIdSent(1L);
        analisisSentimiento.setOrigen(OrigenSentimiento.ENCUESTA);
        analisisSentimiento.setScore(10.0d);
        analisisSentimiento.setTexto("alice.liddell@example.org");
        analisisSentimiento.setTs(LocalDate.of(1970, 1, 1).atStartOfDay());
        analisisSentimiento.setVersion(1L);
        Optional<AnalisisSentimiento> ofResult = Optional.of(analisisSentimiento);
        when(analisisSentimientoRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

        // Act
        Optional<AnalisisSentimiento> actualFindByIdResult = analisisSentimientoService.findById(1L);

        // Assert
        verify(analisisSentimientoRepository).findById(1L);
        assertSame(ofResult, actualFindByIdResult);
    }

    /**
     * Test {@link AnalisisSentimientoService#findById(Long)}.
     *
     * <ul>
     *   <li>Then throw {@link AnalisisSentimientoException}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#findById(Long)}
     */
    @Test
    @DisplayName("Test findById(Long); then throw AnalisisSentimientoException")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({"Optional AnalisisSentimientoService.findById(Long)"})
    void testFindById_thenThrowAnalisisSentimientoException() {
        // Arrange
        when(analisisSentimientoRepository.findById(Mockito.<Long>any()))
                .thenThrow(new AnalisisSentimientoException("An error occurred"));

        // Act and Assert
        assertThrows(AnalisisSentimientoException.class, () -> analisisSentimientoService.findById(1L));
        verify(analisisSentimientoRepository).findById(1L);
    }

    /**
     * Test {@link AnalisisSentimientoService#obtenerPorOrigen(String, Pageable)}.
     *
     * <ul>
     *   <li>When {@code null}.
     *   <li>Then throw {@link AnalisisSentimientoException}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#obtenerPorOrigen(String, Pageable)}
     */
    @Test
    @DisplayName(
            "Test obtenerPorOrigen(String, Pageable); when 'null'; then throw AnalisisSentimientoException")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({"Page AnalisisSentimientoService.obtenerPorOrigen(String, Pageable)"})
    void testObtenerPorOrigen_whenNull_thenThrowAnalisisSentimientoException() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () -> analisisSentimientoService.obtenerPorOrigen(null, null));
    }

    /**
     * Test {@link AnalisisSentimientoService#obtenerPorOrigen(String, Pageable)}.
     *
     * <ul>
     *   <li>When space.
     *   <li>Then throw {@link AnalisisSentimientoException}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#obtenerPorOrigen(String, Pageable)}
     */
    @Test
    @DisplayName(
            "Test obtenerPorOrigen(String, Pageable); when space; then throw AnalisisSentimientoException")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({"Page AnalisisSentimientoService.obtenerPorOrigen(String, Pageable)"})
    void testObtenerPorOrigen_whenSpace_thenThrowAnalisisSentimientoException() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () -> analisisSentimientoService.obtenerPorOrigen(" ", null));
    }

    /**
     * Test {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime, LocalDateTime,
     * Pageable)}.
     *
     * <p>Method under test: {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime,
     * LocalDateTime, Pageable)}
     */
    @Test
    @DisplayName("Test obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable)")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({
            "Page AnalisisSentimientoService.obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable)"
    })
    void testObtenerPorRangoFechas() {
        // Arrange
        when(analisisSentimientoRepository.findByRangoFechas(
                Mockito.<LocalDateTime>any(), Mockito.<LocalDateTime>any(), Mockito.<Pageable>any()))
                .thenThrow(new AnalisisSentimientoException("An error occurred"));
        LocalDateTime desde = LocalDate.of(1970, 1, 1).atStartOfDay();

        // Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.obtenerPorRangoFechas(
                                desde, LocalDate.of(1970, 1, 1).atStartOfDay(), null));
        verify(analisisSentimientoRepository)
                .findByRangoFechas(isA(LocalDateTime.class), isA(LocalDateTime.class), isNull());
    }

    /**
     * Test {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime, LocalDateTime,
     * Pageable)}.
     *
     * <ul>
     *   <li>Given {@link AnalisisSentimientoRepository}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime,
     * LocalDateTime, Pageable)}
     */
    @Test
    @DisplayName(
            "Test obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable); given AnalisisSentimientoRepository")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "Page AnalisisSentimientoService.obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable)"
    })
    void testObtenerPorRangoFechas_givenAnalisisSentimientoRepository() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () -> analisisSentimientoService.obtenerPorRangoFechas(null, null, null));
    }

    /**
     * Test {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime, LocalDateTime,
     * Pageable)}.
     *
     * <ul>
     *   <li>Given {@link AnalisisSentimientoRepository}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime,
     * LocalDateTime, Pageable)}
     */
    @Test
    @DisplayName(
            "Test obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable); given AnalisisSentimientoRepository")
    @Tag("ContributionFromDiffblue")
    @MethodsUnderTest({
            "Page AnalisisSentimientoService.obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable)"
    })
    void testObtenerPorRangoFechas_givenAnalisisSentimientoRepository2() {
        // Arrange, Act and Assert
        assertThrows(
                AnalisisSentimientoException.class,
                () ->
                        analisisSentimientoService.obtenerPorRangoFechas(
                                LocalDate.of(1970, 1, 1).atStartOfDay(), null, null));
    }

    /**
     * Test {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime, LocalDateTime,
     * Pageable)}.
     *
     * <ul>
     *   <li>Then return {@link PageImpl}.
     * </ul>
     *
     * <p>Method under test: {@link AnalisisSentimientoService#obtenerPorRangoFechas(LocalDateTime,
     * LocalDateTime, Pageable)}
     */
    @Test
    @DisplayName(
            "Test obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable); then return PageImpl")
    @Tag("ContributionFromDiffblue")
    @ManagedByDiffblue
    @MethodsUnderTest({
            "Page AnalisisSentimientoService.obtenerPorRangoFechas(LocalDateTime, LocalDateTime, Pageable)"
    })
    void testObtenerPorRangoFechas_thenReturnPageImpl() {
        // Arrange
        PageImpl<AnalisisSentimiento> pageImpl = new PageImpl<>(new ArrayList<>());
        when(analisisSentimientoRepository.findByRangoFechas(
                Mockito.<LocalDateTime>any(), Mockito.<LocalDateTime>any(), Mockito.<Pageable>any()))
                .thenReturn(pageImpl);
        LocalDateTime desde = LocalDate.of(1970, 1, 1).atStartOfDay();

        // Act
        Page<AnalisisSentimiento> actualObtenerPorRangoFechasResult =
                analisisSentimientoService.obtenerPorRangoFechas(
                        desde, LocalDate.of(1970, 1, 1).atStartOfDay(), null);

        // Assert
        verify(analisisSentimientoRepository)
                .findByRangoFechas(isA(LocalDateTime.class), isA(LocalDateTime.class), isNull());
        assertTrue(actualObtenerPorRangoFechasResult instanceof PageImpl);
        assertTrue(actualObtenerPorRangoFechasResult.toList().isEmpty());
        assertSame(pageImpl, actualObtenerPorRangoFechasResult);
    }
}
