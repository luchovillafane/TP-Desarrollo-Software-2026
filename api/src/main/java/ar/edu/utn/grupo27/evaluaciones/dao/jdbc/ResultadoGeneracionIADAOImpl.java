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
public class ResultadoGeneracionIADAOImpl extends JdbcBase implements ResultadoGeneracionIADAO {
    public ResultadoGeneracionIADAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(ResultadoGeneracionIA x) {
        nuevo(x.getIdResultado());
        
        x.asignarId(insertar("resultado_generacion_ia","id_resultado","contenido_generado,aceptado,id_solicitud",x.getContenidoGenerado(), x.isAceptado(), x.getSolicitud().getIdSolicitud()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(ResultadoGeneracionIA x) {
        
        cambiar("UPDATE resultado_generacion_ia SET aceptado=? WHERE id_resultado=?",x.isAceptado(),id(x.getIdResultado()));
        
    }

}
