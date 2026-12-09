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
public class FactorDAOImpl extends JdbcBase implements FactorDAO {
    public FactorDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    private static final String VIGENTES="SELECT f.* FROM factor f JOIN competencia c ON c.id_competencia=f.id_competencia WHERE NOT f.eliminado AND NOT c.eliminado";
    @Override public List<Factor> buscar(String competencia,String factor) { return jdbc.query(VIGENTES+" AND c.nombre ILIKE ? ESCAPE '!' AND f.nombre ILIKE ? ESCAPE '!' ORDER BY c.nombre,f.nro_orden,f.id_factor",(filaJdbc, numeroFilaJdbc) -> leer.factor(filaJdbc, numeroFilaJdbc),patron(competencia),patron(factor)); }
    @Override public List<Factor> buscarPorCompetencia(Competencia c) { return jdbc.query(VIGENTES+" AND c.id_competencia=? ORDER BY f.nro_orden,f.id_factor",(r,n)->leer.factor(r,c),id(c.getIdCompetencia())); }
    @Override public Factor buscarPorCodigo(String codigo) { return uno(jdbc.query(VIGENTES+" AND f.codigo=?",(filaJdbc, numeroFilaJdbc) -> leer.factor(filaJdbc, numeroFilaJdbc),codigo)); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Factor x) {
        nuevo(x.getIdFactor());
        
        x.asignarId(insertar("factor","id_factor","codigo,nombre,descripcion,nro_orden,eliminado,id_competencia",x.getCodigo(), x.getNombre(), x.getDescripcion(), x.getNroOrden(), x.isEliminado(), x.getCompetencia().getIdCompetencia()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Factor x) {
        bloquearCatalogo();
        
        cambiar("UPDATE factor SET codigo=?,nombre=?,descripcion=?,nro_orden=?,eliminado=? WHERE id_factor=?",x.getCodigo(), x.getNombre(), x.getDescripcion(), x.getNroOrden(), x.isEliminado(),id(x.getIdFactor()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void eliminar(Factor x) {
        bloquearCatalogo();
        cambiar("UPDATE factor SET eliminado=TRUE WHERE id_factor=? AND NOT eliminado",id(x.getIdFactor()));
        x.eliminarLogicamente();
    }

}
