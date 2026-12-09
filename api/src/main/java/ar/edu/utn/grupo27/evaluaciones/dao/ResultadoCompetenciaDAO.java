package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Cuestionario;
import ar.edu.utn.grupo27.evaluaciones.entidades.ResultadoCompetencia;
import java.util.List;

/**
 * Recuperar los resultados persistidos, incluidos mínimos históricos; no recalcularlos desde respuestas. Mantener la referencia a la competencia y cargar factores cuando se requiera el agregado.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface ResultadoCompetenciaDAO {
    /** Recuperar los resultados almacenados para el cuestionario con sus puntajes requeridos y obtenidos; no completar ni filtrar resultados inconsistentes para ocultar errores. */
    List<ResultadoCompetencia> buscarPorCuestionario(Cuestionario cuestionario);

    /** Insertar la entidad y asignar su identificador generado. Participar en la transacción del llamador. */
    void guardar(ResultadoCompetencia resultado);

    /** Persistir los cambios de la entidad existente. Participar en la transacción del llamador. */
    void actualizar(ResultadoCompetencia resultado);
}
