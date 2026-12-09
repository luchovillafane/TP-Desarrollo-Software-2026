package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Empresa;
import java.util.List;

/**
 * Si buscarPorNombre encuentra más de una coincidencia exacta, informar inconsistencia; no elegir una fila arbitrariamente.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface EmpresaDAO {
    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Empresa buscarPorNombre(String nombre);

    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Empresa> listar();

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Empresa empresa);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Empresa empresa);
}
