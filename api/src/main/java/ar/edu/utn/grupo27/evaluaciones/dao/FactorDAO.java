package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Competencia;
import ar.edu.utn.grupo27.evaluaciones.entidades.Factor;
import java.util.List;

/**
 * Las búsquedas del catálogo vigente excluyen bajas lógicas. Conservar la referencia a la competencia; no confundir códigos con nombres.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface FactorDAO {
    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Factor> buscar(String nombreCompetencia, String nombreFactor);

    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Factor> buscarPorCompetencia(Competencia competencia);

    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Factor buscarPorCodigo(String codigo);

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Factor factor);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Factor factor);

    /** Realizar baja lógica; no borrar físicamente ni romper referencias históricas. */
    void eliminar(Factor factor);
}
