package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Competencia;
import java.util.List;

/**
 * Las búsquedas del catálogo vigente excluyen bajas lógicas. Las referencias históricas se reconstruyen sin ese filtro cuando otro DAO las necesita.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface CompetenciaDAO {
    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Competencia> buscarPorNombre(String nombre);

    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Competencia buscarPorCodigo(String codigo);

    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Competencia> listarActivas();

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Competencia competencia);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Competencia competencia);

    /** Realizar baja lógica; no borrar físicamente ni romper referencias históricas. */
    void eliminar(Competencia competencia);
}
