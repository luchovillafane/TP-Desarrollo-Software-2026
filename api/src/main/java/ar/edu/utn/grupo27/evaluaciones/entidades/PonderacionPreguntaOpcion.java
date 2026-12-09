package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class PonderacionPreguntaOpcion {
    private int idPonderacion;
    private final BigDecimal ponderacion;
    private final Pregunta pregunta;
    private final ItemOpcionRespuesta item;

    public PonderacionPreguntaOpcion(int idPonderacion, BigDecimal ponderacion, Pregunta pregunta, ItemOpcionRespuesta item) {
        this.idPonderacion = Dominio.id(idPonderacion);
        this.ponderacion = Dominio.puntaje(ponderacion);
        this.pregunta = Objects.requireNonNull(pregunta, "pregunta");
        this.item = Objects.requireNonNull(item, "item");
    }

    public void asignarId(int id) { if (idPonderacion != 0) throw new IllegalStateException("Id ya asignado"); idPonderacion = Dominio.positivo(id,"id"); }
    public int getIdPonderacion() { return idPonderacion; }
    public BigDecimal getPonderacion() { return ponderacion; }
    public Pregunta getPregunta() { return pregunta; }
    public ItemOpcionRespuesta getItem() { return item; }
    public boolean validarRango() { return Dominio.puntajeValido(ponderacion); }
}
