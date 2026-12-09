package ar.edu.utn.grupo27.evaluaciones.dao;
import ar.edu.utn.grupo27.evaluaciones.entidades.ModeloEvaluacion;
public interface ModeloEvaluacionDAO {
    /** Persiste y sella el agregado en la transacción del llamador. Los IDs generados se recuperan con buscarPorProceso. */
    void guardar(ModeloEvaluacion modelo);
    /** Devuelve null para procesos anteriores sin modelo histórico. */
    ModeloEvaluacion buscarPorProceso(int idProcesoEvaluacion);
}
