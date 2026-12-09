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
public class SolicitudGeneracionIADAOImpl extends JdbcBase implements SolicitudGeneracionIADAO {
    public SolicitudGeneracionIADAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(SolicitudGeneracionIA x) {
        nuevo(x.getIdSolicitud());
        
        x.asignarId(insertar("solicitud_generacion_ia","id_solicitud","fecha_hora,prompt,tipo_solicitud,estado",x.getFechaHora(), x.getPrompt(), x.getTipoSolicitud(), x.getEstado()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(SolicitudGeneracionIA x) {
        
        cambiar("UPDATE solicitud_generacion_ia SET estado=? WHERE id_solicitud=?",x.getEstado(),id(x.getIdSolicitud()));
        
    }

}
