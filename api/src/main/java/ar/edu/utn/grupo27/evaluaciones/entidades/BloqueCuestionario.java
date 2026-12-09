package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class BloqueCuestionario {
    private int idBloque;
    private final int numeroBloque;
    private final EstadoBloque estado;
    private final OffsetDateTime fechaApertura;
    private final OffsetDateTime fechaCierre;
    private final Cuestionario cuestionario;
    private List<PreguntaCuestionario> preguntas; // null significa no cargada por el DAO

    public BloqueCuestionario(int idBloque, int numeroBloque, EstadoBloque estado, OffsetDateTime fechaApertura, OffsetDateTime fechaCierre, Cuestionario cuestionario) {
        this.idBloque = Dominio.id(idBloque);
        this.numeroBloque = Dominio.positivo(numeroBloque, "numeroBloque");
        this.estado = Objects.requireNonNull(estado, "estado");
        this.fechaApertura = fechaApertura;
        this.fechaCierre = fechaCierre;
        this.cuestionario = Objects.requireNonNull(cuestionario, "cuestionario");
        Dominio.fechas(fechaApertura,fechaCierre);
    }

    public void asignarId(int id) { if (idBloque != 0) throw new IllegalStateException("Id ya asignado"); idBloque = Dominio.positivo(id,"id"); }
    public int getIdBloque() { return idBloque; }
    public int getNumeroBloque() { return numeroBloque; }
    public EstadoBloque getEstado() { return estado; }
    public OffsetDateTime getFechaApertura() { return fechaApertura; }
    public OffsetDateTime getFechaCierre() { return fechaCierre; }
    public Cuestionario getCuestionario() { return cuestionario; }
    public List<PreguntaCuestionario> getPreguntas() { return Dominio.cargada(preguntas, "preguntas"); }
    public void cargarPreguntas(List<PreguntaCuestionario> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getBloque(),idBloque,v.getBloque().getIdBloque())) throw new IllegalArgumentException("Relacion ajena: preguntas");
        this.preguntas = copia;
    }
    public boolean estaCerrado() { return estado == EstadoBloque.CERRADO; }
}
