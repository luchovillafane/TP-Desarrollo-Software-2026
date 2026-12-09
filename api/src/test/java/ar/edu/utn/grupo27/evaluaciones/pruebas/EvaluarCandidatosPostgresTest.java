package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.gestores.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import ar.edu.utn.grupo27.evaluaciones.dao.ModeloEvaluacionDAO;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
/** Ejecutar separadamente de las pruebas que requieren 30 cuestionarios demo. Solo BD temporal V5. */
@SpringJUnitConfig(EvaluarCandidatosPostgresTest.Config.class)
@EnabledIfEnvironmentVariable(named="G27_RUN_E8_DB_TESTS",matches="true")
class EvaluarCandidatosPostgresTest {
    @Configuration(proxyBeanMethods=false)
    @Import({PersistenciaPostgresTest.Config.class,GestorEvaluaciones.class,ConstructorModeloEvaluacion.class,GeneradorCuestionarios.class,ServicioClavesAcceso.class,ServicioConfiguracion.class,ServicioAutenticacionCandidato.class})
    static class Config {}
    @Autowired JdbcTemplate jdbc;
    @Autowired GestorEvaluaciones gestor;
    @Autowired ModeloEvaluacionDAO modelos;
    @Autowired ServicioClavesAcceso claves;
    @Autowired ServicioAutenticacionCandidato autenticacion;
    private int cuenta(String sql,Object... args){return jdbc.queryForObject(sql,Integer.class,args);}
    @Test void confirmaModeloCompartidoYRevalidaDisponibilidad(){
        String bd=jdbc.queryForObject("SELECT current_database()",String.class);
        assertNotNull(bd);assertTrue(bd.matches("evaluaciones_test_[a-f0-9]{12,32}"));
        assertEquals(1,cuenta("SELECT count(*) FROM flyway_schema_history WHERE version='5' AND success"));
        List<String> candidatos=jdbc.queryForList("SELECT nro_candidato FROM candidato c WHERE NOT eliminado AND NOT EXISTS(SELECT 1 FROM cuestionario q WHERE q.id_candidato=c.id_candidato AND q.estado IN ('ACTIVO','EN_PROCESO')) ORDER BY nro_candidato LIMIT 2",String.class);
        assertEquals(2,candidatos.size());
        String puesto=gestor.listarPuestos().stream().map(p->p.getCodigo()).filter(c->gestor.seleccionarPuesto(c).getCompetenciasNoEvaluables().isEmpty()).findFirst().orElseThrow();
        int procesos=cuenta("SELECT count(*) FROM proceso_evaluacion");
        var borrador=gestor.prepararEvaluacion(candidatos,puesto);var otro=gestor.prepararEvaluacion(candidatos,puesto);
        assertEquals(procesos,cuenta("SELECT count(*) FROM proceso_evaluacion"));
        int id=gestor.confirmarEvaluacion(borrador);
        assertEquals(id,gestor.confirmarEvaluacion(borrador));
        assertEquals(procesos+1,cuenta("SELECT count(*) FROM proceso_evaluacion"));
        assertEquals(1,cuenta("SELECT count(*) FROM modelo_evaluacion WHERE id_proceso_evaluacion=? AND sellado",id));
        assertNotNull(modelos.buscarPorProceso(id));
        assertEquals(2,cuenta("SELECT count(*) FROM cuestionario WHERE id_proceso_evaluacion=? AND estado='ACTIVO' AND fecha_inicio IS NULL",id));
        assertEquals(1,cuenta("SELECT count(DISTINCT id_modelo_evaluacion) FROM cuestionario WHERE id_proceso_evaluacion=?",id));
        assertEquals(0,cuenta("SELECT count(*) FROM bloque_cuestionario b JOIN cuestionario q USING(id_cuestionario) WHERE q.id_proceso_evaluacion=?",id));
        for(var f:borrador.filas()){
            String hash=jdbc.queryForObject("SELECT q.clave_acceso FROM cuestionario q JOIN candidato c USING(id_candidato) WHERE q.id_proceso_evaluacion=? AND c.nro_candidato=?",String.class,id,f.getNroCandidato());
            assertNotEquals(f.getClaveAcceso(),hash);assertTrue(claves.verificar(f.getClaveAcceso(),hash));
            var datos=jdbc.queryForMap("SELECT c.tipo_documento,c.nro_documento,c.id_candidato,q.id_cuestionario FROM cuestionario q JOIN candidato c USING(id_candidato) WHERE q.id_proceso_evaluacion=? AND c.nro_candidato=?",id,f.getNroCandidato());
            var principal=autenticacion.autenticarCandidato((String)datos.get("tipo_documento"),(String)datos.get("nro_documento"),f.getClaveAcceso());
            assertEquals(datos.get("id_candidato"),principal.idCandidato());assertEquals(datos.get("id_cuestionario"),principal.idCuestionario());
            assertEquals(0,cuenta("SELECT count(*) FROM acceso_cuestionario WHERE id_cuestionario=?",principal.idCuestionario()));
        }
        assertThrows(ExcepcionNegocio.class,()->gestor.confirmarEvaluacion(otro));
        assertEquals(procesos+1,cuenta("SELECT count(*) FROM proceso_evaluacion"));
    }
}
