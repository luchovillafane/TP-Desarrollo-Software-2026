package ar.edu.utn.grupo27.evaluaciones.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.*;
@Repository
public class BloqueoEvaluacion {
    private final JdbcTemplate jdbc;
    public BloqueoEvaluacion(JdbcTemplate jdbc){this.jdbc=jdbc;}
    @Transactional(propagation=Propagation.MANDATORY)
    public void bloquearCatalogo(){
        jdbc.query("SELECT pg_advisory_xact_lock(2707,65)",(r,n)->1);
        jdbc.execute("LOCK TABLE empresa, puesto, competencia, factor, requisito_competencia_puesto, opcion_respuesta, pregunta, item_opcion_respuesta, ponderacion_pregunta_opcion IN SHARE MODE");
    }
    @Transactional(propagation=Propagation.MANDATORY)
    public void bloquearCandidato(String nro){jdbc.query("SELECT id_candidato FROM candidato WHERE nro_candidato=? FOR UPDATE",(r,n)->r.getInt(1),nro);}
}
