package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.SolicitudGeneracionIA;

/**
 * Registra la solicitud y su estado. No realiza llamadas a proveedores de IA.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface SolicitudGeneracionIADAO {
    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(SolicitudGeneracionIA solicitud);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(SolicitudGeneracionIA solicitud);
}
