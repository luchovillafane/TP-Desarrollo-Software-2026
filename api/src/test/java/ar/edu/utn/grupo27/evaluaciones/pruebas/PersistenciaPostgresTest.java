package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.*;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dao.jdbc.PreguntaDAOImpl;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.IllegalTransactionStateException;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** Solo se permite una BD desechable, distinta de evaluaciones. No usar @Transactional en los tests:
 * se verifican COMMIT y ROLLBACK reales mediante EjecutorTransaccional. */
@SpringJUnitConfig(PersistenciaPostgresTest.Config.class)
@EnabledIfEnvironmentVariable(named="G27_RUN_DB_TESTS", matches="true")
class PersistenciaPostgresTest {
    @Configuration(proxyBeanMethods=false)
    @Import({ConfiguracionTransacciones.class, EjecutorTransaccional.class})
    @ComponentScan(basePackageClasses=PreguntaDAOImpl.class)
    static class Config {
        @Bean DataSource dataSource() {
            String url=System.getenv("G27_TEST_DB_URL");
            if(url==null || !url.matches("jdbc:postgresql://127\\.0\\.0\\.1:5432/evaluaciones_test_[a-f0-9]{12,32}"))
                throw new IllegalStateException("Se requiere una base temporal evaluaciones_test_<hex>; nunca evaluaciones");
            var ds=new DriverManagerDataSource();
            ds.setUrl(url); ds.setUsername("evaluaciones");
            String clave=System.getenv("G27_TEST_DB_PASSWORD");
            if(clave==null || clave.isBlank()) throw new IllegalStateException("Falta G27_TEST_DB_PASSWORD");
            ds.setPassword(clave);
            return ds;
        }
        @Bean JdbcTemplate jdbcTemplate(DataSource ds) { var j=new JdbcTemplate(ds); j.setQueryTimeout(20); return j; }
    }
    @Autowired JdbcTemplate jdbc;
    @Autowired EjecutorTransaccional tx;
    @Autowired PreguntaDAO preguntas;
    @Autowired PuestoDAO puestos;
    @Autowired ProcesoEvaluacionDAO procesos;
    @Autowired CuestionarioDAO cuestionarios;
    @Autowired ResultadoCompetenciaDAO resultados;
    @Autowired ConsultorDAO consultores;
    @Autowired RegistroAuditoriaDAO auditoria;

