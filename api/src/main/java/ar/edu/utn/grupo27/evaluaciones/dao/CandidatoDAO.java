package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Candidato;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import java.util.List;

/**
 * Las búsquedas de gestión excluyen bajas lógicas; la búsqueda exacta por documento o número puede recuperar bajas para comprobar identidad y unicidad. No exponer claves de acceso.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface CandidatoDAO {
    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Candidato> buscar(String apellido, String nombre, String nroCandidato);

    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Candidato buscarPorNroCandidato(String nroCandidato);

    /** Devolver la entidad encontrada o null cuando no exista; no confundir errores de persistencia con ausencia. */
    Candidato buscarPorDocumento(TipoDocumento tipoDoc, String nroDoc);

    /** Devolver una lista no nula; vacía si no existen coincidencias. */
    List<Candidato> listarActivos();

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(Candidato candidato);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(Candidato candidato);

    /** Realizar baja lógica; no borrar físicamente ni romper referencias históricas. */
    void eliminar(Candidato candidato);
}
