package ar.edu.utn.grupo27.evaluaciones.dao.jdbc;
import ar.edu.utn.grupo27.evaluaciones.dao.ModeloEvaluacionDAO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.*;
import java.util.List;

@Repository
@Transactional(readOnly=true)
public class ModeloEvaluacionDAOImpl extends JdbcBase implements ModeloEvaluacionDAO {
    public ModeloEvaluacionDAOImpl(JdbcTemplate jdbc){super(jdbc);}
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(ModeloEvaluacion m){
        nuevo(m.idModeloEvaluacion());
        // Igual orden de adquisición que V3. No se altera el catálogo desde este DAO.
        bloquearCatalogo();
        jdbc.execute("LOCK TABLE competencia, factor, requisito_competencia_puesto, opcion_respuesta, pregunta, item_opcion_respuesta, ponderacion_pregunta_opcion IN SHARE MODE");
        int mid=insertar("modelo_evaluacion","id_modelo_evaluacion","id_proceso_evaluacion,fecha_creacion,instrucciones,tiempo_maximo_cuestionario,tiempo_maximo_estado_activo,maximo_accesos,cantidad_preguntas_por_bloque",id(m.idProcesoEvaluacion()),m.fechaCreacion(),m.instrucciones(),m.tiempoMaximoCuestionario(),m.tiempoMaximoEstadoActivo(),m.maximoAccesos(),m.cantidadPreguntasPorBloque());
        for(var c:m.competencias()){
            nuevo(c.idCompetenciaEvaluacion());
            int cid=insertar("competencia_evaluacion","id_competencia_evaluacion","id_modelo_evaluacion,id_competencia,nombre,puntaje_minimo",mid,c.idCompetencia(),c.nombre(),c.puntajeMinimo());
            for(var f:c.factores()){
                nuevo(f.idFactorEvaluacion());
                int fid=insertar("factor_evaluacion","id_factor_evaluacion","id_competencia_evaluacion,id_factor,nombre",cid,f.idFactor(),f.nombre());
                for(var p:f.preguntas()){
                    nuevo(p.idPreguntaEvaluacion());
                    int pid=insertar("pregunta_evaluacion","id_pregunta_evaluacion","id_factor_evaluacion,id_pregunta,id_opcion_respuesta,nombre,enunciado,descripcion,nombre_opcion_respuesta",fid,p.idPregunta(),p.idOpcionRespuesta(),p.nombre(),p.enunciado(),p.descripcion(),p.nombreOpcionRespuesta());
                    for(var i:p.items()){
                        nuevo(i.idItemRespuestaEvaluacion());
                        insertar("item_respuesta_evaluacion","id_item_respuesta_evaluacion","id_pregunta_evaluacion,id_item,orden_visualizacion,descripcion,ponderacion",pid,i.idItem(),i.ordenVisualizacion(),i.descripcion(),i.ponderacion());
                    }
                }
            }
        }
        cambiar("UPDATE modelo_evaluacion SET sellado=TRUE WHERE id_modelo_evaluacion=?",mid);
    }
    @Override public ModeloEvaluacion buscarPorProceso(int idProcesoEvaluacion){
        return uno(jdbc.query("SELECT * FROM modelo_evaluacion WHERE id_proceso_evaluacion=? AND sellado",(r,n)->new ModeloEvaluacion(r.getInt("id_modelo_evaluacion"),r.getInt("id_proceso_evaluacion"),LecturasJdbc.fecha(r,"fecha_creacion"),r.getString("instrucciones"),r.getInt("tiempo_maximo_cuestionario"),r.getInt("tiempo_maximo_estado_activo"),r.getInt("maximo_accesos"),r.getInt("cantidad_preguntas_por_bloque"),competencias(r.getInt("id_modelo_evaluacion"))),id(idProcesoEvaluacion)));
    }
    private List<CompetenciaEvaluacion> competencias(int mid){
        return jdbc.query("SELECT * FROM competencia_evaluacion WHERE id_modelo_evaluacion=? ORDER BY id_competencia",(r,n)->new CompetenciaEvaluacion(r.getInt("id_competencia_evaluacion"),r.getInt("id_competencia"),r.getString("nombre"),r.getBigDecimal("puntaje_minimo"),factores(r.getInt("id_competencia_evaluacion"))),mid);
    }
    private List<FactorEvaluacion> factores(int cid){
        return jdbc.query("SELECT * FROM factor_evaluacion WHERE id_competencia_evaluacion=? ORDER BY id_factor",(r,n)->new FactorEvaluacion(r.getInt("id_factor_evaluacion"),r.getInt("id_factor"),r.getString("nombre"),preguntas(r.getInt("id_factor_evaluacion"))),cid);
    }
    private List<PreguntaEvaluacion> preguntas(int fid){
        return jdbc.query("SELECT * FROM pregunta_evaluacion WHERE id_factor_evaluacion=? ORDER BY id_pregunta",(r,n)->new PreguntaEvaluacion(r.getInt("id_pregunta_evaluacion"),r.getInt("id_pregunta"),r.getInt("id_opcion_respuesta"),r.getString("nombre"),r.getString("enunciado"),r.getString("descripcion"),r.getString("nombre_opcion_respuesta"),items(r.getInt("id_pregunta_evaluacion"))),fid);
    }
    private List<ItemRespuestaEvaluacion> items(int pid){
        return jdbc.query("SELECT * FROM item_respuesta_evaluacion WHERE id_pregunta_evaluacion=? ORDER BY orden_visualizacion",(r,n)->new ItemRespuestaEvaluacion(r.getInt("id_item_respuesta_evaluacion"),r.getInt("id_item"),r.getInt("orden_visualizacion"),r.getString("descripcion"),r.getBigDecimal("ponderacion")),pid);
    }
}
