package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class RequisitoCompetenciaPuesto {
    private int idRequisito;
    private final BigDecimal puntajeMinimo;
    private final Puesto puesto;
    private final Competencia competencia;

    public RequisitoCompetenciaPuesto(int idRequisito, BigDecimal puntajeMinimo, Puesto puesto, Competencia competencia) {
        this.idRequisito = Dominio.id(idRequisito);
        this.puntajeMinimo = Dominio.puntaje(puntajeMinimo);
        this.puesto = Objects.requireNonNull(puesto, "puesto");
        this.competencia = Objects.requireNonNull(competencia, "competencia");
    }

    public void asignarId(int id) { if (idRequisito != 0) throw new IllegalStateException("Id ya asignado"); idRequisito = Dominio.positivo(id,"id"); }
    public int getIdRequisito() { return idRequisito; }
    public BigDecimal getPuntajeMinimo() { return puntajeMinimo; }
    public Puesto getPuesto() { return puesto; }
    public Competencia getCompetencia() { return competencia; }
    public boolean validarPuntaje() { return Dominio.puntajeValido(puntajeMinimo); }
}
