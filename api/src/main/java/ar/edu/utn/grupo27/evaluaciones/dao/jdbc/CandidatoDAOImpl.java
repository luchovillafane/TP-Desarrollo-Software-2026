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
public class CandidatoDAOImpl extends JdbcBase implements CandidatoDAO {
    public CandidatoDAOImpl(JdbcTemplate jdbc) { super(jdbc); }
    @Override public List<Candidato> buscar(String apellido,String nombre,String nroCandidato) { return jdbc.query("SELECT * FROM candidato WHERE NOT eliminado AND apellido ILIKE ? ESCAPE '!' AND nombre ILIKE ? ESCAPE '!' AND nro_candidato ILIKE ? ESCAPE '!' ORDER BY apellido,nombre,id_candidato",(filaJdbc, numeroFilaJdbc) -> leer.candidato(filaJdbc, numeroFilaJdbc),patron(apellido),patron(nombre),patron(nroCandidato)); }
    @Override public Candidato buscarPorNroCandidato(String nro) { return uno(jdbc.query("SELECT * FROM candidato WHERE nro_candidato=?",(filaJdbc, numeroFilaJdbc) -> leer.candidato(filaJdbc, numeroFilaJdbc),nro)); }
    @Override public Candidato buscarPorDocumento(TipoDocumento tipo,String nro) { return uno(jdbc.query("SELECT * FROM candidato WHERE tipo_documento=? AND nro_documento=?",(filaJdbc, numeroFilaJdbc) -> leer.candidato(filaJdbc, numeroFilaJdbc),valor(tipo),nro)); }
    @Override public List<Candidato> listarActivos() { return jdbc.query("SELECT * FROM candidato WHERE NOT eliminado ORDER BY apellido,nombre,id_candidato",(filaJdbc, numeroFilaJdbc) -> leer.candidato(filaJdbc, numeroFilaJdbc)); }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void guardar(Candidato x) {
        nuevo(x.getIdCandidato());
        
        x.asignarId(insertar("candidato","id_candidato","nro_candidato,apellido,nombre,tipo_documento,nro_documento,fecha_nacimiento,genero,nacionalidad,email,escolaridad,eliminado",x.getNroCandidato(), x.getApellido(), x.getNombre(), valor(x.getTipoDocumento()), x.getNroDocumento(), x.getFechaNacimiento(), valor(x.getGenero()), x.getNacionalidad(), x.getEmail(), x.getEscolaridad(), x.isEliminado()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void actualizar(Candidato x) {
        
        cambiar("UPDATE candidato SET nro_candidato=?,apellido=?,nombre=?,tipo_documento=?,nro_documento=?,fecha_nacimiento=?,genero=?,nacionalidad=?,email=?,escolaridad=?,eliminado=? WHERE id_candidato=?",x.getNroCandidato(), x.getApellido(), x.getNombre(), valor(x.getTipoDocumento()), x.getNroDocumento(), x.getFechaNacimiento(), valor(x.getGenero()), x.getNacionalidad(), x.getEmail(), x.getEscolaridad(), x.isEliminado(),id(x.getIdCandidato()));
        
    }
    @Override @Transactional(propagation=Propagation.MANDATORY)
    public void eliminar(Candidato x) {
        cambiar("UPDATE candidato SET eliminado=TRUE WHERE id_candidato=? AND NOT eliminado",id(x.getIdCandidato()));
        x.eliminarLogicamente();
    }

}
