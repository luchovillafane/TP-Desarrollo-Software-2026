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
public class RegistroAuditoriaDAOImpl extends JdbcBase implements RegistroAuditoriaDAO {
    public RegistroAuditoriaDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(RegistroAuditoria x) {
        nuevo(x.getIdRegistroAuditoria());
        
        x.asignarId(insertar("registro_auditoria","id_registro_auditoria","fecha_hora,accion,entidad_afectada,id_entidad_afectada,descripcion,id_consultor",x.getFechaHora(), valor(x.getAccion()), x.getEntidadAfectada(), x.getIdEntidadAfectada(), x.getDescripcion(), x.getConsultor().getIdConsultor()));
        
    }

}
