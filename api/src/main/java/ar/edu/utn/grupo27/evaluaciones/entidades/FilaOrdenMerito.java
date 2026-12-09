package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

/** Una fila por cuestionario; puntaje derivado de resultados persistidos. */
public final class FilaOrdenMerito {
    private Integer posicion;
    private final Candidato candidato;
    private final Cuestionario cuestionario;
    private final List<ResultadoCompetencia> resultados;
    private final EstadoCandidatoOrdenMerito estado;
    private final BigDecimal suma;
    public FilaOrdenMerito(Cuestionario cuestionario, List<ResultadoCompetencia> resultados) {
        this.cuestionario=Objects.requireNonNull(cuestionario); this.candidato=cuestionario.getCandidato(); this.resultados=List.copyOf(resultados);
        if(cuestionario.getEstado()!=EstadoCuestionario.COMPLETO) {
            if(!this.resultados.isEmpty()) throw new IllegalArgumentException("No incluir resultados de cuestionario no completo en reporte");
            estado=EstadoCandidatoOrdenMerito.SIN_COMPLETAR; suma=null;
        } else {
            if(this.resultados.isEmpty()) throw new IllegalArgumentException("Cuestionario completo sin resultados");
            Set<Integer> competencias = new HashSet<>();
            for(var r:this.resultados) {
                if(!Dominio.mismo(cuestionario,r.getCuestionario(),cuestionario.getIdCuestionario(),r.getCuestionario().getIdCuestionario()) || r.getCompetencia().getIdCompetencia()<=0 || !competencias.add(r.getCompetencia().getIdCompetencia())) throw new IllegalArgumentException("Resultado ajeno o duplicado");
            }
            estado=this.resultados.stream().allMatch(ResultadoCompetencia::determinarAprobacion)?EstadoCandidatoOrdenMerito.APROBADO:EstadoCandidatoOrdenMerito.NO_APROBADO;
            suma=this.resultados.stream().map(ResultadoCompetencia::getPuntajeObtenido).reduce(BigDecimal.ZERO,BigDecimal::add);
        }
    }
    public Integer getPosicion(){return posicion;}
    void posicionar(Integer valor){ if(valor!=null && (valor<=0 || estado!=EstadoCandidatoOrdenMerito.APROBADO)) throw new IllegalArgumentException("Posicion invalida"); posicion=valor; }
    public Candidato getCandidato(){return candidato;}
    public Cuestionario getCuestionario(){return cuestionario;}
    public List<ResultadoCompetencia> getResultados(){return resultados;}
    public String getApellidoNombre(){return candidato.obtenerNombreCompleto();}
    public String getDocumento(){return getTipoDocumento()+" "+getNroDocumento();}
    public TipoDocumento getTipoDocumento(){return candidato.getTipoDocumento();}
    public String getNroDocumento(){return candidato.getNroDocumento();}
    public BigDecimal getPuntajeTotal(){return suma==null?null:suma.divide(BigDecimal.valueOf(resultados.size()),MathContext.DECIMAL128);}
    int compararPuntaje(FilaOrdenMerito otra){return suma.multiply(BigDecimal.valueOf(otra.resultados.size())).compareTo(otra.suma.multiply(BigDecimal.valueOf(resultados.size())));}
    public EstadoCandidatoOrdenMerito getEstado(){return estado;}
    public EstadoCuestionario getEstadoCuestionario(){return cuestionario.getEstado();}
    public OffsetDateTime getFechaInicio(){return cuestionario.getFechaInicio();}
    public OffsetDateTime getFechaFinalizacion(){return cuestionario.getFechaFinalizacion();}
    public OffsetDateTime getUltimoAcceso(){return cuestionario.getFechaUltimoAcceso();}
    public int getCantidadAccesos(){return cuestionario.getCantidadAccesos();}
}
