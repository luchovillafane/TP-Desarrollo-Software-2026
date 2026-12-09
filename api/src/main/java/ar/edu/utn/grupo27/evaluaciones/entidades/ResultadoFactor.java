package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class ResultadoFactor {
    private int idResultadoFactor;
    private final BigDecimal puntajeObtenido;
    private final ResultadoCompetencia resultadoCompetencia;
    private final Factor factor;

    public ResultadoFactor(int idResultadoFactor, BigDecimal puntajeObtenido, ResultadoCompetencia resultadoCompetencia, Factor factor) {
        this.idResultadoFactor = Dominio.id(idResultadoFactor);
        this.puntajeObtenido = Dominio.puntaje(puntajeObtenido);
        this.resultadoCompetencia = Objects.requireNonNull(resultadoCompetencia, "resultadoCompetencia");
        this.factor = Objects.requireNonNull(factor, "factor");
    }

    public void asignarId(int id) { if (idResultadoFactor != 0) throw new IllegalStateException("Id ya asignado"); idResultadoFactor = Dominio.positivo(id,"id"); }
    public int getIdResultadoFactor() { return idResultadoFactor; }
    public BigDecimal getPuntajeObtenido() { return puntajeObtenido; }
    public ResultadoCompetencia getResultadoCompetencia() { return resultadoCompetencia; }
    public Factor getFactor() { return factor; }
}
