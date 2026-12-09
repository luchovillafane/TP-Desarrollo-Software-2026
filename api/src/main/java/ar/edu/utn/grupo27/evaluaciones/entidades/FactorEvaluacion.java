package ar.edu.utn.grupo27.evaluaciones.entidades;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

public record FactorEvaluacion(int idFactorEvaluacion, int idFactor, String nombre, List<PreguntaEvaluacion> preguntas) {
    public FactorEvaluacion {
        Dominio.id(idFactorEvaluacion); Dominio.positivo(idFactor,"factor"); Dominio.texto(nombre,150,true,"nombre"); preguntas=List.copyOf(preguntas);
        if(preguntas.size()<2 || preguntas.stream().map(PreguntaEvaluacion::idPregunta).distinct().count()!=preguntas.size()) throw new IllegalArgumentException("Se requieren al menos dos preguntas distintas");
    }
    public List<PreguntaEvaluacion> obtenerPreguntas(){return preguntas;}
}
