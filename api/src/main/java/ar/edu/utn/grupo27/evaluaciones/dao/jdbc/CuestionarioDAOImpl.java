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
public class CuestionarioDAOImpl extends JdbcBase implements CuestionarioDAO {
    public CuestionarioDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    private static final String Q="SELECT q.* FROM cuestionario q JOIN proceso_evaluacion p ON p.id_proceso_evaluacion=q.id_proceso_evaluacion";
    @Override public Cuestionario buscarPorId(int idCuestionario) { return uno(jdbc.query(Q+" WHERE q.id_cuestionario=?",(filaJdbc, numeroFilaJdbc) -> leer.cuestionario(filaJdbc, numeroFilaJdbc),id(idCuestionario))); }
    @Override public Cuestionario buscarActivoOEnProcesoPorCandidato(Candidato c) { return uno(jdbc.query(Q+" WHERE q.id_candidato=? AND q.estado IN ('ACTIVO','EN_PROCESO')",(filaJdbc, numeroFilaJdbc) -> leer.cuestionario(filaJdbc, numeroFilaJdbc),id(c.getIdCandidato()))); }
    @Override public List<Cuestionario> buscarPorCandidato(Candidato c) { return jdbc.query(Q+" WHERE q.id_candidato=? ORDER BY q.id_cuestionario",(filaJdbc, numeroFilaJdbc) -> leer.cuestionario(filaJdbc, numeroFilaJdbc),id(c.getIdCandidato())); }
    @Override public List<Cuestionario> buscarPorPuesto(Puesto p) { return jdbc.query(Q+" WHERE p.id_puesto=? ORDER BY q.id_cuestionario",(filaJdbc, numeroFilaJdbc) -> leer.cuestionario(filaJdbc, numeroFilaJdbc),id(p.getIdPuesto())); }
    @Override public List<Cuestionario> buscarPorProcesos(List<ProcesoEvaluacion> procesos) {
        var ids=procesos.stream().map(p->id(p.getIdProcesoEvaluacion())).distinct().toList();
        if(ids.isEmpty()) return List.of();
        return jdbc.query(Q+" WHERE q.id_proceso_evaluacion IN ("+String.join(",",Collections.nCopies(ids.size(),"?"))+") ORDER BY q.id_cuestionario",(filaJdbc, numeroFilaJdbc) -> leer.cuestionario(filaJdbc, numeroFilaJdbc),ids.toArray());
    }
    // CU025: solo cuestionario inicial. El grafo individual se genera al iniciar CU026.
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Cuestionario x) {
        nuevo(x.getIdCuestionario());
        if(x.getEstado()!=EstadoCuestionario.ACTIVO || x.getFechaInicio()!=null || x.getFechaFinalizacion()!=null || !x.getClaveAcceso().matches("^\\$2[aby]\\$[0-9]{2}\\$[./A-Za-z0-9]{53}$")) throw new IllegalArgumentException("Cuestionario inicial o hash inválido");
        int pid=id(x.getProcesoEvaluacion().getIdProcesoEvaluacion());
        int mid=requerido(uno(jdbc.query("SELECT id_modelo_evaluacion FROM modelo_evaluacion WHERE id_proceso_evaluacion=? AND sellado",(r,n)->r.getInt(1),pid)));
        x.asignarId(insertar("cuestionario","id_cuestionario","clave_acceso,estado,fecha_generacion,fecha_inicio,fecha_finalizacion,fecha_cambio_estado,maximo_accesos,cantidad_preguntas_por_bloque,id_proceso_evaluacion,id_candidato,id_modelo_evaluacion",x.getClaveAcceso(),valor(x.getEstado()),x.getFechaGeneracion(),x.getFechaInicio(),x.getFechaFinalizacion(),x.getFechaCambioEstado(),x.getMaximoAccesos(),x.getCantidadPreguntasPorBloque(),pid,id(x.getCandidato().getIdCandidato()),mid));
    }
    @Override public void actualizar(Cuestionario x) { throw new UnsupportedOperationException("Usar EjecucionCuestionarioDAO para actualizar el estado y progreso del cuestionario"); }

}
