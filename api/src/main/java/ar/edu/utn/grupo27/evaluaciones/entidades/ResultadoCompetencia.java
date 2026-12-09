package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class ResultadoCompetencia {
    private int idResultadoCompetencia;
    private final BigDecimal puntajeRequerido;
    private final BigDecimal puntajeObtenido;
    private final Cuestionario cuestionario;
    private final Competencia competencia;
    private List<ResultadoFactor> resultadosFactores; // null significa no cargada por el DAO

    public ResultadoCompetencia(int idResultadoCompetencia, BigDecimal puntajeRequerido, BigDecimal puntajeObtenido, Cuestionario cuestionario, Competencia competencia) {
        this.idResultadoCompetencia = Dominio.id(idResultadoCompetencia);
        this.puntajeRequerido = Dominio.puntaje(puntajeRequerido);
        this.puntajeObtenido = Dominio.puntaje(puntajeObtenido);
        this.cuestionario = Objects.requireNonNull(cuestionario, "cuestionario");
        this.competencia = Objects.requireNonNull(competencia, "competencia");
    }

    public void asignarId(int id) { if (idResultadoCompetencia != 0) throw new IllegalStateException("Id ya asignado"); idResultadoCompetencia = Dominio.positivo(id,"id"); }
    public int getIdResultadoCompetencia() { return idResultadoCompetencia; }
    public BigDecimal getPuntajeRequerido() { return puntajeRequerido; }
    public BigDecimal getPuntajeObtenido() { return puntajeObtenido; }
    public Cuestionario getCuestionario() { return cuestionario; }
    public Competencia getCompetencia() { return competencia; }
    public List<ResultadoFactor> getResultadosFactores() { return Dominio.cargada(resultadosFactores, "resultadosFactores"); }
    public void cargarResultadosFactores(List<ResultadoFactor> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getResultadoCompetencia(),idResultadoCompetencia,v.getResultadoCompetencia().getIdResultadoCompetencia())) throw new IllegalArgumentException("Relacion ajena: resultadosFactores");
        this.resultadosFactores = copia;
    }
    public BigDecimal calcularDiferencia() { return puntajeObtenido.subtract(puntajeRequerido); }
    public boolean determinarAprobacion() { return puntajeObtenido.compareTo(puntajeRequerido) >= 0; }
    public BigDecimal getDiferencia() { return calcularDiferencia(); }
    public boolean isAprobado() { return determinarAprobacion(); }
}
