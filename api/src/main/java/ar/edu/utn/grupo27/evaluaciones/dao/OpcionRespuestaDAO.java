package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.OpcionRespuesta;
import java.util.List;

/**
 * Las consultas del catálogo vigente excluyen bajas lógicas. Cargar los ítems ordenados por orden de visualización al recuperar una opción por ID.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface OpcionRespuestaDAO {
    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<OpcionRespuesta> buscarPorNombre(String nombre);

    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    OpcionRespuesta buscarPorId(int idOpcionRespuesta);

    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<OpcionRespuesta> listarActivas();

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(OpcionRespuesta opcion);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(OpcionRespuesta opcion);

    /** Realizar baja lógica; no borrar físicamente ni romper referencias históricas. */
    void eliminar(OpcionRespuesta opcion);
}
