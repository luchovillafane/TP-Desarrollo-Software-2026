package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Sesion;

/**
 * Persiste el inicio y cierre de sesiones. La autenticación corresponde al servicio.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface SesionDAO {
    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Sesion sesion);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Sesion sesion);
}
