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
public class ProcesoEvaluacionDAOImpl extends JdbcBase implements ProcesoEvaluacionDAO {
    public ProcesoEvaluacionDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override public List<ProcesoEvaluacion> buscarPorPuesto(Puesto p) { return jdbc.query("SELECT * FROM proceso_evaluacion WHERE id_puesto=? ORDER BY fecha_creacion,id_proceso_evaluacion",(r,n)->leer.proceso(r,p),id(p.getIdPuesto())); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(ProcesoEvaluacion x) {
        nuevo(x.getIdProcesoEvaluacion());
        
        x.asignarId(insertar("proceso_evaluacion","id_proceso_evaluacion","fecha_creacion,estado,observacion,nombre_evaluacion,fecha_inicio,fecha_cierre,id_puesto",x.getFechaCreacion(), valor(x.getEstado()), x.getObservacion(), x.getNombreEvaluacion(), x.getFechaInicio(), x.getFechaCierre(), x.getPuesto().getIdPuesto()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(ProcesoEvaluacion x) {
        
        cambiar("UPDATE proceso_evaluacion SET estado=?,observacion=?,nombre_evaluacion=?,fecha_inicio=?,fecha_cierre=? WHERE id_proceso_evaluacion=?",valor(x.getEstado()), x.getObservacion(), x.getNombreEvaluacion(), x.getFechaInicio(), x.getFechaCierre(),id(x.getIdProcesoEvaluacion()));
        
    }

}
