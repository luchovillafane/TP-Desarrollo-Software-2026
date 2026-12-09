package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Candidato;
import ar.edu.utn.grupo27.evaluaciones.entidades.Cuestionario;
import ar.edu.utn.grupo27.evaluaciones.entidades.ProcesoEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.entidades.Puesto;
import java.util.List;

/**
 * Para CU028, devolver todos los estados, una fila por cuestionario, con candidato, proceso y accesos cargados. No consolidar por candidato ni recalcular puntajes.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface CuestionarioDAO {
    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Cuestionario buscarPorId(int idCuestionario);

    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Cuestionario buscarActivoOEnProcesoPorCandidato(Candidato candidato);

    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Cuestionario> buscarPorCandidato(Candidato candidato);

    /** Recuperar todos los cuestionarios del puesto, incluidos los no completos y los históricos. */
    List<Cuestionario> buscarPorPuesto(Puesto puesto);

    /** Recuperar cuestionarios de los procesos indicados, sin filtrar por estado. Lista de entrada vacía implica resultado vacío; deduplicar por ID de cuestionario. */
    List<Cuestionario> buscarPorProcesos(List<ProcesoEvaluacion> evaluaciones);

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Cuestionario cuestionario);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Cuestionario cuestionario);
}
