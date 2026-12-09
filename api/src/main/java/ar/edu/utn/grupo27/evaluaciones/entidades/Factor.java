package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Factor {
    private int idFactor;
    private final String codigo;
    private final String nombre;
    private final String descripcion;
    private int nroOrden;
    private boolean eliminado;
    private final Competencia competencia;
    private List<Pregunta> preguntas; // null significa no cargada por el DAO

    public Factor(int idFactor, String codigo, String nombre, String descripcion, int nroOrden, boolean eliminado, Competencia competencia) {
        this.idFactor = Dominio.id(idFactor);
        this.codigo = Dominio.texto(codigo, 50, true, "codigo");
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.descripcion = Dominio.texto(descripcion, 0, false, "descripcion");
        this.nroOrden = Dominio.positivo(nroOrden, "nroOrden");
        this.eliminado = eliminado;
        this.competencia = Objects.requireNonNull(competencia, "competencia");
    }

    public void asignarId(int id) { if (idFactor != 0) throw new IllegalStateException("Id ya asignado"); idFactor = Dominio.positivo(id,"id"); }
    public int getIdFactor() { return idFactor; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public int getNroOrden() { return nroOrden; }
    public boolean isEliminado() { return eliminado; }
    public Competencia getCompetencia() { return competencia; }
    public List<Pregunta> getPreguntas() { return Dominio.cargada(preguntas, "preguntas"); }
    public void cargarPreguntas(List<Pregunta> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getFactor(),idFactor,v.getFactor().getIdFactor())) throw new IllegalArgumentException("Relacion ajena: preguntas");
        this.preguntas = copia;
    }
    public void eliminarLogicamente() { eliminado = true; }
    public boolean tieneMinimoPreguntas() { return !eliminado && getPreguntas().stream().filter(p -> !p.isEliminado()).count() >= 2; }
    public void cambiarOrden(int nuevoOrden) { nroOrden = Dominio.positivo(nuevoOrden, "orden"); }
}
