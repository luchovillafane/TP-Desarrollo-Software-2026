package ar.edu.utn.grupo27.evaluaciones.gestores;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalCandidato;
import ar.edu.utn.grupo27.evaluaciones.dao.EjecucionCuestionarioDAO;
import ar.edu.utn.grupo27.evaluaciones.dao.EjecucionCuestionarioDAO.Asignada;
import ar.edu.utn.grupo27.evaluaciones.dao.EjecucionCuestionarioDAO.Bloque;
import ar.edu.utn.grupo27.evaluaciones.dao.ModeloEvaluacionDAO;
import ar.edu.utn.grupo27.evaluaciones.dao.ResultadoCompetenciaDAO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.CodigoError;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorCuestionarios.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GestorCuestionariosTest {

    @Mock private EjecucionCuestionarioDAO dao;
    @Mock private ModeloEvaluacionDAO modelos;
    @Mock private ResultadoCompetenciaDAO resultados;
    @Mock private EjecutorTransaccional tx;
    @Mock private EstrategiaSeleccionPreguntas selector;

    private GestorCuestionarios gestor;
    private PrincipalCandidato principal;
    private ProcesoEvaluacion proceso;
    private Candidato candidato;
    private PreguntaEvaluacion preg1;
    private PreguntaEvaluacion preg2;
    private ItemRespuestaEvaluacion item1A;
    private ItemRespuestaEvaluacion item1B;
    private ItemRespuestaEvaluacion item2A;
    private ItemRespuestaEvaluacion item2B;
    private ModeloEvaluacion modelo;

    @BeforeEach
    void setUp() {
        gestor = new GestorCuestionarios(dao, modelos, resultados, tx, selector);
        principal = new PrincipalCandidato(1, 100);

        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var empresa = new Empresa(1, "ACME S.A.", true);
        var puesto = new Puesto(10, "P-01", "ANALISTA FUNCIONAL", "Desc", false, empresa);
        proceso = new ProcesoEvaluacion(20, ahora.minusDays(1), "EVAL 1", ahora.minusDays(1), null,
                EstadoProcesoEvaluacion.EN_CURSO, null, puesto);
        candidato = new Candidato(1, "C-01", "PEREZ", "ANA", TipoDocumento.DNI, "30111222",
                null, null, null, null, null, false);

        item1A = new ItemRespuestaEvaluacion(2001, 1, 1, "NO", BigDecimal.ZERO);
        item1B = new ItemRespuestaEvaluacion(2002, 2, 2, "SI", BigDecimal.TEN);
        item2A = new ItemRespuestaEvaluacion(2003, 1, 1, "NO", BigDecimal.ZERO);
        item2B = new ItemRespuestaEvaluacion(2004, 2, 2, "SI", BigDecimal.TEN);

        preg1 = new PreguntaEvaluacion(1001, 1, 1, "P1", "Enunciado 1", null, "BINARIA", List.of(item1A, item1B));
        preg2 = new PreguntaEvaluacion(1002, 2, 1, "P2", "Enunciado 2", null, "BINARIA", List.of(item2A, item2B));
        var factor = new FactorEvaluacion(300, 1, "F1", List.of(preg1, preg2));
        var comp = new CompetenciaEvaluacion(200, 1, "JAVA", new BigDecimal("5.00"), List.of(factor));
        modelo = new ModeloEvaluacion(5, 20, ahora.minusDays(1), "Lea atentamente.", 60, 7, 3, 2, List.of(comp));
    }

    private void habilitarEscritura() {
        when(tx.escribir(any())).thenAnswer(inv -> ((Supplier<?>) inv.getArgument(0)).get());
    }

    private Cuestionario crearCuestionario(EstadoCuestionario estado, OffsetDateTime generacion,
                                           OffsetDateTime inicio, OffsetDateTime fin, int... idsAcceso) {
        var q = new Cuestionario(100, "$2a$12$hash", estado, generacion, inicio, fin, generacion,
                3, 2, proceso, candidato);
        var accesos = Arrays.stream(idsAcceso)
                .mapToObj(id -> new AccesoCuestionario(id, generacion, "127.0.0.1", q))
                .toList();
        q.cargarAccesos(accesos);
        return q;
    }

    // --- obtenerCuestionario ---

    @Test
    void obtenerCuestionarioFallaCuandoNoExiste() {
        habilitarEscritura();
        when(dao.bloquear(100, 1)).thenReturn(null);

        var ex = assertThrows(ExcepcionNegocio.class, () -> gestor.obtenerCuestionario(principal, null));

        assertEquals(CodigoError.VALIDACION, ex.getCodigo());
        assertEquals("cuestionario", ex.getErrores().getFirst().campo());
    }

    @Test
    void obtenerCuestionarioActivoVigenteYVencido() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var activo = crearCuestionario(EstadoCuestionario.ACTIVO, ahora.minusHours(1), null, null);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);
        when(dao.bloquear(100, 1)).thenReturn(activo);

        var vistaActiva = gestor.obtenerCuestionario(principal, null);

        assertEquals("ACTIVO", vistaActiva.estado());
        assertEquals("PEREZ, ANA", vistaActiva.candidato());
        assertEquals("ANALISTA FUNCIONAL", vistaActiva.puesto());
        assertEquals(3600L, vistaActiva.segundosRestantes());
        assertNull(vistaActiva.mensaje());
        verify(dao, never()).cambiarEstado(anyInt(), any(), any(), any());

        var vencido = crearCuestionario(EstadoCuestionario.ACTIVO, ahora.minusDays(8), null, null);
        when(dao.bloquear(100, 1)).thenReturn(vencido);

        var vistaVencida = gestor.obtenerCuestionario(principal, null);

        assertEquals("SIN_CONTESTAR", vistaVencida.estado());
        assertEquals("Venció el plazo para iniciar el cuestionario.", vistaVencida.mensaje());
        verify(dao).cambiarEstado(eq(100), eq(EstadoCuestionario.ACTIVO), eq(EstadoCuestionario.SIN_CONTESTAR), any());
    }

    @Test
    void obtenerCuestionarioEnProcesoDistingueHabilitadoReanudarYSesionSuperada() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var enProceso = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(20), ahora.minusMinutes(10), null, 10, 12);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);
        when(dao.bloquear(100, 1)).thenReturn(enProceso);
        when(dao.bloques(100)).thenReturn(List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO)));
        when(dao.preguntas(50)).thenReturn(List.of(new Asignada(501, 1001, 2002)));

        var habilitada = gestor.obtenerCuestionario(principal, 12);
        assertEquals("EN_PROCESO", habilitada.estado());
        assertEquals(50, habilitada.bloque());
        assertEquals(1, habilitada.numero());
        assertEquals(1, habilitada.total());
        assertEquals(1, habilitada.preguntas().size());
        assertEquals(2002, habilitada.preguntas().getFirst().seleccion());
        assertEquals(2, habilitada.preguntas().getFirst().items().size());

        var superada = gestor.obtenerCuestionario(principal, 10);
        assertEquals("SESION_SUPERADA", superada.estado());
        assertNotNull(superada.mensaje());

        var reanudar = gestor.obtenerCuestionario(principal, null);
        assertEquals("REANUDAR", reanudar.estado());
        assertEquals(1, reanudar.numero());
        assertTrue(reanudar.preguntas().isEmpty());
    }

    @Test
    void obtenerCuestionarioEnProcesoVencidoPorTiempoOAccesosYCompleto() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);

        var sinTiempo = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(90), ahora.minusMinutes(70), null, 10);
        when(dao.bloquear(100, 1)).thenReturn(sinTiempo);

        var vistaIncompleto = gestor.obtenerCuestionario(principal, 10);
        assertEquals("INCOMPLETO", vistaIncompleto.estado());
        assertEquals("Se superó el tiempo o la cantidad de accesos permitidos.", vistaIncompleto.mensaje());
        verify(dao).cambiarEstado(eq(100), eq(EstadoCuestionario.EN_PROCESO), eq(EstadoCuestionario.INCOMPLETO), any());

        var completo = crearCuestionario(EstadoCuestionario.COMPLETO, ahora.minusMinutes(30), ahora.minusMinutes(20), ahora.minusMinutes(5), 10);
        when(dao.bloquear(100, 1)).thenReturn(completo);

        var vistaCompleto = gestor.obtenerCuestionario(principal, 10);
        assertEquals("COMPLETO", vistaCompleto.estado());
        assertEquals("El cuestionario ha sido completado con éxito.", vistaCompleto.mensaje());
    }

    // --- iniciarOReanudar ---

    @Test
    void iniciarOReanudarDesdeActivoCreaBloquesCambiaEstadoYFiltraIpLarga() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var activo = crearCuestionario(EstadoCuestionario.ACTIVO, ahora.minusMinutes(10), null, null);
        var enProceso = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(10), ahora, null, 15);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);
        when(dao.bloquear(100, 1)).thenReturn(activo, enProceso);
        when(selector.seleccionarPreguntas(modelo)).thenReturn(List.of(preg1, preg2));
        when(dao.registrarAcceso(eq(100), any(), isNull())).thenReturn(15);
        when(dao.bloques(100)).thenReturn(List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO)));
        when(dao.preguntas(50)).thenReturn(List.of(new Asignada(501, 1001, null), new Asignada(502, 1002, null)));

        var inicio = gestor.iniciarOReanudar(principal, null, "x".repeat(46));

        assertEquals(15, inicio.acceso());
        assertEquals("EN_PROCESO", inicio.vista().estado());
        assertEquals(2, inicio.vista().preguntas().size());
        verify(dao).crearBloques(eq(100), eq(List.of(preg1, preg2)), eq(2), any());
        verify(dao).cambiarEstado(eq(100), eq(EstadoCuestionario.ACTIVO), eq(EstadoCuestionario.EN_PROCESO), any());
    }

    @Test
    void iniciarOReanudarEnProcesoReanudaYConAccesoONoVigenteNoRegistraNuevo() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var enProceso1 = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(20), ahora.minusMinutes(10), null, 10);
        var enProceso2 = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(20), ahora.minusMinutes(10), null, 10, 11);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);
        when(dao.bloquear(100, 1)).thenReturn(enProceso1, enProceso2);
        when(dao.registrarAcceso(eq(100), any(), eq("127.0.0.1"))).thenReturn(11);
        when(dao.bloques(100)).thenReturn(List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO)));
        when(dao.preguntas(50)).thenReturn(List.of(new Asignada(501, 1001, null)));

        var reanudado = gestor.iniciarOReanudar(principal, null, "127.0.0.1");
        assertEquals(11, reanudado.acceso());
        verify(dao, never()).crearBloques(anyInt(), any(), anyInt(), any());

        when(dao.bloquear(100, 1)).thenReturn(enProceso2);
        var yaConAcceso = gestor.iniciarOReanudar(principal, 11, "127.0.0.1");
        assertEquals(11, yaConAcceso.acceso());
        verify(dao, times(1)).registrarAcceso(anyInt(), any(), any());

        var completo = crearCuestionario(EstadoCuestionario.COMPLETO, ahora.minusMinutes(30), ahora.minusMinutes(20), ahora.minusMinutes(5), 10);
        when(dao.bloquear(100, 1)).thenReturn(completo);
        var noVigente = gestor.iniciarOReanudar(principal, null, "127.0.0.1");
        assertNull(noVigente.acceso());
        assertEquals("COMPLETO", noVigente.vista().estado());
    }

    // --- guardarRespuestasParciales y validaciones ---

    @Test
    void guardarConSesionSuperadaOEstadoActivoNoGuarda() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);

        var enProceso = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(20), ahora.minusMinutes(10), null, 12);
        when(dao.bloquear(100, 1)).thenReturn(enProceso);
        when(dao.bloques(100)).thenReturn(List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO)));

        var vistaSuperada = gestor.guardarRespuestasParciales(principal, 10, new Envio(50, List.of()));
        assertEquals("SESION_SUPERADA", vistaSuperada.estado());
        verify(dao, never()).guardarRespuesta(anyInt(), any(), any());

        var activoConAcceso = crearCuestionario(EstadoCuestionario.ACTIVO, ahora.minusMinutes(5), null, null, 12);
        when(dao.bloquear(100, 1)).thenReturn(activoConAcceso);
        assertThrows(ExcepcionNegocio.class,
                () -> gestor.guardarRespuestasParciales(principal, 12, new Envio(50, List.of())));
    }

    @Test
    void guardarRespuestasParcialesValidaEnviosInvalidosYGuardaProgreso() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var enProceso = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(20), ahora.minusMinutes(10), null, 12);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);
        when(dao.bloquear(100, 1)).thenReturn(enProceso);
        when(dao.bloques(100)).thenReturn(List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO)));
        when(dao.preguntas(50)).thenReturn(List.of(new Asignada(501, 1001, null), new Asignada(502, 1002, null)));

        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12, null));
        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12, new Envio(99, List.of())));
        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12, new Envio(50, null)));
        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12,
                new Envio(50, List.of(new Seleccion(501, 2001), new Seleccion(502, 2003), new Seleccion(503, 2001)))));
        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12,
                new Envio(50, Collections.singletonList(null))));
        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12,
                new Envio(50, List.of(new Seleccion(999, 2001)))));
        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12,
                new Envio(50, List.of(new Seleccion(501, 9999)))));
        assertThrows(ExcepcionNegocio.class, () -> gestor.guardarRespuestasParciales(principal, 12,
                new Envio(50, List.of(new Seleccion(501, 2001), new Seleccion(501, 2002)))));

        var vista = gestor.guardarRespuestasParciales(principal, 12,
                new Envio(50, List.of(new Seleccion(501, 2002))));

        assertEquals("Progreso guardado.", vista.mensaje());
        verify(dao).guardarRespuesta(eq(501), eq(item1B), any());
        verify(dao, never()).cerrarBloque(anyInt(), any());
    }

    // --- confirmarBloque ---

    @Test
    void confirmarBloqueIncompletoFallaYConSiguienteAbreElProximo() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var enProceso = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(20), ahora.minusMinutes(10), null, 12);
        when(modelos.buscarPorProceso(20)).thenReturn(modelo);
        when(dao.bloquear(100, 1)).thenReturn(enProceso);
        when(dao.bloques(100)).thenReturn(
                List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO), new Bloque(51, 2, EstadoBloque.PENDIENTE)),
                List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO), new Bloque(51, 2, EstadoBloque.PENDIENTE)),
                List.of(new Bloque(50, 1, EstadoBloque.CERRADO), new Bloque(51, 2, EstadoBloque.EN_PROCESO)));
        when(dao.preguntas(50)).thenReturn(List.of(new Asignada(501, 1001, null)));
        when(dao.preguntas(51)).thenReturn(List.of(new Asignada(502, 1002, null)));

        assertThrows(ExcepcionNegocio.class,
                () -> gestor.confirmarBloque(principal, 12, new Envio(50, List.of())));

        var vista = gestor.confirmarBloque(principal, 12, new Envio(50, List.of(new Seleccion(501, 2002))));

        assertEquals("EN_PROCESO", vista.estado());
        assertEquals(51, vista.bloque());
        assertEquals(2, vista.numero());
        verify(dao).guardarRespuesta(eq(501), eq(item1B), any());
        verify(dao).cerrarBloque(eq(50), any());
        verify(dao).abrirBloque(eq(51), any());
        verifyNoInteractions(resultados);
    }

    @Test
    void confirmarUltimoBloqueCalculaResultadosPersisteYCompletaCuestionario() {
        habilitarEscritura();
        var ahora = OffsetDateTime.now(ZoneOffset.UTC);
        var enProceso = crearCuestionario(EstadoCuestionario.EN_PROCESO, ahora.minusMinutes(20), ahora.minusMinutes(10), null, 12);
        var completo = crearCuestionario(EstadoCuestionario.COMPLETO, ahora.minusMinutes(20), ahora.minusMinutes(10), ahora, 12);
        var resultadoMock = mock(ResultadoCompetencia.class);

        when(modelos.buscarPorProceso(20)).thenReturn(modelo);
        when(dao.bloquear(100, 1)).thenReturn(enProceso, completo);
        when(dao.bloques(100)).thenReturn(List.of(new Bloque(50, 1, EstadoBloque.EN_PROCESO)));
        when(dao.preguntas(50)).thenReturn(List.of(new Asignada(501, 1001, null), new Asignada(502, 1002, null)));
        when(dao.seleccionesCompletas(100)).thenReturn(Map.of(1001, 2002, 1002, 2003));
        when(dao.construirResultado(eq(enProceso), any())).thenReturn(resultadoMock);

        var envio = new Envio(50, List.of(new Seleccion(501, 2002), new Seleccion(502, 2003)));
        var vista = gestor.confirmarBloque(principal, 12, envio);

        assertEquals("COMPLETO", vista.estado());
        assertEquals("El cuestionario ha sido completado con éxito.", vista.mensaje());
        verify(dao).guardarRespuesta(eq(501), eq(item1B), any());
        verify(dao).guardarRespuesta(eq(502), eq(item2A), any());
        verify(dao).cerrarBloque(eq(50), any());
        verify(dao, never()).abrirBloque(anyInt(), any());
        verify(resultados).guardar(resultadoMock);
        verify(dao).cambiarEstado(eq(100), eq(EstadoCuestionario.EN_PROCESO), eq(EstadoCuestionario.COMPLETO), any());
    }
}