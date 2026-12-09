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
public class CompetenciaDAOImpl extends JdbcBase implements CompetenciaDAO {
    public CompetenciaDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override public List<Competencia> buscarPorNombre(String nombre) { return jdbc.query("SELECT * FROM competencia WHERE NOT eliminado AND nombre ILIKE ? ESCAPE '!' ORDER BY nombre,id_competencia",(filaJdbc, numeroFilaJdbc) -> leer.competencia(filaJdbc, numeroFilaJdbc),patron(nombre)); }
    @Override public Competencia buscarPorCodigo(String codigo) { return uno(jdbc.query("SELECT * FROM competencia WHERE NOT eliminado AND codigo=?",(filaJdbc, numeroFilaJdbc) -> leer.competencia(filaJdbc, numeroFilaJdbc),codigo)); }
    @Override public List<Competencia> listarActivas() { return jdbc.query("SELECT * FROM competencia WHERE NOT eliminado ORDER BY nombre,id_competencia",(filaJdbc, numeroFilaJdbc) -> leer.competencia(filaJdbc, numeroFilaJdbc)); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Competencia x) {
        nuevo(x.getIdCompetencia());
        
        x.asignarId(insertar("competencia","id_competencia","codigo,nombre,descripcion,tipo,eliminado",x.getCodigo(), x.getNombre(), x.getDescripcion(), valor(x.getTipo()), x.isEliminado()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Competencia x) {
        bloquearCatalogo();
        
        cambiar("UPDATE competencia SET codigo=?,nombre=?,descripcion=?,tipo=?,eliminado=? WHERE id_competencia=?",x.getCodigo(), x.getNombre(), x.getDescripcion(), valor(x.getTipo()), x.isEliminado(),id(x.getIdCompetencia()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void eliminar(Competencia x) {
        bloquearCatalogo();
        cambiar("UPDATE competencia SET eliminado=TRUE WHERE id_competencia=? AND NOT eliminado",id(x.getIdCompetencia()));
        x.eliminarLogicamente();
    }

}
