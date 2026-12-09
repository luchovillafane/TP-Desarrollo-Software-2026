package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Consultor;

/**
 * Recupera el perfil local; no verifica contraseñas LDAP. Buscar por usuario devuelve también perfiles inactivos para que el servicio pueda comprobar su estado.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface ConsultorDAO {
    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Consultor buscarPorUsuario(String usuario);

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Consultor consultor);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Consultor consultor);
}
