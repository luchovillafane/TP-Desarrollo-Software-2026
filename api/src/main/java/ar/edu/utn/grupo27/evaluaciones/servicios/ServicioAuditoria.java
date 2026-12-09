package ar.edu.utn.grupo27.evaluaciones.servicios;

import ar.edu.utn.grupo27.evaluaciones.dao.RegistroAuditoriaDAO;
import ar.edu.utn.grupo27.evaluaciones.entidades.Consultor;
import ar.edu.utn.grupo27.evaluaciones.entidades.RegistroAuditoria;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoAccionAuditoria;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import org.springframework.stereotype.Service;

/** Auditoría del CU023. El DAO exige una transacción externa MANDATORY. */
@Service
public class ServicioAuditoria {
    private final RegistroAuditoriaDAO registros;
    public ServicioAuditoria(RegistroAuditoriaDAO registros) {
        this.registros = Objects.requireNonNull(registros);
    }
    public void registrarBajaLogica(String entidad, int idEntidad, Consultor consultor) {
        registros.guardar(new RegistroAuditoria(0, OffsetDateTime.now(ZoneOffset.UTC),
            TipoAccionAuditoria.BAJA_LOGICA, entidad, idEntidad, "Baja lógica", consultor));
    }
}
