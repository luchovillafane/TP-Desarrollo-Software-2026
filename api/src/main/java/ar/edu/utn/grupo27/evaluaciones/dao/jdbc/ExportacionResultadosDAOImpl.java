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
public class ExportacionResultadosDAOImpl extends JdbcBase implements ExportacionResultadosDAO {
    public ExportacionResultadosDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(ExportacionResultados x) {
        nuevo(x.getIdExportacion());
        
        x.asignarId(insertar("exportacion_resultados","id_exportacion","fecha_hora,nombre_archivo,ruta_destino,id_puesto",x.getFechaHora(), x.getNombreArchivo(), x.getRutaDestino(), x.getPuesto().getIdPuesto()));
        
    }

}
