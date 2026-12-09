package ar.edu.utn.grupo27.evaluaciones.dao.jdbc;
import ar.edu.utn.grupo27.evaluaciones.dao.EjecucionCuestionarioDAO;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.CalculadorResultados.CompetenciaCalculada;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.*;
@Repository @Transactional(propagation=Propagation.MANDATORY)
public class EjecucionCuestionarioDAOImpl extends JdbcBase implements EjecucionCuestionarioDAO {
    public EjecucionCuestionarioDAOImpl(JdbcTemplate jdbc){super(jdbc);}
    public Cuestionario bloquear(int q,int c){return uno(jdbc.query("SELECT q.* FROM cuestionario q JOIN candidato c USING(id_candidato) WHERE q.id_cuestionario=? AND q.id_candidato=? AND q.id_modelo_evaluacion IS NOT NULL AND NOT c.eliminado FOR UPDATE OF q",leer::cuestionario,q,c));}
    public List<Bloque> bloques(int q){return jdbc.query("SELECT id_bloque,numero_bloque,estado FROM bloque_cuestionario WHERE id_cuestionario=? ORDER BY numero_bloque",(r,n)->new Bloque(r.getInt(1),r.getInt(2),EstadoBloque.valueOf(r.getString(3))),q);}
    public List<Asignada> preguntas(int b){return jdbc.query("SELECT p.id_pregunta_cuestionario,p.id_pregunta_evaluacion,r.id_item_respuesta_evaluacion FROM pregunta_cuestionario p LEFT JOIN respuesta_candidato r USING(id_pregunta_cuestionario) WHERE p.id_bloque=? ORDER BY p.orden_en_bloque",(r,n)->new Asignada(r.getInt(1),r.getInt(2),r.getObject(3,Integer.class)),b);}
    public void crearBloques(int q,List<PreguntaEvaluacion> ps,int tam,OffsetDateTime ahora){
        if(ps.isEmpty()||tam<=0||!bloques(q).isEmpty())throw new IllegalStateException("Generación individual inválida");
        for(int i=0,b=0;i<ps.size();i+=tam){
            int nro=++b;int bid=insertar("bloque_cuestionario","id_bloque","numero_bloque,estado,fecha_apertura,id_cuestionario",nro,nro==1?"EN_PROCESO":"PENDIENTE",nro==1?ahora:null,q);
            for(int j=i;j<Math.min(ps.size(),i+tam);j++){var p=ps.get(j);insertar("pregunta_cuestionario","id_pregunta_cuestionario","orden_global,orden_en_bloque,id_bloque,id_pregunta,id_pregunta_evaluacion,id_cuestionario",j+1,j-i+1,bid,p.idPregunta(),p.idPreguntaEvaluacion(),q);}
        }
    }
    public int registrarAcceso(int q,OffsetDateTime ahora,String ip){return insertar("acceso_cuestionario","id_acceso","fecha_hora_ingreso,direccion_ip,id_cuestionario",ahora,ip,q);}
    public void cambiarEstado(int q,EstadoCuestionario a,EstadoCuestionario s,OffsetDateTime ahora){
        cambiar("UPDATE cuestionario SET estado=?,fecha_cambio_estado=?,fecha_inicio=CASE WHEN ?='EN_PROCESO' THEN COALESCE(fecha_inicio,?) ELSE fecha_inicio END,fecha_finalizacion=CASE WHEN ?='COMPLETO' THEN ? ELSE fecha_finalizacion END WHERE id_cuestionario=? AND estado=?",s.name(),ahora,s.name(),ahora,s.name(),ahora,q,a.name());
    }
    public void guardarRespuesta(int p,ItemRespuestaEvaluacion i,OffsetDateTime ahora){
        cambiar("INSERT INTO respuesta_candidato(fecha_hora,puntaje_obtenido,id_pregunta_cuestionario,id_item,id_item_respuesta_evaluacion) VALUES (?,?,?,?,?) ON CONFLICT(id_pregunta_cuestionario) DO UPDATE SET fecha_hora=EXCLUDED.fecha_hora,puntaje_obtenido=EXCLUDED.puntaje_obtenido,id_item=EXCLUDED.id_item,id_item_respuesta_evaluacion=EXCLUDED.id_item_respuesta_evaluacion",ahora,i.ponderacion(),p,i.idItem(),i.idItemRespuestaEvaluacion());
    }
    public void cerrarBloque(int b,OffsetDateTime ahora){cambiar("UPDATE bloque_cuestionario SET estado='CERRADO',fecha_cierre=? WHERE id_bloque=? AND estado='EN_PROCESO'",ahora,b);}
    public void abrirBloque(int b,OffsetDateTime ahora){cambiar("UPDATE bloque_cuestionario SET estado='EN_PROCESO',fecha_apertura=? WHERE id_bloque=? AND estado='PENDIENTE'",ahora,b);}
    public Map<Integer,Integer> seleccionesCompletas(int q){
        var mapa=new HashMap<Integer,Integer>();
        for(var b:bloques(q)){if(b.estado()!=EstadoBloque.CERRADO)throw new IllegalStateException("Bloque pendiente");for(var p:preguntas(b.id())){if(p.seleccion()==null||mapa.put(p.idHistorica(),p.seleccion())!=null)throw new IllegalStateException("Respuestas incompletas o repetidas");}}
        return Map.copyOf(mapa);
    }
    public ResultadoCompetencia construirResultado(Cuestionario q,CompetenciaCalculada c){
        var r=new ResultadoCompetencia(0,c.competencia().puntajeMinimo(),c.puntaje(),q,leer.competencia(c.competencia().idCompetencia()));
        r.cargarResultadosFactores(c.factores().stream().map(f->new ResultadoFactor(0,f.puntaje(),r,leer.factor(f.factor().idFactor()))).toList());return r;
    }
}
