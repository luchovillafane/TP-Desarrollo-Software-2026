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
public class ConsultorDAOImpl extends JdbcBase implements ConsultorDAO {
    public ConsultorDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override public Consultor buscarPorUsuario(String usuario) { return uno(jdbc.query("SELECT * FROM consultor WHERE usuario=?",(filaJdbc, numeroFilaJdbc) -> leer.consultor(filaJdbc, numeroFilaJdbc),usuario)); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Consultor x) {
        nuevo(x.getIdConsultor());
        
        x.asignarId(insertar("consultor","id_consultor","usuario,apellido,nombre,email,activo",x.getUsuario(), x.getApellido(), x.getNombre(), x.getEmail(), x.isActivo()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Consultor x) {
        
        cambiar("UPDATE consultor SET usuario=?,apellido=?,nombre=?,email=?,activo=? WHERE id_consultor=?",x.getUsuario(), x.getApellido(), x.getNombre(), x.getEmail(), x.isActivo(),id(x.getIdConsultor()));
        
    }

}
