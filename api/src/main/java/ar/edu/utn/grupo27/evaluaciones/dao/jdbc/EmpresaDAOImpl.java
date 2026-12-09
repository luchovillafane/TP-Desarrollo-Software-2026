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
public class EmpresaDAOImpl extends JdbcBase implements EmpresaDAO {
    public EmpresaDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override public Empresa buscarPorNombre(String nombre) { return uno(jdbc.query("SELECT * FROM empresa WHERE lower(btrim(nombre))=lower(btrim(?))",(filaJdbc, numeroFilaJdbc) -> leer.empresa(filaJdbc, numeroFilaJdbc),nombre)); }
    @Override public List<Empresa> listar() { return jdbc.query("SELECT * FROM empresa ORDER BY nombre,id_empresa",(filaJdbc, numeroFilaJdbc) -> leer.empresa(filaJdbc, numeroFilaJdbc)); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Empresa x) {
        nuevo(x.getIdEmpresa());
        
        x.asignarId(insertar("empresa","id_empresa","nombre,activa",x.getNombre(), x.isActiva()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Empresa x) {
        
        cambiar("UPDATE empresa SET nombre=?,activa=? WHERE id_empresa=?",x.getNombre(), x.isActiva(),id(x.getIdEmpresa()));
        
    }

}
