package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.excepciones.TraductorPersistencia;
import java.util.Objects;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Frontera externa de los casos de uso. No anidar dentro de @Transactional.
 * Los DAO de escritura participan mediante MANDATORY; sus lecturas mediante REQUIRED.
 * No atrapar errores ni llamar a LDAP/IA dentro de los callbacks de escritura. */
@Component
public class EjecutorTransaccional {
    private final TransactionTemplate escritura;
    private final TransactionTemplate reporte;

    public EjecutorTransaccional(PlatformTransactionManager gestor) {
        escritura = crear(gestor, TransactionDefinition.ISOLATION_READ_COMMITTED, false, "g27-escritura");
        reporte = crear(gestor, TransactionDefinition.ISOLATION_REPEATABLE_READ, true, "g27-reporte");
    }

    private static TransactionTemplate crear(PlatformTransactionManager gestor, int aislamiento,
                                             boolean soloLectura, String nombre) {
        var plantilla = new TransactionTemplate(Objects.requireNonNull(gestor));
        plantilla.setName(nombre);
        plantilla.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        plantilla.setIsolationLevel(aislamiento);
        plantilla.setReadOnly(soloLectura);
        return plantilla;
    }

    public <T> T escribir(Supplier<T> operacion) { return ejecutar(escritura, operacion, true); }
    public <T> T leerReporte(Supplier<T> operacion) { return ejecutar(reporte, operacion, false); }

    private <T> T ejecutar(TransactionTemplate plantilla, Supplier<T> operacion, boolean esEscritura) {
        Objects.requireNonNull(operacion);
        if (TransactionSynchronizationManager.isActualTransactionActive()
                || TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("La frontera del caso de uso no debe estar anidada en otra transacción");
        }
        // El catch está fuera de execute: captura errores durante SQL Y al confirmar.
        // Nunca devolver un resultado de éxito antes de que execute haya terminado.
        try {
            return plantilla.execute(status -> operacion.get());
        } catch (DataAccessException | TransactionException error) {
            throw TraductorPersistencia.traducir(error, esEscritura);
        }
    }
}
