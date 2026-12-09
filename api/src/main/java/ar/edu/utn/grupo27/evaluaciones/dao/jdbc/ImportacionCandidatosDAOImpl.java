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
public class ImportacionCandidatosDAOImpl extends JdbcBase implements ImportacionCandidatosDAO {
    public ImportacionCandidatosDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(ImportacionCandidatos x) {
        nuevo(x.getIdImportacion());
        var detalles=x.getDetalles();
        x.asignarId(insertar("importacion_candidatos","id_importacion","fecha_hora,nombre_archivo",x.getFechaHora(), x.getNombreArchivo()));
        for(var d:detalles) {
            nuevo(d.getIdDetalle());
            d.asignarId(insertar("detalle_importacion_candidato","id_detalle","nro_fila,resultado,observacion,id_importacion,id_candidato",d.getNroFila(),valor(d.getResultado()),d.getObservacion(),x.getIdImportacion(),d.getCandidato()==null?null:id(d.getCandidato().getIdCandidato())));
        }
    }

}
