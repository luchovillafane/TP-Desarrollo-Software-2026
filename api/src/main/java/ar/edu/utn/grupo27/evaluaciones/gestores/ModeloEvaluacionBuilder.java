package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.entidades.CompetenciaEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.entidades.ModeloEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioConfiguracion.Parametros;
import java.time.OffsetDateTime;
import java.util.*;

/** Builder por evaluación: reúne configuración y competencias históricas antes de construir el modelo. */
public final class ModeloEvaluacionBuilder {
    private final int proceso;
    private final OffsetDateTime fecha;
    private Parametros configuracion;
    private final List<CompetenciaEvaluacion> competencias = new ArrayList<>();
    public ModeloEvaluacionBuilder(int proceso, OffsetDateTime fecha) {
        this.proceso = proceso; this.fecha = Objects.requireNonNull(fecha);
    }
    public ModeloEvaluacionBuilder configurar(Parametros parametros) {
        this.configuracion = Objects.requireNonNull(parametros); return this;
    }
    public ModeloEvaluacionBuilder agregarCompetencia(CompetenciaEvaluacion competencia) {
        competencias.add(Objects.requireNonNull(competencia)); return this;
    }
    public ModeloEvaluacionBuilder agregarCompetencias(List<CompetenciaEvaluacion> valores) {
        valores.forEach(this::agregarCompetencia); return this;
    }
    public ModeloEvaluacion construir() {
        if (configuracion == null) throw new IllegalStateException("Falta la configuración del modelo");
        return new ModeloEvaluacion(0, proceso, fecha, configuracion.instrucciones(), configuracion.minutos(),
            configuracion.dias(), configuracion.accesos(), configuracion.preguntas(), competencias);
    }
}
