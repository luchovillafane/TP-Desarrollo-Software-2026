package ar.edu.utn.grupo27.evaluaciones.dao.jdbc;

import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import java.sql.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Repository
@Transactional(readOnly=true)
public class ResultadoCompetenciaDAOImpl extends JdbcBase implements ResultadoCompetenciaDAO {
    public ResultadoCompetenciaDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override public List<ResultadoCompetencia> buscarPorCuestionario(Cuestionario q) { return jdbc.query("SELECT * FROM resultado_competencia WHERE id_cuestionario=? ORDER BY id_competencia",(r,n)->leer.resultado(r,q),id(q.getIdCuestionario())); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(ResultadoCompetencia x) {
        nuevo(x.getIdResultadoCompetencia());
        var q=x.getCuestionario(); int qid=id(q.getIdCuestionario());
        int cid=id(x.getCompetencia().getIdCompetencia());
        int hist=requerido(uno(jdbc.query("SELECT c.id_competencia_evaluacion FROM competencia_evaluacion c JOIN cuestionario q USING(id_modelo_evaluacion) WHERE q.id_cuestionario=? AND c.id_competencia=? AND q.estado='EN_PROCESO' FOR UPDATE OF q",(r,n)->r.getInt(1),qid,cid)));
        var factores=x.getResultadosFactores();
        var ids=jdbc.query("SELECT id_factor FROM factor_evaluacion WHERE id_competencia_evaluacion=?",(r,n)->r.getInt(1),hist);
        if(factores.size()!=ids.size() || !new HashSet<>(ids).equals(new HashSet<>(factores.stream().map(f->f.getFactor().getIdFactor()).toList()))) throw new IllegalArgumentException("Resultados por factor incompletos");
        x.asignarId(insertar("resultado_competencia","id_resultado_competencia","puntaje_requerido,puntaje_obtenido,id_cuestionario,id_competencia,id_competencia_evaluacion",x.getPuntajeRequerido(),x.getPuntajeObtenido(),qid,cid,hist));
        for(var f:factores){
            nuevo(f.getIdResultadoFactor()); int fid=id(f.getFactor().getIdFactor());
            int fh=requerido(uno(jdbc.query("SELECT id_factor_evaluacion FROM factor_evaluacion WHERE id_competencia_evaluacion=? AND id_factor=?",(r,n)->r.getInt(1),hist,fid)));
            f.asignarId(insertar("resultado_factor","id_resultado_factor","puntaje_obtenido,id_resultado_competencia,id_factor,id_factor_evaluacion",f.getPuntajeObtenido(),x.getIdResultadoCompetencia(),fid,fh));
        }
    }
    @Override public void actualizar(ResultadoCompetencia x) { throw new UnsupportedOperationException("Modificación de resultados fuera del alcance"); }

}
