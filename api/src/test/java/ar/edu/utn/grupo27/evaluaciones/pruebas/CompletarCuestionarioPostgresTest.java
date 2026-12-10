package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.gestores.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorCuestionarios.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalCandidato;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Solo BD desechable V5. Se ejecuta después de las regresiones de los datos demo. */
@SpringJUnitConfig(CompletarCuestionarioPostgresTest.Config.class)
@EnabledIfEnvironmentVariable(named="G27_RUN_E8_DB_TESTS",matches="true")
class CompletarCuestionarioPostgresTest {
    @Configuration(proxyBeanMethods=false)
    @Import({PersistenciaPostgresTest.Config.class,GestorEvaluaciones.class,ConstructorModeloEvaluacion.class,GeneradorCuestionarios.class,ServicioClavesAcceso.class,ServicioConfiguracion.class,GestorCuestionarios.class,SelectorPreguntasAleatorias.class,GeneradorReportes.class})
    static class Config {}
    @Autowired JdbcTemplate jdbc;@Autowired GestorEvaluaciones evaluaciones;@Autowired GestorCuestionarios gestor;@Autowired GeneradorReportes reportes;@Autowired ar.edu.utn.grupo27.evaluaciones.dao.ConsultorDAO consultores;
    private int cuenta(String sql,Object... args){return jdbc.queryForObject(sql,Integer.class,args);}
    @Test void iniciarReanudarConfirmarYFinalizar(){
        assertTrue(Objects.requireNonNull(jdbc.queryForObject("SELECT current_database()",String.class)).matches("evaluaciones_test_[a-f0-9]{12,32}"));
        assertEquals(1,cuenta("SELECT count(*) FROM flyway_schema_history WHERE version='5' AND success"));
        var numeros=jdbc.queryForList("SELECT nro_candidato FROM candidato c WHERE NOT eliminado AND NOT EXISTS(SELECT 1 FROM cuestionario q WHERE q.id_candidato=c.id_candidato AND q.estado IN ('ACTIVO','EN_PROCESO')) ORDER BY nro_candidato LIMIT 1",String.class);
        assertEquals(1,numeros.size());
        String puesto=evaluaciones.listarPuestos().stream().map(p->p.getCodigo()).filter(c->evaluaciones.seleccionarPuesto(c).getCompetenciasNoEvaluables().isEmpty()).findFirst().orElseThrow();
        int proceso=evaluaciones.confirmarEvaluacion(evaluaciones.prepararEvaluacion(numeros,puesto));
        var p=jdbc.queryForObject("SELECT id_candidato,id_cuestionario FROM cuestionario WHERE id_proceso_evaluacion=?",(r,n)->new PrincipalCandidato(r.getInt(1),r.getInt(2)),proceso);
        int q=p.idCuestionario();assertEquals("ACTIVO",gestor.obtenerCuestionario(p,null).estado());
        assertEquals(0,cuenta("SELECT count(*) FROM acceso_cuestionario WHERE id_cuestionario=?",q));
        assertThrows(ExcepcionNegocio.class,()->gestor.obtenerCuestionario(new PrincipalCandidato(p.idCandidato()+100000,q),null));
        var inicio=gestor.iniciarOReanudar(p,null,"127.0.0.1");var v=inicio.vista();assertEquals("EN_PROCESO",v.estado());
        assertEquals(inicio.acceso(),gestor.iniciarOReanudar(p,inicio.acceso(),"127.0.0.1").acceso());
        assertEquals(1,cuenta("SELECT count(*) FROM acceso_cuestionario WHERE id_cuestionario=?",q));
        assertEquals(0,cuenta("SELECT count(*) FROM (SELECT pe.id_factor_evaluacion,count(*) FROM pregunta_cuestionario pc JOIN pregunta_evaluacion pe USING(id_pregunta_evaluacion) WHERE pc.id_cuestionario=? GROUP BY pe.id_factor_evaluacion HAVING count(*)<>2) t",q));
        var pregunta=v.preguntas().getFirst();var parcial=new Envio(v.bloque(),List.of(new Seleccion(pregunta.id(),pregunta.items().getFirst().id())));
        assertThrows(ExcepcionNegocio.class,()->gestor.confirmarBloque(p,inicio.acceso(),new Envio(v.bloque(),List.of())));
        gestor.guardarRespuestasParciales(p,inicio.acceso(),parcial);
        assertEquals("REANUDAR",gestor.obtenerCuestionario(p,null).estado());var re=gestor.iniciarOReanudar(p,null,"127.0.0.1");
        assertEquals(v.bloque(),re.vista().bloque());assertEquals(pregunta.id(),re.vista().preguntas().getFirst().id());assertEquals(pregunta.items().getFirst().id(),re.vista().preguntas().getFirst().seleccion());
        assertEquals("SESION_SUPERADA",gestor.obtenerCuestionario(p,inicio.acceso()).estado());
        Vista actual=re.vista();int pasos=0;
        while(actual.estado().equals("EN_PROCESO")){assertTrue(++pasos<=actual.total());var envio=new Envio(actual.bloque(),actual.preguntas().stream().map(x->new Seleccion(x.id(),x.items().getFirst().id())).toList());actual=gestor.confirmarBloque(p,re.acceso(),envio);if(actual.estado().equals("EN_PROCESO"))assertThrows(ExcepcionNegocio.class,()->gestor.confirmarBloque(p,re.acceso(),envio));}
        assertEquals("COMPLETO",actual.estado());assertEquals(2,cuenta("SELECT count(*) FROM acceso_cuestionario WHERE id_cuestionario=?",q));
        assertEquals(0,cuenta("SELECT count(*) FROM bloque_cuestionario WHERE id_cuestionario=? AND estado<>'CERRADO'",q));
        assertEquals(cuenta("SELECT count(*) FROM competencia_evaluacion c JOIN cuestionario q USING(id_modelo_evaluacion) WHERE q.id_cuestionario=?",q),cuenta("SELECT count(*) FROM resultado_competencia WHERE id_cuestionario=?",q));
        assertEquals(1,cuenta("SELECT count(*) FROM cuestionario WHERE id_cuestionario=? AND estado='COMPLETO' AND fecha_finalizacion IS NOT NULL",q));
        // CU028 real: consume los resultados que acaba de generar CU026, no los datos seed.
        var consultor=Objects.requireNonNull(consultores.buscarPorUsuario("consultor"));
        var principal=new ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalConsultor(new ar.edu.utn.grupo27.evaluaciones.entidades.Sesion(0,java.time.OffsetDateTime.now(),null,true,consultor));
        var contexto=org.springframework.security.core.context.SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(principal,null,List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CONSULTOR"))));
        org.springframework.security.core.context.SecurityContextHolder.setContext(contexto);
        try {
            int idPuesto=cuenta("SELECT id_puesto FROM proceso_evaluacion WHERE id_proceso_evaluacion=?",proceso);
            var reporte=reportes.generarOrdenMerito(idPuesto,List.of(proceso));
            assertEquals(1,reporte.getCantidadAprobados()+reporte.getCantidadNoAprobados());assertEquals(0,reporte.getCantidadSinCompletar());
            var fila=java.util.stream.Stream.concat(reporte.getAprobados().stream(),reporte.getNoAprobados().stream()).findFirst().orElseThrow();
            assertEquals(q,fila.getIdCuestionario());assertEquals(proceso,fila.getIdProcesoEvaluacion());assertEquals(2,fila.getCantidadAccesos());
            var esperado=jdbc.queryForObject("SELECT avg(puntaje_obtenido) FROM resultado_competencia WHERE id_cuestionario=?",java.math.BigDecimal.class,q);
            assertEquals(esperado.setScale(2,java.math.RoundingMode.HALF_UP),fila.getPuntajeTotal());
            assertEquals(0,cuenta("SELECT count(*) FROM resultado_competencia WHERE id_cuestionario=? AND id_competencia_evaluacion IS NULL",q));
            assertFalse(reporte.getAdvertencias().isEmpty());
        } finally {org.springframework.security.core.context.SecurityContextHolder.clearContext();}

    }
}
