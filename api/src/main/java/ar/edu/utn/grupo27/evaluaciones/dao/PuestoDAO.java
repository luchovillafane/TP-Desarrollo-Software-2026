package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Puesto;
import java.util.List;

/**
 * En búsquedas de gestión, excluir bajas lógicas. Cargar empresa y requisitos de competencias para el CU028; conservar referencias históricas.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface PuestoDAO {
    /** Buscar puestos vigentes aplicando los criterios informados por contiene y AND. El gestor valida los criterios. */
    List<Puesto> buscar(String codigo, String nombre, String empresa);

    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Puesto buscarPorCodigo(String codigo);

    /** Recuperar el puesto vigente, empresa y requisitos de competencias. Devuelve null si no se encuentra. */
    Puesto buscarPorId(int idPuesto);

    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Puesto> listarActivos();

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Puesto puesto);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Puesto puesto);

    /** Realizar baja lógica; no borrar físicamente ni romper referencias históricas. */
    void eliminar(Puesto puesto);
}
