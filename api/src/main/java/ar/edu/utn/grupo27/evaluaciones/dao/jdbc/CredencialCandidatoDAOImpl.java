package ar.edu.utn.grupo27.evaluaciones.dao.jdbc;

import ar.edu.utn.grupo27.evaluaciones.dao.CredencialCandidatoDAO;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly=true)
public class CredencialCandidatoDAOImpl extends JdbcBase implements CredencialCandidatoDAO {
    public CredencialCandidatoDAOImpl(JdbcTemplate jdbc){super(jdbc);}
    @Override public Credencial buscarVigente(TipoDocumento tipo,String documento){
        // Un único SELECT consistente; no habilitar registros demo sin modelo histórico.
        return uno(jdbc.query("""
            SELECT c.id_candidato,q.id_cuestionario,q.clave_acceso
            FROM candidato c JOIN cuestionario q ON q.id_candidato=c.id_candidato
            JOIN modelo_evaluacion m ON m.id_modelo_evaluacion=q.id_modelo_evaluacion
              AND m.id_proceso_evaluacion=q.id_proceso_evaluacion AND m.sellado
            WHERE c.tipo_documento=? AND c.nro_documento=? AND NOT c.eliminado
              AND q.estado IN ('ACTIVO','EN_PROCESO')
            """,(r,n)->new Credencial(r.getInt(1),r.getInt(2),r.getString(3)),tipo.name(),documento));
    }
}
