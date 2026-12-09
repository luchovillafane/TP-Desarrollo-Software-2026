package ar.edu.utn.grupo27.evaluaciones.entidades;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

public record ModeloEvaluacion(int idModeloEvaluacion, int idProcesoEvaluacion, OffsetDateTime fechaCreacion, String instrucciones, int tiempoMaximoCuestionario, int tiempoMaximoEstadoActivo, int maximoAccesos, int cantidadPreguntasPorBloque, List<CompetenciaEvaluacion> competencias) {
    public ModeloEvaluacion {
        Dominio.id(idModeloEvaluacion); Dominio.positivo(idProcesoEvaluacion,"proceso"); Objects.requireNonNull(fechaCreacion); Dominio.texto(instrucciones,0,true,"instrucciones");
        Dominio.positivo(tiempoMaximoCuestionario,"minutos"); Dominio.positivo(tiempoMaximoEstadoActivo,"días"); Dominio.positivo(maximoAccesos,"accesos"); Dominio.positivo(cantidadPreguntasPorBloque,"preguntasPorBloque"); competencias=List.copyOf(competencias);
        if(competencias.isEmpty() || competencias.stream().map(CompetenciaEvaluacion::idCompetencia).distinct().count()!=competencias.size()) throw new IllegalArgumentException("Competencias históricas inválidas");
    }
    public List<CompetenciaEvaluacion> obtenerCompetencias(){return competencias;}
}
