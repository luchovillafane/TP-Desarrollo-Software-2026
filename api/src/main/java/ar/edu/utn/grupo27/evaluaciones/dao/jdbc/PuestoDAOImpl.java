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
public class PuestoDAOImpl extends JdbcBase implements PuestoDAO {
    public PuestoDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    private static final String VIGENTES="SELECT p.* FROM puesto p JOIN empresa e ON e.id_empresa=p.id_empresa WHERE NOT p.eliminado";
    @Override public List<Puesto> buscar(String codigo,String nombre,String empresa) { return jdbc.query(VIGENTES+" AND p.codigo ILIKE ? ESCAPE '!' AND p.nombre ILIKE ? ESCAPE '!' AND e.nombre ILIKE ? ESCAPE '!' ORDER BY p.nombre,p.id_puesto",(filaJdbc, numeroFilaJdbc) -> leer.puesto(filaJdbc, numeroFilaJdbc),patron(codigo),patron(nombre),patron(empresa)); }
    @Override public Puesto buscarPorCodigo(String codigo) { return uno(jdbc.query(VIGENTES+" AND p.codigo=?",(filaJdbc, numeroFilaJdbc) -> leer.puesto(filaJdbc, numeroFilaJdbc),codigo)); }
    @Override public Puesto buscarPorId(int idPuesto) { return uno(jdbc.query(VIGENTES+" AND p.id_puesto=?",(filaJdbc, numeroFilaJdbc) -> leer.puesto(filaJdbc, numeroFilaJdbc),id(idPuesto))); }
    @Override public List<Puesto> listarActivos() { return jdbc.query(VIGENTES+" ORDER BY p.nombre,p.id_puesto",(filaJdbc, numeroFilaJdbc) -> leer.puesto(filaJdbc, numeroFilaJdbc)); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Puesto x) {
        nuevo(x.getIdPuesto());
        var requisitos=x.getRequisitos(); if(requisitos.isEmpty()) throw new IllegalArgumentException("Puesto sin requisitos");
        x.asignarId(insertar("puesto","id_puesto","codigo,nombre,descripcion,eliminado,id_empresa",x.getCodigo(), x.getNombre(), x.getDescripcion(), x.isEliminado(), x.getEmpresa().getIdEmpresa()));
        for(var r:requisitos) { nuevo(r.getIdRequisito()); r.asignarId(insertar("requisito_competencia_puesto","id_requisito","puntaje_minimo,id_puesto,id_competencia",r.getPuntajeMinimo(),x.getIdPuesto(),id(r.getCompetencia().getIdCompetencia()))); }
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Puesto x) {
        // La modificación de requisitos históricos queda fuera del alcance: no sustituirlos silenciosamente.
        var guardado=leer.puesto(id(x.getIdPuesto()));
        var a=guardado.getRequisitos(); var b=x.getRequisitos();
        if(a.size()!=b.size() || a.stream().anyMatch(r->b.stream().noneMatch(s->r.getCompetencia().getIdCompetencia()==s.getCompetencia().getIdCompetencia() && r.getPuntajeMinimo().compareTo(s.getPuntajeMinimo())==0))) throw new UnsupportedOperationException("Cambio de requisitos pendiente de política histórica");
        cambiar("UPDATE puesto SET codigo=?,nombre=?,descripcion=?,eliminado=?,id_empresa=? WHERE id_puesto=?",x.getCodigo(), x.getNombre(), x.getDescripcion(), x.isEliminado(), x.getEmpresa().getIdEmpresa(),id(x.getIdPuesto()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void eliminar(Puesto x) {
        cambiar("UPDATE puesto SET eliminado=TRUE WHERE id_puesto=? AND NOT eliminado",id(x.getIdPuesto()));
        x.eliminarLogicamente();
    }

}
