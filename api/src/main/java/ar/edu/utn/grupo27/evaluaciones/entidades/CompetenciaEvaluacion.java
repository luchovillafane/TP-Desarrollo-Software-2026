package ar.edu.utn.grupo27.evaluaciones.entidades;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

public record CompetenciaEvaluacion(int idCompetenciaEvaluacion, int idCompetencia, String nombre, BigDecimal puntajeMinimo, List<FactorEvaluacion> factores) {
    public CompetenciaEvaluacion {
        Dominio.id(idCompetenciaEvaluacion); Dominio.positivo(idCompetencia,"competencia"); Dominio.texto(nombre,150,true,"nombre"); Dominio.puntaje(puntajeMinimo); factores=List.copyOf(factores);
        if(factores.isEmpty() || factores.stream().map(FactorEvaluacion::idFactor).distinct().count()!=factores.size()) throw new IllegalArgumentException("Factores históricos inválidos");
    }
    public List<FactorEvaluacion> obtenerFactores(){return factores;}
}
