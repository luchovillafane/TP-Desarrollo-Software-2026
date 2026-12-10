package ar.edu.utn.grupo27.evaluaciones.gestores;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dao.jdbc.BloqueoEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioClavesAcceso;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioConfiguracion;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioConfiguracion.Parametros;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GestorEvaluacionesTest {

    @Mock private CandidatoDAO candidatoDAO;
    @Mock private CuestionarioDAO cuestionarioDAO;
    @Mock private PuestoDAO puestoDAO;
    @Mock private ProcesoEvaluacionDAO procesoDAO;
    @Mock private ModeloEvaluacionDAO modeloDAO;
    @Mock private ConstructorModeloEvaluacion constructor;
    @Mock private GeneradorCuestionarios generador;
    @Mock private ServicioClavesAcceso claves;
    @Mock private ServicioConfiguracion configuracion;
    @Mock private EjecutorTransaccional tx;
    @Mock private BloqueoEvaluacion bloqueo;

    private GestorEvaluaciones gestor;
    private Empresa empresa;
    private Puesto puesto;
    private Candidato cand1;
    private Candidato cand2;
    private Parametros parametros;
    private ConstructorModeloEvaluacion.Inspeccion inspeccionValida;

    @BeforeEach
    void setUp() {
        gestor = new GestorEvaluaciones(
                candidatoDAO, cuestionarioDAO, puestoDAO, procesoDAO, modeloDAO,
                constructor, generador, claves, configuracion, tx, bloqueo);

        empresa = new Empresa(1, "ACME S.A.", true);
        puesto = new Puesto(10, "P-01", "ANALISTA FUNCIONAL", "Desc", false, empresa);
        cand1 = new Candidato(1, "C-01", "PEREZ", "ANA", TipoDocumento.DNI, "30111222",
                null, null, null, null, null, false);
        cand2 = new Candidato(2, "C-02", "GOMEZ", "LUIS", TipoDocumento.DNI, "30333444",
                null, null, null, null, null, false);
        parametros = new Parametros("Lea atentamente.", 60, 7, 3, 4);

        var items = List.of(
                new ItemRespuestaEvaluacion(0, 1, 1, "NO", BigDecimal.ZERO),
                new ItemRespuestaEvaluacion(0, 2, 2, "SI", BigDecimal.TEN));
        var preg1 = new PreguntaEvaluacion(0, 1, 1, "P1", "E1", null, "BINARIA", items);
        var preg2 = new PreguntaEvaluacion(0, 2, 1, "P2", "E2", null, "BINARIA", items);
        var factor = new FactorEvaluacion(0, 1, "F1", List.of(preg1, preg2));
        var comp = new CompetenciaEvaluacion(0, 1, "JAVA", new BigDecimal("6.00"), List.of(factor));
        var detalle = new PuestoEvaluacionDTO("P-01", "ANALISTA FUNCIONAL", "ACME S.A.",
                List.of(new RequisitoCompetenciaDTO("C1", "JAVA", TipoCompetencia.TECNICA, new BigDecimal("6.00"))),
                List.of());
        inspeccionValida = new ConstructorModeloEvaluacion.Inspeccion(detalle, List.of(comp));
    }

    private void habilitarLectura() {
        when(tx.leerReporte(any())).thenAnswer(inv -> ((Supplier<?>) inv.getArgument(0)).get());
    }

    private void habilitarEscritura() {
        when(tx.escribir(any())).thenAnswer(inv -> ((Supplier<?>) inv.getArgument(0)).get());
    }

    // --- buscarCandidatos ---

    @Test
    void buscarCandidatosSinFiltrosOLongitudExcedidaLanzaValidacion() {
        var sinFiltros = assertThrows(ExcepcionNegocio.class, () -> gestor.buscarCandidatos(" ", null, ""));
        assertEquals(CodigoError.VALIDACION, sinFiltros.getCodigo());
        assertEquals("filtros", sinFiltros.getErrores().getFirst().campo());

        var muyLargo = assertThrows(ExcepcionNegocio.class, () -> gestor.buscarCandidatos("A".repeat(101), "", ""));
        assertEquals(CodigoError.VALIDACION, muyLargo.getCodigo());
        verifyNoInteractions(tx, candidatoDAO);
    }

    @Test
    void buscarCandidatosNormalizaFiltrosYMapeaDtos() {
        habilitarLectura();
        when(candidatoDAO.buscar("PEREZ", "", "")).thenReturn(List.of(cand1));

        var resultado = gestor.buscarCandidatos(" PEREZ ", null, "  ");

        assertEquals(1, resultado.size());
        assertEquals("C-01", resultado.getFirst().getNroCandidato());
        assertEquals("PEREZ", resultado.getFirst().getApellido());
        assertEquals("ANA", resultado.getFirst().getNombre());
    }

    // --- validarDisponibilidad ---

    @Test
    void validarDisponibilidadRechazaListasInvalidasORepetidas() {
        assertThrows(ExcepcionNegocio.class, () -> gestor.validarDisponibilidad(null));
        assertThrows(ExcepcionNegocio.class, () -> gestor.validarDisponibilidad(List.of()));
        assertThrows(ExcepcionNegocio.class, () -> gestor.validarDisponibilidad(List.of("C-01", " C-01 ")));
        assertThrows(ExcepcionNegocio.class, () -> gestor.validarDisponibilidad(List.of("   ")));
        var demasiados = IntStream.rangeClosed(1, 201).mapToObj(i -> "C-" + i).toList();
        assertThrows(ExcepcionNegocio.class, () -> gestor.validarDisponibilidad(demasiados));
        verifyNoInteractions(tx, candidatoDAO);
    }

    @Test
    void validarDisponibilidadRechazaCandidatoInexistenteOEliminado() {
        habilitarLectura();
        when(candidatoDAO.buscarPorNroCandidato("C-99")).thenReturn(null);
        assertThrows(ExcepcionNegocio.class, () -> gestor.validarDisponibilidad(List.of("C-99")));

        var eliminado = new Candidato(9, "C-09", "BAJA", "UNO", TipoDocumento.DNI, "111",
                null, null, null, null, null, true);
        when(candidatoDAO.buscarPorNroCandidato("C-09")).thenReturn(eliminado);
        assertThrows(ExcepcionNegocio.class, () -> gestor.validarDisponibilidad(List.of("C-09")));
    }

    @Test
    void validarDisponibilidadDevuelveSoloCandidatosNoDisponibles() {
        habilitarLectura();
        when(candidatoDAO.buscarPorNroCandidato("C-01")).thenReturn(cand1);
        when(candidatoDAO.buscarPorNroCandidato("C-02")).thenReturn(cand2);
        when(cuestionarioDAO.buscarActivoOEnProcesoPorCandidato(cand1)).thenReturn(null);
        when(cuestionarioDAO.buscarActivoOEnProcesoPorCandidato(cand2)).thenReturn(mock(Cuestionario.class));

        var noDisponibles = gestor.validarDisponibilidad(List.of("C-01", "C-02"));

        assertEquals(1, noDisponibles.size());
        assertEquals("C-02", noDisponibles.getFirst().getNroCandidato());
    }

    // --- listarPuestos y seleccionarPuesto ---

    @Test
    void listarPuestosMapeaPuestosActivos() {
        habilitarLectura();
        when(puestoDAO.listarActivos()).thenReturn(List.of(puesto));

        var lista = gestor.listarPuestos();

        assertEquals(1, lista.size());
        assertEquals("P-01", lista.getFirst().getCodigo());
        assertEquals("ACME S.A.", lista.getFirst().getEmpresa());
    }

    @Test
    void seleccionarPuestoValidaVigenciaYDevuelveDetalle() {
        habilitarLectura();
        when(puestoDAO.buscarPorCodigo("P-01")).thenReturn(puesto);
        when(constructor.inspeccionar(puesto)).thenReturn(inspeccionValida);

        var detalle = gestor.seleccionarPuesto(" P-01 ");

        assertEquals("P-01", detalle.getCodigoPuesto());
        assertEquals("ANALISTA FUNCIONAL", detalle.getNombrePuesto());

        when(puestoDAO.buscarPorCodigo("NO-EXISTE")).thenReturn(null);
        assertThrows(ExcepcionNegocio.class, () -> gestor.seleccionarPuesto("NO-EXISTE"));

        var puestoBaja = new Puesto(11, "P-02", "VIEJO", "Desc", true, empresa);
        when(puestoDAO.buscarPorCodigo("P-02")).thenReturn(puestoBaja);
        assertThrows(ExcepcionNegocio.class, () -> gestor.seleccionarPuesto("P-02"));
    }

    // --- prepararEvaluacion ---

    @Test
    void prepararEvaluacionFallaSiHayCandidatoNoDisponibleOPuestoNoEvaluable() {
        habilitarLectura();
        when(candidatoDAO.buscarPorNroCandidato("C-01")).thenReturn(cand1);
        when(cuestionarioDAO.buscarActivoOEnProcesoPorCandidato(cand1)).thenReturn(mock(Cuestionario.class));

        var exBusy = assertThrows(ExcepcionNegocio.class, () -> gestor.prepararEvaluacion(List.of("C-01"), "P-01"));
        assertEquals("candidatos", exBusy.getErrores().getFirst().campo());

        when(cuestionarioDAO.buscarActivoOEnProcesoPorCandidato(cand1)).thenReturn(null);
        when(puestoDAO.buscarPorCodigo("P-01")).thenReturn(puesto);
        var noEvaluable = new ConstructorModeloEvaluacion.Inspeccion(
                new PuestoEvaluacionDTO("P-01", "ANALISTA FUNCIONAL", "ACME S.A.", List.of(), List.of("LIDERAZGO")),
                List.of());
        when(constructor.inspeccionar(puesto)).thenReturn(noEvaluable);

        var exNoEval = assertThrows(ExcepcionNegocio.class, () -> gestor.prepararEvaluacion(List.of("C-01"), "P-01"));
        assertEquals("puesto", exNoEval.getErrores().getFirst().campo());
    }

    @Test
    void prepararEvaluacionGeneraClavesUnicasReintentandoColision() {
        habilitarLectura();
        when(candidatoDAO.buscarPorNroCandidato("C-02")).thenReturn(cand2);
        when(candidatoDAO.buscarPorNroCandidato("C-01")).thenReturn(cand1);
        when(cuestionarioDAO.buscarActivoOEnProcesoPorCandidato(any())).thenReturn(null);
        when(puestoDAO.buscarPorCodigo("P-01")).thenReturn(puesto);
        when(constructor.inspeccionar(puesto)).thenReturn(inspeccionValida);
        when(generador.generarClaveAcceso()).thenReturn("ABCD1234", "ABCD1234", "EFGH5678");
        when(claves.proteger("ABCD1234")).thenReturn("$2a$12$hash1");
        when(claves.proteger("EFGH5678")).thenReturn("$2a$12$hash2");
        when(configuracion.obtener()).thenReturn(parametros);

        var borrador = gestor.prepararEvaluacion(List.of("C-02", "C-01"), "P-01");

        assertNotNull(borrador.id());
        assertEquals("ANALISTA FUNCIONAL", borrador.nombre());
        assertEquals(1, borrador.competencias().size());
        assertEquals(2, borrador.filas().size());
        assertEquals("ABCD1234", borrador.filas().get(0).getClaveAcceso());
        assertEquals("EFGH5678", borrador.filas().get(1).getClaveAcceso());
        assertNull(borrador.confirmado());
        assertFalse(borrador.vencido());
        assertFalse(borrador.incierto());
        verify(generador, times(3)).generarClaveAcceso();
    }

    // --- confirmarEvaluacion ---

    private GestorEvaluaciones.Borrador prepararBorradorBasico() {
        habilitarLectura();
        when(candidatoDAO.buscarPorNroCandidato("C-02")).thenReturn(cand2);
        when(candidatoDAO.buscarPorNroCandidato("C-01")).thenReturn(cand1);
        when(cuestionarioDAO.buscarActivoOEnProcesoPorCandidato(any())).thenReturn(null);
        when(puestoDAO.buscarPorCodigo("P-01")).thenReturn(puesto);
        when(constructor.inspeccionar(puesto)).thenReturn(inspeccionValida);
        when(generador.generarClaveAcceso()).thenReturn("ABCD1234", "EFGH5678");
        when(claves.proteger("ABCD1234")).thenReturn("$2a$12$hash1");
        when(claves.proteger("EFGH5678")).thenReturn("$2a$12$hash2");
        when(configuracion.obtener()).thenReturn(parametros);
        return gestor.prepararEvaluacion(List.of("C-02", "C-01"), "P-01");
    }

    @Test
    void confirmarEvaluacionPersisteEnOrdenYEsIdempotente() {
        var borrador = prepararBorradorBasico();
        habilitarEscritura();
        doAnswer(inv -> {
            ((ProcesoEvaluacion) inv.getArgument(0)).asignarId(42);
            return null;
        }).when(procesoDAO).guardar(any());
        when(generador.generarInicial(any(), any(), any(), any(), any())).thenReturn(mock(Cuestionario.class));

        int id1 = gestor.confirmarEvaluacion(borrador);
        int id2 = gestor.confirmarEvaluacion(borrador);

        assertEquals(42, id1);
        assertEquals(42, id2);
        assertEquals(42, borrador.confirmado());

        InOrder orden = inOrder(bloqueo, procesoDAO, modeloDAO, cuestionarioDAO);
        orden.verify(bloqueo).bloquearCatalogo();
        orden.verify(bloqueo).bloquearCandidato("C-01");
        orden.verify(bloqueo).bloquearCandidato("C-02");
        orden.verify(procesoDAO).guardar(any(ProcesoEvaluacion.class));
        orden.verify(modeloDAO).guardar(any(ModeloEvaluacion.class));
        orden.verify(cuestionarioDAO, times(2)).guardar(any(Cuestionario.class));
        verify(tx, times(1)).escribir(any());
    }

    @Test
    void confirmarEvaluacionRechazaSiCambioElCatalogo() {
        var borrador = prepararBorradorBasico();
        habilitarEscritura();
        var puestoModificado = new Puesto(10, "P-01", "ANALISTA SENIOR", "Desc", false, empresa);
        when(puestoDAO.buscarPorCodigo("P-01")).thenReturn(puestoModificado);
        when(constructor.inspeccionar(puestoModificado)).thenReturn(inspeccionValida);

        var ex = assertThrows(ExcepcionNegocio.class, () -> gestor.confirmarEvaluacion(borrador));

        assertEquals(CodigoError.VALIDACION, ex.getCodigo());
        assertEquals("puesto", ex.getErrores().getFirst().campo());
        verifyNoInteractions(procesoDAO, modeloDAO);
    }

    @Test
    void confirmarEvaluacionRechazaSiCambiaronDatosDeUnCandidato() {
        var borrador = prepararBorradorBasico();
        habilitarEscritura();
        var cand1Modificado = new Candidato(1, "C-01", "PEREZ", "ANABELLA", TipoDocumento.DNI, "30111222",
                null, null, null, null, null, false);
        when(candidatoDAO.buscarPorNroCandidato("C-01")).thenReturn(cand1Modificado);

        var ex = assertThrows(ExcepcionNegocio.class, () -> gestor.confirmarEvaluacion(borrador));

        assertEquals(CodigoError.VALIDACION, ex.getCodigo());
        assertEquals("candidatos", ex.getErrores().getFirst().campo());
        verifyNoInteractions(procesoDAO, modeloDAO);
    }

    @Test
    void confirmarEvaluacionMarcaBorradorInciertoAnteFalloDePersistenciaYBloqueaReintento() {
        var borrador = prepararBorradorBasico();
        var falloSql = TraductorPersistencia.traducir(new SQLException("conexion perdida", "08006"), true);
        when(tx.escribir(any())).thenThrow(falloSql);

        assertThrows(ExcepcionPersistencia.class, () -> gestor.confirmarEvaluacion(borrador));
        assertTrue(borrador.incierto());
        assertNull(borrador.confirmado());

        var exReintento = assertThrows(ExcepcionNegocio.class, () -> gestor.confirmarEvaluacion(borrador));
        assertEquals("evaluacion", exReintento.getErrores().getFirst().campo());
        verify(tx, times(1)).escribir(any());
    }
}