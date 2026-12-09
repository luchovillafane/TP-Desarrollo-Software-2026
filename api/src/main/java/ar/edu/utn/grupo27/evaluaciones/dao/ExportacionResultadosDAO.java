package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.ExportacionResultados;

/**
 * Registra la exportación; no crea archivos Excel o CSV.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface ExportacionResultadosDAO {
    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(ExportacionResultados exportacion);
}
