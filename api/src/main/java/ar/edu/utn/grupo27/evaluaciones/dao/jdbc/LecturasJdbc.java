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

/** Reconstrucción explícita de relaciones. No recorre asociaciones inversas. */
final class LecturasJdbc {
    private final JdbcTemplate jdbc;
    LecturasJdbc(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    private <T> T uno(String sql, RowMapper<T> mapper, Object... args) { return JdbcBase.uno(jdbc.query(sql,mapper,args)); }
    static OffsetDateTime fecha(ResultSet r,String c) throws SQLException { return r.getObject(c,OffsetDateTime.class); }
    static <E extends Enum<E>> E en(ResultSet r,String c,Class<E> tipo) throws SQLException { String v=r.getString(c); return v==null?null:Enum.valueOf(tipo,v); }
    Consultor consultor(ResultSet r,int n) throws SQLException { return new Consultor(r.getInt("id_consultor"),r.getString("usuario"),r.getString("apellido"),r.getString("nombre"),r.getString("email"),r.getBoolean("activo")); }
    Empresa empresa(ResultSet r,int n) throws SQLException { return new Empresa(r.getInt("id_empresa"),r.getString("nombre"),r.getBoolean("activa")); }
    Empresa empresa(int id) { return JdbcBase.requerido(uno("SELECT * FROM empresa WHERE id_empresa=?",this::empresa,id)); }
    Candidato candidato(ResultSet r,int n) throws SQLException { return new Candidato(r.getInt("id_candidato"),r.getString("nro_candidato"),r.getString("apellido"),r.getString("nombre"),en(r,"tipo_documento",TipoDocumento.class),r.getString("nro_documento"),r.getObject("fecha_nacimiento",LocalDate.class),en(r,"genero",Genero.class),r.getString("nacionalidad"),r.getString("email"),r.getString("escolaridad"),r.getBoolean("eliminado")); }
    Candidato candidato(int id) { return JdbcBase.requerido(uno("SELECT * FROM candidato WHERE id_candidato=?",this::candidato,id)); }
    Competencia competencia(ResultSet r,int n) throws SQLException { return new Competencia(r.getInt("id_competencia"),r.getString("codigo"),r.getString("nombre"),r.getString("descripcion"),en(r,"tipo",TipoCompetencia.class),r.getBoolean("eliminado")); }
    Competencia competencia(int id) { return JdbcBase.requerido(uno("SELECT * FROM competencia WHERE id_competencia=?",this::competencia,id)); }
    Factor factor(ResultSet r,int n) throws SQLException { return factor(r,competencia(r.getInt("id_competencia"))); }
    Factor factor(ResultSet r,Competencia c) throws SQLException { return new Factor(r.getInt("id_factor"),r.getString("codigo"),r.getString("nombre"),r.getString("descripcion"),r.getInt("nro_orden"),r.getBoolean("eliminado"),c); }
    Factor factor(int id) { return JdbcBase.requerido(uno("SELECT * FROM factor WHERE id_factor=?",this::factor,id)); }
    OpcionRespuesta opcion(ResultSet r,int n) throws SQLException {
        var o=new OpcionRespuesta(r.getInt("id_opcion_respuesta"),r.getString("nombre"),r.getString("descripcion"),r.getBoolean("eliminado"));
        o.cargarItems(jdbc.query("SELECT * FROM item_opcion_respuesta WHERE id_opcion_respuesta=? ORDER BY orden_visualizacion,id_item",(i,k)->new ItemOpcionRespuesta(i.getInt("id_item"),i.getInt("orden_visualizacion"),i.getString("descripcion"),o),o.getIdOpcionRespuesta()));
        return o;
    }
    OpcionRespuesta opcion(int id) { return JdbcBase.requerido(uno("SELECT * FROM opcion_respuesta WHERE id_opcion_respuesta=?",this::opcion,id)); }
    ItemOpcionRespuesta item(OpcionRespuesta o,int id) { return o.getItems().stream().filter(i->i.getIdItem()==id).findFirst().orElseThrow(()->new IllegalStateException("Ítem de ponderación ajeno a la opción")); }
    Pregunta pregunta(ResultSet r,int n) throws SQLException {
        var o=opcion(r.getInt("id_opcion_respuesta"));
        var p=new Pregunta(r.getInt("id_pregunta"),r.getString("nombre"),r.getString("enunciado"),r.getString("descripcion"),r.getBoolean("eliminado"),factor(r.getInt("id_factor")),o);
        p.cargarPonderaciones(jdbc.query("SELECT * FROM ponderacion_pregunta_opcion WHERE id_pregunta=? ORDER BY id_item",(w,k)->new PonderacionPreguntaOpcion(w.getInt("id_ponderacion"),w.getBigDecimal("ponderacion"),p,item(o,w.getInt("id_item"))),p.getIdPregunta()));
        return p;
    }
    Puesto puesto(ResultSet r,int n) throws SQLException {
        var p=new Puesto(r.getInt("id_puesto"),r.getString("codigo"),r.getString("nombre"),r.getString("descripcion"),r.getBoolean("eliminado"),empresa(r.getInt("id_empresa")));
        p.cargarRequisitos(jdbc.query("SELECT * FROM requisito_competencia_puesto WHERE id_puesto=? ORDER BY id_competencia",(q,k)->new RequisitoCompetenciaPuesto(q.getInt("id_requisito"),q.getBigDecimal("puntaje_minimo"),p,competencia(q.getInt("id_competencia"))),p.getIdPuesto()));
        return p;
    }
    Puesto puesto(int id) { return JdbcBase.requerido(uno("SELECT * FROM puesto WHERE id_puesto=?",this::puesto,id)); }
    ProcesoEvaluacion proceso(ResultSet r,int n) throws SQLException { return proceso(r,puesto(r.getInt("id_puesto"))); }
    ProcesoEvaluacion proceso(ResultSet r,Puesto p) throws SQLException { return new ProcesoEvaluacion(r.getInt("id_proceso_evaluacion"),fecha(r,"fecha_creacion"),r.getString("nombre_evaluacion"),fecha(r,"fecha_inicio"),fecha(r,"fecha_cierre"),en(r,"estado",EstadoProcesoEvaluacion.class),r.getString("observacion"),p); }
    ProcesoEvaluacion proceso(int id) { return JdbcBase.requerido(uno("SELECT * FROM proceso_evaluacion WHERE id_proceso_evaluacion=?",this::proceso,id)); }
    Cuestionario cuestionario(ResultSet r,int n) throws SQLException {
        var q=new Cuestionario(r.getInt("id_cuestionario"),r.getString("clave_acceso"),en(r,"estado",EstadoCuestionario.class),fecha(r,"fecha_generacion"),fecha(r,"fecha_inicio"),fecha(r,"fecha_finalizacion"),fecha(r,"fecha_cambio_estado"),r.getInt("maximo_accesos"),r.getInt("cantidad_preguntas_por_bloque"),proceso(r.getInt("id_proceso_evaluacion")),candidato(r.getInt("id_candidato")));
        q.cargarAccesos(jdbc.query("SELECT * FROM acceso_cuestionario WHERE id_cuestionario=? ORDER BY fecha_hora_ingreso,id_acceso",(a,k)->new AccesoCuestionario(a.getInt("id_acceso"),fecha(a,"fecha_hora_ingreso"),a.getString("direccion_ip"),q),q.getIdCuestionario()));
        return q;
    }
    ResultadoCompetencia resultado(ResultSet r,Cuestionario q) throws SQLException {
        var x=new ResultadoCompetencia(r.getInt("id_resultado_competencia"),r.getBigDecimal("puntaje_requerido"),r.getBigDecimal("puntaje_obtenido"),q,competencia(r.getInt("id_competencia")));
        x.cargarResultadosFactores(jdbc.query("SELECT * FROM resultado_factor WHERE id_resultado_competencia=? ORDER BY id_factor",(f,k)->new ResultadoFactor(f.getInt("id_resultado_factor"),f.getBigDecimal("puntaje_obtenido"),x,factor(f.getInt("id_factor"))),x.getIdResultadoCompetencia()));
        return x;
    }
}
