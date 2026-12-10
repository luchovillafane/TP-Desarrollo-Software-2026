package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.entidades.ModeloEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.entidades.PreguntaEvaluacion;
import java.util.List;

/** Strategy: selecciona dos preguntas por factor y determina su orden. */
public interface EstrategiaSeleccionPreguntas {
    List<PreguntaEvaluacion> seleccionarPreguntas(ModeloEvaluacion modelo);
}
