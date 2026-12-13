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
public class PreguntaDAOImpl extends JdbcBase implements PreguntaDAO {
    public PreguntaDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    private static final String VIGENTES="SELECT p.* FROM pregunta p JOIN factor f ON f.id_factor=p.id_factor JOIN competencia c ON c.id_competencia=f.id_competencia WHERE NOT p.eliminado AND NOT f.eliminado AND NOT c.eliminado";
    @Override public List<Pregunta> buscar(String competencia,String factor,String nombrePregunta) {
        if(sinCriterios(competencia,factor,nombrePregunta)) throw new IllegalArgumentException("Informar al menos un criterio");
        return jdbc.query(VIGENTES+" AND (c.nombre ILIKE ? ESCAPE '!' OR c.codigo ILIKE ? ESCAPE '!') AND (f.nombre ILIKE ? ESCAPE '!' OR f.codigo ILIKE ? ESCAPE '!') AND p.nombre ILIKE ? ESCAPE '!' ORDER BY c.nombre,f.nombre,p.nombre,p.id_pregunta",(filaJdbc, numeroFilaJdbc) -> leer.pregunta(filaJdbc, numeroFilaJdbc),patron(competencia),patron(competencia),patron(factor),patron(factor),patron(nombrePregunta));
    }
    @Override public Pregunta buscarPorId(int idPregunta) { return uno(jdbc.query(VIGENTES+" AND p.id_pregunta=?",(filaJdbc, numeroFilaJdbc) -> leer.pregunta(filaJdbc, numeroFilaJdbc),id(idPregunta))); }
    @Override public List<Pregunta> buscarPorFactor(Factor f) { return jdbc.query(VIGENTES+" AND p.id_factor=? ORDER BY p.nombre,p.id_pregunta",(filaJdbc, numeroFilaJdbc) -> leer.pregunta(filaJdbc, numeroFilaJdbc),id(f.getIdFactor())); }
    private boolean duplicado(Factor f,String texto,String columna,int excluir) {
        // columna es constante interna; comparación exacta, no solo de huellas.
        return existe("SELECT EXISTS(SELECT 1 FROM pregunta WHERE NOT eliminado AND id_factor=? AND lower(btrim("+columna+"))=lower(btrim(?)) AND id_pregunta<>?)",id(f.getIdFactor()),texto,excluir);
    }
    @Override public boolean existePorNombreEnFactor(Factor f,String nombre) { return duplicado(f,nombre,"nombre",0); }
    @Override public boolean existePorEnunciadoEnFactor(Factor f,String enunciado) { return duplicado(f,enunciado,"enunciado",0); }
    @Override public boolean existeOtroPorNombreEnFactor(Factor f,String nombre,int idPregunta) { return duplicado(f,nombre,"nombre",id(idPregunta)); }
    @Override public boolean existeOtroPorEnunciadoEnFactor(Factor f,String enunciado,int idPregunta) { return duplicado(f,enunciado,"enunciado",id(idPregunta)); }
    private void validar(Pregunta p) {
        if(p.isEliminado() || !p.validarPonderaciones()) throw new IllegalArgumentException("Pregunta eliminada o ponderaciones inválidas");
        if(!existe("SELECT EXISTS(SELECT 1 FROM factor f JOIN competencia c ON c.id_competencia=f.id_competencia WHERE f.id_factor=? AND NOT f.eliminado AND NOT c.eliminado)",id(p.getFactor().getIdFactor()))) throw new IllegalArgumentException("Factor o competencia no vigente");
        if(!existe("SELECT EXISTS(SELECT 1 FROM opcion_respuesta WHERE id_opcion_respuesta=? AND NOT eliminado)",id(p.getOpcionRespuesta().getIdOpcionRespuesta()))) throw new IllegalArgumentException("Opción no vigente");
    }
    private void pesos(Pregunta p) {
        var nuevos=new ArrayList<PonderacionPreguntaOpcion>();
        for(var w:p.getPonderaciones()) {
            int item=id(w.getItem().getIdItem());
            int key=insertar("ponderacion_pregunta_opcion","id_ponderacion","ponderacion,id_pregunta,id_item",w.getPonderacion(),p.getIdPregunta(),item);
            nuevos.add(new PonderacionPreguntaOpcion(key,w.getPonderacion(),p,w.getItem()));
        }
        p.cargarPonderaciones(nuevos);
        validarPregunta(p.getIdPregunta());
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Pregunta p) {
        nuevo(p.getIdPregunta()); bloquearCatalogo(); validar(p);
        p.asignarId(insertar("pregunta","id_pregunta","nombre,enunciado,descripcion,eliminado,id_factor,id_opcion_respuesta",p.getNombre(),p.getEnunciado(),p.getDescripcion(),false,p.getFactor().getIdFactor(),p.getOpcionRespuesta().getIdOpcionRespuesta()));
        pesos(p);
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Pregunta p) {
        bloquearCatalogo(); validar(p);
        cambiar("UPDATE pregunta SET nombre=?,enunciado=?,descripcion=?,id_opcion_respuesta=? WHERE id_pregunta=? AND id_factor=? AND NOT eliminado",p.getNombre(),p.getEnunciado(),p.getDescripcion(),p.getOpcionRespuesta().getIdOpcionRespuesta(),id(p.getIdPregunta()),id(p.getFactor().getIdFactor()));
        // Los pesos no tienen referencias entrantes según V3; las respuestas conservan sus puntajes.
        jdbc.update("DELETE FROM ponderacion_pregunta_opcion WHERE id_pregunta=?",p.getIdPregunta());
        pesos(p);
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void eliminar(Pregunta p) {
        bloquearCatalogo();
        cambiar("UPDATE pregunta SET eliminado=TRUE WHERE id_pregunta=? AND NOT eliminado",id(p.getIdPregunta()));
        p.eliminarLogicamente();
    }

}
