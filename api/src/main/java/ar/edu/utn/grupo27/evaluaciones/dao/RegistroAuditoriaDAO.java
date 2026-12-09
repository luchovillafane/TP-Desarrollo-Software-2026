package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.RegistroAuditoria;

/**
 * Persiste el registro de auditoría. Participa de la misma transacción que la operación de negocio que se audita.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface RegistroAuditoriaDAO {
    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(RegistroAuditoria registro);
}
