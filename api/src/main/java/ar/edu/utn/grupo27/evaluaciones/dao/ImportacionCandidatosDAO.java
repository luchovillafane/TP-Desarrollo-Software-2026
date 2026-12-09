package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.ImportacionCandidatos;

/**
 * Persiste la importación y sus detalles como una unidad transaccional.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface ImportacionCandidatosDAO {
    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(ImportacionCandidatos importacion);
}
