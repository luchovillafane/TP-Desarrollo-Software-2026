package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

/** Estructura de dominio; generacion grafica fuera del alcance actual. */
public class ReporteComparativo extends Reporte {
    private final String resultadoGeneral;
    private final Cuestionario cuestionario;
    private final List<ResultadoCompetencia> resultados;
    public ReporteComparativo(int id, OffsetDateTime fecha, String titulo, String resultadoGeneral, Cuestionario cuestionario, List<ResultadoCompetencia> resultados) {
        super(id,TipoReporte.COMPARATIVO,fecha,titulo); this.resultadoGeneral=resultadoGeneral; this.cuestionario=Objects.requireNonNull(cuestionario); this.resultados=List.copyOf(resultados);
    }
    public String getResultadoGeneral(){return resultadoGeneral;}
    public Cuestionario getCuestionario(){return cuestionario;}
    public List<ResultadoCompetencia> getResultados(){return resultados;}
}
