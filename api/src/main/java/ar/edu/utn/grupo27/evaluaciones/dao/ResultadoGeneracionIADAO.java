package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.ResultadoGeneracionIA;

/**
 * Persiste contenido y aceptación del resultado asociado a una solicitud. No genera contenido.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface ResultadoGeneracionIADAO {
    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(ResultadoGeneracionIA resultado);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(ResultadoGeneracionIA resultado);
}
