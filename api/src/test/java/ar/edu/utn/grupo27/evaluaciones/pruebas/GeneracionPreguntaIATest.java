package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.controladores.GeneracionPreguntasController;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorGeneracionPreguntas;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GeneracionPreguntaIATest {
    final ObjectMapper json=new ObjectMapper();
    final EjecutorTransaccional tx=mock(EjecutorTransaccional.class);
    final SolicitudGeneracionIADAO solicitudes=mock(SolicitudGeneracionIADAO.class);
    final ResultadoGeneracionIADAO resultados=mock(ResultadoGeneracionIADAO.class);
    final CompetenciaDAO competencias=mock(CompetenciaDAO.class);
    final FactorDAO factores=mock(FactorDAO.class);
    final OpcionRespuestaDAO opciones=mock(OpcionRespuestaDAO.class);
    final PropuestaIA.Contexto contexto=new PropuestaIA.Contexto("C1","COMUNICACIÓN",null,"F1","ESCUCHA",null,List.of(new PropuestaIA.Opcion(1,"Frecuencia",null,List.of("Nunca","Siempre"))));
    @BeforeEach void preparar(){
        when(tx.escribir(any())).thenAnswer(i->((Supplier<?>)i.getArgument(0)).get());
        when(tx.leerReporte(any())).thenAnswer(i->((Supplier<?>)i.getArgument(0)).get());
        doAnswer(i->{((SolicitudGeneracionIA)i.getArgument(0)).asignarId(1);return null;}).when(solicitudes).guardar(any());
        doAnswer(i->{((ResultadoGeneracionIA)i.getArgument(0)).asignarId(2);return null;}).when(resultados).guardar(any());
        var c=new Competencia(1,"C1","COMUNICACIÓN",null,TipoCompetencia.ACTITUDINAL,false);
        var f=new Factor(1,"F1","ESCUCHA",null,1,false,c);
        var o=new OpcionRespuesta(1,"Frecuencia",null,false);
        o.cargarItems(List.of(new ItemOpcionRespuesta(1,1,"Nunca",o),new ItemOpcionRespuesta(2,2,"Siempre",o)));
        when(competencias.buscarPorCodigo("C1")).thenReturn(c);when(factores.buscarPorCodigo("F1")).thenReturn(f);
        when(opciones.listarActivas()).thenReturn(List.of(o));when(opciones.buscarPorId(1)).thenReturn(o);
    }
    ServicioGenAI servicio(String modo){return new ServicioGenAI(json,solicitudes,resultados,tx,modo,"","");}
    GestorGeneracionPreguntas gestor(String modo){return new GestorGeneracionPreguntas(competencias,factores,opciones,servicio(modo),tx);}
    @Test void propuestaSimuladaSeRegistraSinAceptar(){var s=servicio("SIMULADA");var r=s.generarPregunta(s.construirPrompt(contexto));assertEquals(2,r.getIdResultado());assertFalse(r.isAceptado());assertEquals("GENERADA",r.getSolicitud().getEstado());assertEquals(1,s.leerPropuesta(r).idOpcionRespuesta());verify(resultados).guardar(r);}
    @Test void realSinCredencialesNoHaceLlamadaNiCreaResultado(){var s=servicio("REAL");assertThrows(ServicioGenAI.FalloIA.class,()->s.generarPregunta(s.construirPrompt(contexto)));verify(resultados,never()).guardar(any());verify(solicitudes).actualizar(argThat(x->x.getEstado().equals("ERROR")));}
    @Test void omisionesSimultaneas(){var e=assertThrows(ExcepcionNegocio.class,()->gestor("SIMULADA").generar("",null));assertEquals(2,e.getErrores().size());verifyNoInteractions(solicitudes,resultados);}
    @Test void factorIncompatibleNoInvocaProveedor(){assertThrows(ExcepcionNegocio.class,()->gestor("SIMULADA").generar("C1","F2"));verifyNoInteractions(solicitudes,resultados);}
    @Test void aceptarSoloResultadoDeLaSesion(){var ctl=new GeneracionPreguntasController(gestor("SIMULADA"));var propia=new MockHttpSession();var otra=new MockHttpSession();var p=ctl.generar(new GeneracionPreguntasController.Solicitud("C1","F1"),propia).getBody();assertNotNull(p);assertTrue(p.simulada());assertThrows(ExcepcionNegocio.class,()->ctl.aceptar(p.idResultado(),otra));assertEquals(204,ctl.aceptar(p.idResultado(),propia).getStatusCode().value());verify(resultados).actualizar(argThat(ResultadoGeneracionIA::isAceptado));assertThrows(ExcepcionNegocio.class,()->ctl.aceptar(p.idResultado(),propia));}
}
