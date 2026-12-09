package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Cuestionario {
    private int idCuestionario;
    private final String claveAcceso;
    private final EstadoCuestionario estado;
    private final OffsetDateTime fechaGeneracion;
    private final OffsetDateTime fechaInicio;
    private final OffsetDateTime fechaFinalizacion;
    private final OffsetDateTime fechaCambioEstado;
    private final int maximoAccesos;
    private final int cantidadPreguntasPorBloque;
    private final ProcesoEvaluacion procesoEvaluacion;
    private final Candidato candidato;
    private List<BloqueCuestionario> bloques; // null significa no cargada por el DAO
    private List<ResultadoCompetencia> resultados; // null significa no cargada por el DAO
    private List<AccesoCuestionario> accesos; // null significa no cargada por el DAO

    public Cuestionario(int idCuestionario, String claveAcceso, EstadoCuestionario estado, OffsetDateTime fechaGeneracion, OffsetDateTime fechaInicio, OffsetDateTime fechaFinalizacion, OffsetDateTime fechaCambioEstado, int maximoAccesos, int cantidadPreguntasPorBloque, ProcesoEvaluacion procesoEvaluacion, Candidato candidato) {
        this.idCuestionario = Dominio.id(idCuestionario);
        this.claveAcceso = Dominio.texto(claveAcceso, 0, true, "claveAcceso");
        this.estado = Objects.requireNonNull(estado, "estado");
        this.fechaGeneracion = Objects.requireNonNull(fechaGeneracion, "fechaGeneracion");
        this.fechaInicio = fechaInicio;
        this.fechaFinalizacion = fechaFinalizacion;
        this.fechaCambioEstado = Objects.requireNonNull(fechaCambioEstado, "fechaCambioEstado");
        this.maximoAccesos = Dominio.positivo(maximoAccesos, "maximoAccesos");
        this.cantidadPreguntasPorBloque = Dominio.positivo(cantidadPreguntasPorBloque, "cantidadPreguntasPorBloque");
        this.procesoEvaluacion = Objects.requireNonNull(procesoEvaluacion, "procesoEvaluacion");
        this.candidato = Objects.requireNonNull(candidato, "candidato");
        Dominio.fechas(fechaGeneracion,fechaInicio); Dominio.fechas(fechaInicio,fechaFinalizacion); if (estado == EstadoCuestionario.COMPLETO && fechaFinalizacion == null) throw new IllegalArgumentException("Completo sin fecha final");
    }

    public void asignarId(int id) { if (idCuestionario != 0) throw new IllegalStateException("Id ya asignado"); idCuestionario = Dominio.positivo(id,"id"); }
    public int getIdCuestionario() { return idCuestionario; }
    public String getClaveAcceso() { return claveAcceso; }
    public EstadoCuestionario getEstado() { return estado; }
    public OffsetDateTime getFechaGeneracion() { return fechaGeneracion; }
    public OffsetDateTime getFechaInicio() { return fechaInicio; }
    public OffsetDateTime getFechaFinalizacion() { return fechaFinalizacion; }
    public OffsetDateTime getFechaCambioEstado() { return fechaCambioEstado; }
    public int getMaximoAccesos() { return maximoAccesos; }
    public int getCantidadPreguntasPorBloque() { return cantidadPreguntasPorBloque; }
    public ProcesoEvaluacion getProcesoEvaluacion() { return procesoEvaluacion; }
    public Candidato getCandidato() { return candidato; }
    public List<BloqueCuestionario> getBloques() { return Dominio.cargada(bloques, "bloques"); }
    public void cargarBloques(List<BloqueCuestionario> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getCuestionario(),idCuestionario,v.getCuestionario().getIdCuestionario())) throw new IllegalArgumentException("Relacion ajena: bloques");
        this.bloques = copia;
    }
    public List<ResultadoCompetencia> getResultados() { return Dominio.cargada(resultados, "resultados"); }
    public void cargarResultados(List<ResultadoCompetencia> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getCuestionario(),idCuestionario,v.getCuestionario().getIdCuestionario())) throw new IllegalArgumentException("Relacion ajena: resultados");
        this.resultados = copia;
    }
    public List<AccesoCuestionario> getAccesos() { return Dominio.cargada(accesos, "accesos"); }
    public void cargarAccesos(List<AccesoCuestionario> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getCuestionario(),idCuestionario,v.getCuestionario().getIdCuestionario())) throw new IllegalArgumentException("Relacion ajena: accesos");
        this.accesos = copia;
    }
    public int getCantidadAccesos() { return getAccesos().size(); }
    public OffsetDateTime getFechaUltimoAcceso() { return getAccesos().stream().map(AccesoCuestionario::getFechaHoraIngreso).max(Comparator.comparing(OffsetDateTime::toInstant)).orElse(null); }
}
