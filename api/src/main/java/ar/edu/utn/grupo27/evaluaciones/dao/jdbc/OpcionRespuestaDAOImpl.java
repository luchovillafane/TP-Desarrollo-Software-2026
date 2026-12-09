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
public class OpcionRespuestaDAOImpl extends JdbcBase implements OpcionRespuestaDAO {
    public OpcionRespuestaDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override public List<OpcionRespuesta> buscarPorNombre(String nombre) { return jdbc.query("SELECT * FROM opcion_respuesta WHERE NOT eliminado AND nombre ILIKE ? ESCAPE '!' ORDER BY nombre,id_opcion_respuesta",(filaJdbc, numeroFilaJdbc) -> leer.opcion(filaJdbc, numeroFilaJdbc),patron(nombre)); }
    @Override public OpcionRespuesta buscarPorId(int idOpcionRespuesta) { return uno(jdbc.query("SELECT * FROM opcion_respuesta WHERE NOT eliminado AND id_opcion_respuesta=?",(filaJdbc, numeroFilaJdbc) -> leer.opcion(filaJdbc, numeroFilaJdbc),id(idOpcionRespuesta))); }
    @Override public List<OpcionRespuesta> listarActivas() { return jdbc.query("SELECT * FROM opcion_respuesta WHERE NOT eliminado ORDER BY nombre,id_opcion_respuesta",(filaJdbc, numeroFilaJdbc) -> leer.opcion(filaJdbc, numeroFilaJdbc)); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(OpcionRespuesta x) {
        nuevo(x.getIdOpcionRespuesta());
        bloquearCatalogo(); if(!x.validarOrdenConsecutivo()) throw new IllegalArgumentException("Ítems no consecutivos o insuficientes");
        x.asignarId(insertar("opcion_respuesta","id_opcion_respuesta","nombre,descripcion,eliminado",x.getNombre(), x.getDescripcion(), x.isEliminado()));
        for(var i:x.obtenerItems()) { nuevo(i.getIdItem()); i.asignarId(insertar("item_opcion_respuesta","id_item","orden_visualizacion,descripcion,id_opcion_respuesta",i.getOrdenVisualizacion(),i.getDescripcion(),x.getIdOpcionRespuesta())); }
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(OpcionRespuesta x) {
        bloquearCatalogo();
        var a=leer.opcion(id(x.getIdOpcionRespuesta())).obtenerItems(); var b=x.obtenerItems();
        if(a.size()!=b.size() || a.stream().anyMatch(i->b.stream().noneMatch(j->i.getIdItem()==j.getIdItem() && i.getOrdenVisualizacion()==j.getOrdenVisualizacion() && i.getDescripcion().equals(j.getDescripcion())))) throw new UnsupportedOperationException("Cambio de ítems pendiente de política histórica");
        cambiar("UPDATE opcion_respuesta SET nombre=?,descripcion=?,eliminado=? WHERE id_opcion_respuesta=?",x.getNombre(), x.getDescripcion(), x.isEliminado(),id(x.getIdOpcionRespuesta()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void eliminar(OpcionRespuesta x) {
        bloquearCatalogo();
        cambiar("UPDATE opcion_respuesta SET eliminado=TRUE WHERE id_opcion_respuesta=? AND NOT eliminado",id(x.getIdOpcionRespuesta()));
        x.eliminarLogicamente();
    }

}
