package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.ProcesoEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.entidades.Puesto;
import java.util.List;

/**
 * Recupera procesos por puesto; no limitar a un único estado sin autorización del caso de uso.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface ProcesoEvaluacionDAO {
    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<ProcesoEvaluacion> buscarPorPuesto(Puesto puesto);

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(ProcesoEvaluacion proceso);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(ProcesoEvaluacion proceso);
}
