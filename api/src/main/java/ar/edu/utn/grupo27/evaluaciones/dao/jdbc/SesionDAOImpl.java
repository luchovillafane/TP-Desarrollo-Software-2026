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
public class SesionDAOImpl extends JdbcBase implements SesionDAO {
    public SesionDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Sesion x) {
        nuevo(x.getIdSesion());
        
        x.asignarId(insertar("sesion","id_sesion","fecha_hora_inicio,fecha_hora_fin,activa,id_consultor",x.getFechaHoraInicio(), x.getFechaHoraFin(), x.isActiva(), x.getConsultor().getIdConsultor()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Sesion x) {
        
        cambiar("UPDATE sesion SET fecha_hora_fin=?,activa=? WHERE id_sesion=?",x.getFechaHoraFin(), x.isActiva(),id(x.getIdSesion()));
        
    }

}
