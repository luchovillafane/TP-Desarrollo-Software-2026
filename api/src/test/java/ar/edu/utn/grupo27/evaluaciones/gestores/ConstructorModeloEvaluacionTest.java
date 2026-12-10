package ar.edu.utn.grupo27.evaluaciones.gestores;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ar.edu.utn.grupo27.evaluaciones.dao.FactorDAO;
import ar.edu.utn.grupo27.evaluaciones.dao.PreguntaDAO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import ar.edu.utn.grupo27.evaluaciones.excepciones.CodigoError;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConstructorModeloEvaluacionTest {

    @Mock
    private FactorDAO factorDAO;

    @Mock
    private PreguntaDAO preguntaDAO;

    private ConstructorModeloEvaluacion constructor;
    private Empresa empresa;
    private OpcionRespuesta opcionVigente;
    private ItemOpcionRespuesta item1;
    private ItemOpcionRespuesta item2;

    @BeforeEach
    void setUp() {
        constructor = new ConstructorModeloEvaluacion(factorDAO, preguntaDAO);
        empresa = new Empresa(1, "ACME S.A.", true);
        opcionVigente = new OpcionRespuesta(10, "ESCALA FRECUENCIA", "Escala estándar", false);
        item1 = new ItemOpcionRespuesta(101, 1, "NUNCA", opcionVigente);
        item2 = new ItemOpcionRespuesta(102, 2, "SIEMPRE", opcionVigente);
        opcionVigente.cargarItems(List.of(item1, item2));
    }

    private Puesto crearPuesto(List<RequisitoCompetenciaPuesto> requisitos) {
        var puesto = new Puesto(1, "P-01", "ANALISTA FUNCIONAL", "Descripción", false, empresa);
        puesto.cargarRequisitos(requisitos);
        return puesto;
    }

    private Pregunta crearPreguntaValida(int id, Factor factor, String nombre, String enunciado) {
        var pregunta = new Pregunta(id, nombre, enunciado, "Detalle " + id, false, factor, opcionVigente);
        pregunta.limpiarPonderaciones();
        // Se cargan en orden inverso para verificar el ordenamiento por ordenVisualizacion
        pregunta.agregarPonderacion(item2, new BigDecimal("7.5000"));
        pregunta.agregarPonderacion(item1, new BigDecimal("2.5000"));
        return pregunta;
    }

    @Test
    void puestoSinRequisitosInformaMotivoYNoConsultaDaos() {
        var puesto = crearPuesto(List.of());

        var inspeccion = constructor.inspeccionar(puesto);

        assertTrue(inspeccion.competencias().isEmpty());
        assertEquals("P-01", inspeccion.detalle().getCodigoPuesto());
        assertEquals("ANALISTA FUNCIONAL", inspeccion.detalle().getNombrePuesto());
        assertEquals("ACME S.A.", inspeccion.detalle().getEmpresa());
        assertEquals(List.of("El puesto no tiene competencias requeridas"),
                inspeccion.detalle().getCompetenciasNoEvaluables());
        verifyNoInteractions(factorDAO, preguntaDAO);
    }

    @Test
    void competenciaEliminadaNoConsultaFactoresYSeMarcaNoEvaluable() {
        var compEliminada = new Competencia(1, "C01", "LIDERAZGO", null, TipoCompetencia.ACTITUDINAL, true);
        var puesto = crearPuesto(List.of());
        puesto.cargarRequisitos(List.of(new RequisitoCompetenciaPuesto(1, new BigDecimal("6.00"), puesto, compEliminada)));

        var inspeccion = constructor.inspeccionar(puesto);

        assertTrue(inspeccion.competencias().isEmpty());
        assertEquals(List.of("LIDERAZGO"), inspeccion.detalle().getCompetenciasNoEvaluables());
        verifyNoInteractions(factorDAO, preguntaDAO);
    }

    @Test
    void competenciaVigenteSinFactoresSeMarcaNoEvaluable() {
        var comp = new Competencia(2, "C02", "COMUNICACION", null, TipoCompetencia.ACTITUDINAL, false);
        var puesto = crearPuesto(List.of());
        puesto.cargarRequisitos(List.of(new RequisitoCompetenciaPuesto(2, new BigDecimal("7.00"), puesto, comp)));
        when(factorDAO.buscarPorCompetencia(comp)).thenReturn(List.of());

        var inspeccion = constructor.inspeccionar(puesto);

        assertTrue(inspeccion.competencias().isEmpty());
        assertEquals(List.of("COMUNICACION"), inspeccion.detalle().getCompetenciasNoEvaluables());
        verify(factorDAO).buscarPorCompetencia(comp);
        verifyNoInteractions(preguntaDAO);
    }

    @Test
    void factorConMenosDeDosPreguntasVigentesConOpcionVigenteSeDescarta() {
        var comp = new Competencia(3, "C03", "ANALISIS", null, TipoCompetencia.TECNICA, false);
        var factor = new Factor(30, "F01", "SINTESIS", null, 1, false, comp);
        var opcionEliminada = new OpcionRespuesta(99, "ELIMINADA", null, true);
        var puesto = crearPuesto(List.of());
        puesto.cargarRequisitos(List.of(new RequisitoCompetenciaPuesto(3, new BigDecimal("6.00"), puesto, comp)));

        var preguntaValida = crearPreguntaValida(1, factor, "P1", "ENUNCIADO 1");
        var preguntaEliminada = new Pregunta(2, "P2", "ENUNCIADO 2", null, true, factor, opcionVigente);
        var preguntaConOpcionEliminada = new Pregunta(3, "P3", "ENUNCIADO 3", null, false, factor, opcionEliminada);

        when(factorDAO.buscarPorCompetencia(comp)).thenReturn(List.of(factor));
        when(preguntaDAO.buscarPorFactor(factor))
                .thenReturn(List.of(preguntaValida, preguntaEliminada, preguntaConOpcionEliminada));

        var inspeccion = constructor.inspeccionar(puesto);

        assertTrue(inspeccion.competencias().isEmpty());
        assertEquals(List.of("ANALISIS"), inspeccion.detalle().getCompetenciasNoEvaluables());
    }

    @Test
    void preguntaConPonderacionesInvalidasLanzaExcepcionConsistencia() {
        var comp = new Competencia(4, "C04", "CALIDAD", null, TipoCompetencia.TECNICA, false);
        var factor = new Factor(40, "F01", "PRECISION", null, 1, false, comp);
        var puesto = crearPuesto(List.of());
        puesto.cargarRequisitos(List.of(new RequisitoCompetenciaPuesto(4, new BigDecimal("8.00"), puesto, comp)));

        var pValida = crearPreguntaValida(10, factor, "P10", "ENUNCIADO 10");
        var pInvalida = new Pregunta(11, "P11", "ENUNCIADO 11", null, false, factor, opcionVigente);
        pInvalida.limpiarPonderaciones();

        when(factorDAO.buscarPorCompetencia(comp)).thenReturn(List.of(factor));
        when(preguntaDAO.buscarPorFactor(factor)).thenReturn(List.of(pValida, pInvalida));

        var ex = assertThrows(ExcepcionNegocio.class, () -> constructor.inspeccionar(puesto));
        assertEquals(CodigoError.CONSISTENCIA, ex.getCodigo());
    }

    @Test
    void inspeccionExitosaConstruyeModeloHistoricoConItemsOrdenadosYOmiteFactorIncompleto() {
        var comp = new Competencia(5, "C05", "TRABAJO EN EQUIPO", null, TipoCompetencia.ACTITUDINAL, false);
        var factorIncompleto = new Factor(50, "F01", "EMPATIA", null, 1, false, comp);
        var factorValido = new Factor(51, "F02", "COLABORACION", null, 2, false, comp);
        var puesto = crearPuesto(List.of());
        puesto.cargarRequisitos(List.of(new RequisitoCompetenciaPuesto(5, new BigDecimal("6.50"), puesto, comp)));

        var pSola = crearPreguntaValida(20, factorIncompleto, "P20", "ENUNCIADO 20");
        var p1 = crearPreguntaValida(21, factorValido, "P21", "ENUNCIADO 21");
        var p2 = crearPreguntaValida(22, factorValido, "P22", "ENUNCIADO 22");

        when(factorDAO.buscarPorCompetencia(comp)).thenReturn(List.of(factorIncompleto, factorValido));
        when(preguntaDAO.buscarPorFactor(factorIncompleto)).thenReturn(List.of(pSola));
        when(preguntaDAO.buscarPorFactor(factorValido)).thenReturn(List.of(p1, p2));

        var inspeccion = constructor.inspeccionar(puesto);

        assertTrue(inspeccion.detalle().getCompetenciasNoEvaluables().isEmpty());
        assertEquals(1, inspeccion.competencias().size());

        var compEval = inspeccion.competencias().getFirst();
        assertEquals(5, compEval.idCompetencia());
        assertEquals("TRABAJO EN EQUIPO", compEval.nombre());
        assertEquals(0, new BigDecimal("6.50").compareTo(compEval.puntajeMinimo()));
        assertEquals(1, compEval.factores().size());

        var factorEval = compEval.factores().getFirst();
        assertEquals(51, factorEval.idFactor());
        assertEquals("COLABORACION", factorEval.nombre());
        assertEquals(2, factorEval.preguntas().size());

        var pregEval = factorEval.preguntas().getFirst();
        assertEquals(21, pregEval.idPregunta());
        assertEquals(10, pregEval.idOpcionRespuesta());
        assertEquals("ESCALA FRECUENCIA", pregEval.nombreOpcionRespuesta());
        assertEquals(2, pregEval.items().size());
        assertEquals(1, pregEval.items().get(0).ordenVisualizacion());
        assertEquals("NUNCA", pregEval.items().get(0).descripcion());
        assertEquals(0, new BigDecimal("2.5000").compareTo(pregEval.items().get(0).ponderacion()));
        assertEquals(2, pregEval.items().get(1).ordenVisualizacion());
        assertEquals("SIEMPRE", pregEval.items().get(1).descripcion());
        assertEquals(0, new BigDecimal("7.5000").compareTo(pregEval.items().get(1).ponderacion()));
    }

    @Test
    void puestoConCompetenciasMixtasSeparaEvaluablesDeNoEvaluables() {
        var compOk = new Competencia(6, "C06", "RESOLUCION", null, TipoCompetencia.TECNICA, false);
        var compNo = new Competencia(7, "C07", "NEGOCIACION", null, TipoCompetencia.ACTITUDINAL, false);
        var factorOk = new Factor(60, "F01", "LOGICA", null, 1, false, compOk);
        var puesto = crearPuesto(List.of());
        puesto.cargarRequisitos(List.of(
                new RequisitoCompetenciaPuesto(6, new BigDecimal("6.00"), puesto, compOk),
                new RequisitoCompetenciaPuesto(7, new BigDecimal("5.00"), puesto, compNo)));

        when(factorDAO.buscarPorCompetencia(compOk)).thenReturn(List.of(factorOk));
        when(preguntaDAO.buscarPorFactor(factorOk)).thenReturn(List.of(
                crearPreguntaValida(31, factorOk, "P31", "ENUNCIADO 31"),
                crearPreguntaValida(32, factorOk, "P32", "ENUNCIADO 32")));
        when(factorDAO.buscarPorCompetencia(compNo)).thenReturn(List.of());

        var inspeccion = constructor.inspeccionar(puesto);

        assertEquals(1, inspeccion.competencias().size());
        assertEquals("RESOLUCION", inspeccion.competencias().getFirst().nombre());
        assertEquals(List.of("NEGOCIACION"), inspeccion.detalle().getCompetenciasNoEvaluables());
    }
}