    @BeforeEach void comprobarBase() {
        assertEquals(System.getenv("G27_TEST_DB_URL").substring(System.getenv("G27_TEST_DB_URL").lastIndexOf('/')+1), jdbc.queryForObject("SELECT current_database()",String.class));
        assertEquals(4,jdbc.queryForObject("SELECT count(*) FROM flyway_schema_history WHERE version IN ('1','2','3','4') AND success",Integer.class));
        assertEquals(30,jdbc.queryForObject("SELECT count(*) FROM cuestionario",Integer.class));
        assertEquals(20,jdbc.queryForObject("SELECT count(*) FROM candidato",Integer.class));
    }
    private String marca() { return "G27_TEST_"+UUID.randomUUID(); }
    private Pregunta nueva(String nombre,String enunciado) {
        var base=Objects.requireNonNull(preguntas.buscarPorId(2));
        var p=new Pregunta(nombre,enunciado,"Prueba aislada",base.getFactor(),base.getOpcionRespuesta());
        var items=p.getOpcionRespuesta().obtenerItems();
        for(int i=0;i<items.size();i++) p.agregarPonderacion(items.get(i),i==0?BigDecimal.TEN:BigDecimal.ZERO);
        return p;
    }
    private void auditar(Pregunta p,TipoAccionAuditoria tipo) {
        auditoria.guardar(new RegistroAuditoria(0,OffsetDateTime.now(),tipo,"Pregunta",p.getIdPregunta(),"Prueba JDBC",Objects.requireNonNull(consultores.buscarPorUsuario("consultor"))));
    }
    private int cuenta(String sql,Object... args) { return Objects.requireNonNull(jdbc.queryForObject(sql,Integer.class,args)); }
    @Test void buscarPreguntasConAndYExclusionDeBajas() {
        var lista=preguntas.buscar("comunicaci","escucha","escucha");
        assertEquals(2,lista.size());
        assertTrue(lista.stream().allMatch(p->!p.isEliminado() && p.validarPonderaciones()));
        assertTrue(preguntas.buscar("comunicaci","inexistente","escucha").isEmpty());
        assertThrows(IllegalArgumentException.class,()->preguntas.buscar(" ",null,""));
        assertNull(preguntas.buscarPorId(2_000_000_000));
        assertTrue(preguntas.buscar(null,null,"' OR 1=1 --").isEmpty());
    }
    @Test void altaModificacionBajaYAuditoriaConfirmadas() {
        String m=marca(); var p=nueva(m,"Enunciado "+m);
        tx.escribir(()->{preguntas.guardar(p);auditar(p,TipoAccionAuditoria.ALTA);return null;});
        assertTrue(p.getIdPregunta()>36);
        var guardada=Objects.requireNonNull(preguntas.buscarPorId(p.getIdPregunta()));
        assertTrue(guardada.validarPonderaciones());
        assertEquals(1,preguntas.buscar(null,null,m).size());
        assertTrue(preguntas.buscar(null,null,m.replace("_","%_")).isEmpty());
        assertTrue(preguntas.existePorNombreEnFactor(p.getFactor(),"  "+m.toLowerCase(Locale.ROOT)+"  "));
        assertFalse(preguntas.existeOtroPorNombreEnFactor(p.getFactor(),m,p.getIdPregunta()));
        guardada.modificarDatos(m,"Modificado "+m,null);
        guardada.limpiarPonderaciones(); var items=guardada.getOpcionRespuesta().obtenerItems();
        for(int i=0;i<items.size();i++) guardada.agregarPonderacion(items.get(i),i==items.size()-1?BigDecimal.TEN:BigDecimal.ZERO);
        tx.escribir(()->{preguntas.actualizar(guardada);auditar(guardada,TipoAccionAuditoria.MODIFICACION);return null;});
        var modificada=Objects.requireNonNull(preguntas.buscarPorId(p.getIdPregunta()));
        assertEquals("Modificado "+m,modificada.getEnunciado());
        assertTrue(modificada.validarPonderaciones());
        int cantidad=modificada.getPonderaciones().size();
        tx.escribir(()->{preguntas.eliminar(modificada);auditar(modificada,TipoAccionAuditoria.BAJA_LOGICA);return null;});
        assertNull(preguntas.buscarPorId(p.getIdPregunta()));
        assertEquals(1,cuenta("SELECT count(*) FROM pregunta WHERE id_pregunta=? AND eliminado",p.getIdPregunta()));
        assertEquals(cantidad,cuenta("SELECT count(*) FROM ponderacion_pregunta_opcion WHERE id_pregunta=?",p.getIdPregunta()));
        assertEquals(3,cuenta("SELECT count(*) FROM registro_auditoria WHERE entidad_afectada='Pregunta' AND id_entidad_afectada=?",p.getIdPregunta()));
        var otra=nueva(m,"Modificado "+m);
        tx.escribir(()->{preguntas.guardar(otra);return null;});
        assertNotNull(preguntas.buscarPorId(otra.getIdPregunta()));
    }
    @Test void duplicadoRealSeTraduceYNoDejaPesos() {
        String m=marca();var p=nueva(m,m); tx.escribir(()->{preguntas.guardar(p);return null;});
        var otro=nueva(m.toLowerCase(Locale.ROOT),m+" distinto");
        var ex=assertThrows(ExcepcionPersistencia.class,()->tx.escribir(()->{preguntas.guardar(otro);return null;}));
        assertEquals(CodigoError.DUPLICADO,ex.getCodigo());
        assertEquals("23505",ex.getSqlState());
        assertEquals(1,cuenta("SELECT count(*) FROM pregunta WHERE lower(nombre)=lower(?)",m));
    }
    @Test void rollbackIncluyePreguntaPonderacionesYAuditoria() {
        var p=nueva(marca(),marca());
        assertThrows(IllegalStateException.class,()->tx.escribir(()->{preguntas.guardar(p);auditar(p,TipoAccionAuditoria.ALTA);throw new IllegalStateException("Fallo intencional");}));
        assertTrue(p.getIdPregunta()>0);
        assertEquals(0,cuenta("SELECT count(*) FROM pregunta WHERE id_pregunta=?",p.getIdPregunta()));
        assertEquals(0,cuenta("SELECT count(*) FROM ponderacion_pregunta_opcion WHERE id_pregunta=?",p.getIdPregunta()));
        assertEquals(0,cuenta("SELECT count(*) FROM registro_auditoria WHERE entidad_afectada='Pregunta' AND id_entidad_afectada=?",p.getIdPregunta()));
    }
    @Test void errorDiferidoEnCommitSeTraduce() {
        var base=Objects.requireNonNull(preguntas.buscarPorId(2)); String m=marca();
        var ex=assertThrows(ExcepcionPersistencia.class,()->tx.escribir(()->{
            jdbc.update("INSERT INTO pregunta(nombre,enunciado,eliminado,id_factor,id_opcion_respuesta) VALUES (?,?,false,?,?)",m,m,base.getFactor().getIdFactor(),base.getOpcionRespuesta().getIdOpcionRespuesta());
            // El INSERT es valido por si solo; el trigger diferido rechaza el COMMIT.
            assertEquals(1,cuenta("SELECT count(*) FROM pregunta WHERE nombre=?",m)); return null;
        }));
        assertEquals(CodigoError.RESTRICCION_INTEGRIDAD,ex.getCodigo());
        assertEquals("23514",ex.getSqlState());
        assertEquals(0,cuenta("SELECT count(*) FROM pregunta WHERE nombre=?",m));
    }
    @Test void aislamientoYTransaccionObligatoria() {
        assertEquals("read committed",tx.escribir(()->jdbc.queryForObject("SHOW transaction_isolation",String.class)));
        assertEquals("repeatable read",tx.leerReporte(()->jdbc.queryForObject("SHOW transaction_isolation",String.class)));
        assertEquals("on",tx.leerReporte(()->jdbc.queryForObject("SHOW transaction_read_only",String.class)));
        var p=nueva(marca(),marca());
        assertThrows(IllegalTransactionStateException.class,()->preguntas.guardar(p));
        assertEquals(0,p.getIdPregunta());
    }
    @Test void ordenMeritoRealDesdeDao() {
        tx.leerReporte(()->{
            var puesto=Objects.requireNonNull(puestos.buscarPorCodigo("DEMO-P01"));
            var ev=procesos.buscarPorPuesto(puesto);
            assertEquals(2,ev.size());
            var primera=ev.stream().filter(e->e.getIdProcesoEvaluacion()==1).findFirst().orElseThrow();
            var qs=cuestionarios.buscarPorProcesos(List.of(primera,primera));
            assertEquals(8,qs.size());
            var filas=qs.stream().map(q->new FilaOrdenMerito(q,q.getEstado()==EstadoCuestionario.COMPLETO?resultados.buscarPorCuestionario(q):List.of())).toList();
            var orden=new OrdenMerito(puesto,OffsetDateTime.now(),"Prueba",filas); orden.ordenarCandidatos();
            assertEquals(List.of(1,2,2,4),orden.getAprobados().stream().map(FilaOrdenMerito::getPosicion).toList());
            var esperados=List.of("9","7.5","7.5","6");
            for(int i=0;i<4;i++) assertEquals(0,new BigDecimal(esperados.get(i)).compareTo(orden.getAprobados().get(i).getPuntajeTotal()));
            assertEquals(1,orden.getNoAprobados().size());
            assertEquals(0,new BigDecimal("6.5").compareTo(orden.getNoAprobados().getFirst().getPuntajeTotal()));
            assertNull(orden.getNoAprobados().getFirst().getPosicion());
            assertEquals(3,orden.getSinCompletar().size());
            assertTrue(orden.getSinCompletar().stream().allMatch(f->f.getPuntajeTotal()==null && f.getPosicion()==null));
            var todos=cuestionarios.buscarPorProcesos(ev);
            assertEquals(14,todos.size());
            assertEquals(13L,todos.stream().map(q->q.getCandidato().getIdCandidato()).distinct().count());
            assertEquals(7L,todos.stream().filter(q->q.getEstado()==EstadoCuestionario.COMPLETO).count());
            assertTrue(procesos.buscarPorPuesto(puestos.buscarPorCodigo("DEMO-P05")).isEmpty());
            return null;
        });
    }
    @Test void consultoresActivosEInactivos() {
        assertTrue(consultores.buscarPorUsuario("consultor").estaActivo());
        assertFalse(consultores.buscarPorUsuario("consultor_inactivo_demo").estaActivo());
        assertNull(consultores.buscarPorUsuario("no-existe-"+marca()));
    }
    @Test void dosAltasConcurrentesSoloUnaConfirma() throws Exception {
        String m=marca();var a=nueva(m,m+" A");var b=nueva(m,m+" B");
        var barrera=new CyclicBarrier(2); var pool=Executors.newFixedThreadPool(2);
        try {
            Callable<String> tareaA=()->intento(a,barrera); Callable<String> tareaB=()->intento(b,barrera);
            var fa=pool.submit(tareaA);var fb=pool.submit(tareaB);
            assertEquals(Set.of("OK","23505"),Set.of(fa.get(35,TimeUnit.SECONDS),fb.get(35,TimeUnit.SECONDS)));
            assertEquals(1,cuenta("SELECT count(*) FROM pregunta WHERE nombre=? AND NOT eliminado",m));
        } finally { pool.shutdownNow(); assertTrue(pool.awaitTermination(25,TimeUnit.SECONDS)); }
    }
    private String intento(Pregunta p,CyclicBarrier barrera) throws Exception {
        barrera.await(10,TimeUnit.SECONDS);
        try {tx.escribir(()->{jdbc.execute("SET LOCAL lock_timeout='10s'");preguntas.guardar(p);return null;});return "OK";}
        catch(ExcepcionPersistencia ex){return ex.getSqlState();}
    }
}
