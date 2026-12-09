package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAuditoria;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorPreguntas;
import ar.edu.utn.grupo27.evaluaciones.controladores.PreguntasController;
import java.util.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GestionPreguntasTest {
    PreguntaDAO preguntas; CompetenciaDAO competencias; FactorDAO factores;
    EjecutorTransaccional tx; GestorPreguntas gestor;
    Competencia c = new Competencia(1,"C1","Comunicación",null,TipoCompetencia.ACTITUDINAL,false);
    Factor f = new Factor(2,"F2","Escucha",null,1,false,c);
    OpcionRespuesta o = new OpcionRespuesta(3,"Frecuencia",null,false);
    Pregunta p = new Pregunta(4,"Atención","¿Escucha con atención?",null,false,f,o);
    @BeforeEach void preparar() {
        preguntas=mock(PreguntaDAO.class); competencias=mock(CompetenciaDAO.class); factores=mock(FactorDAO.class);
        tx=mock(EjecutorTransaccional.class); when(tx.leerReporte(any())).thenAnswer(i -> ((Supplier<?>)i.getArgument(0)).get());
        gestor=new GestorPreguntas(preguntas,competencias,factores,tx,mock(OpcionRespuestaDAO.class),mock(ServicioAuditoria.class));
    }
    @Test void criteriosVaciosOLargosNoConsultan() {
        var e=assertThrows(ExcepcionNegocio.class,()->gestor.buscar(null,"  ",""));
        assertEquals("Debe ingresar al menos un criterio de búsqueda",e.getErrores().getFirst().mensaje());
        assertThrows(ExcepcionNegocio.class,()->gestor.buscar("","","a".repeat(101)));
        verifyNoInteractions(preguntas,tx);
    }
    @Test void criteriosYMapeoSinBajas() {
        var baja=new Pregunta(5,"Baja","Texto",null,true,f,o);
        when(preguntas.buscar("Comunicación","Escucha","%_")).thenReturn(List.of(p,baja));
        var filas=gestor.buscar(" Comunicación ","Escucha","%_");
        assertEquals(1,filas.size());var dto=filas.getFirst();assertEquals(4,dto.getIdPregunta());assertEquals(p.getEnunciado(),dto.getEnunciado());
        assertEquals(c.getNombre(),dto.getCompetencia());assertEquals(f.getNombre(),dto.getFactor());
        verify(preguntas).buscar("Comunicación","Escucha","%_");
    }
    @Test void catalogosDependientesYBusquedaSinCoincidencias() {
        when(competencias.listarActivas()).thenReturn(List.of(c)); when(competencias.buscarPorCodigo("C1")).thenReturn(c);
        when(factores.buscar("","")).thenReturn(List.of(f));when(factores.buscarPorCompetencia(c)).thenReturn(List.of(f));
        when(preguntas.buscar("","","inexistente")).thenReturn(List.of());
        assertEquals("C1",gestor.listarCompetencias().getFirst().getCodigo());assertEquals("F2",gestor.listarFactores(null).getFirst().getCodigo());
        assertEquals("F2",gestor.listarFactores("C1").getFirst().getCodigo());assertTrue(gestor.buscar(null,null,"inexistente").isEmpty());
        assertEquals(CodigoError.NO_ENCONTRADO,assertThrows(ExcepcionNegocio.class,()->gestor.listarFactores("X")).getCodigo());
    }
    @Test void controladorMapeaErrorFuncional() {
        var controller=new PreguntasController(gestor);
        var e=assertThrows(ExcepcionNegocio.class,()->controller.buscar("","",""));
        var respuesta=controller.negocio(e);
        assertEquals(400,respuesta.getStatusCode().value());assertEquals("VALIDACION",respuesta.getBody().codigo());
        assertEquals("criterios",respuesta.getBody().errores().getFirst().campo());
    }
}
