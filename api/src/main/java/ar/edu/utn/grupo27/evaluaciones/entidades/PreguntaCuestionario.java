package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class PreguntaCuestionario {
    private int idPreguntaCuestionario;
    private final int ordenGlobal;
    private final int ordenEnBloque;
    private final BloqueCuestionario bloque;
    private final Pregunta pregunta;

    public PreguntaCuestionario(int idPreguntaCuestionario, int ordenGlobal, int ordenEnBloque, BloqueCuestionario bloque, Pregunta pregunta) {
        this.idPreguntaCuestionario = Dominio.id(idPreguntaCuestionario);
        this.ordenGlobal = Dominio.positivo(ordenGlobal, "ordenGlobal");
        this.ordenEnBloque = Dominio.positivo(ordenEnBloque, "ordenEnBloque");
        this.bloque = Objects.requireNonNull(bloque, "bloque");
        this.pregunta = Objects.requireNonNull(pregunta, "pregunta");
    }

    public void asignarId(int id) { if (idPreguntaCuestionario != 0) throw new IllegalStateException("Id ya asignado"); idPreguntaCuestionario = Dominio.positivo(id,"id"); }
    public int getIdPreguntaCuestionario() { return idPreguntaCuestionario; }
    public int getOrdenGlobal() { return ordenGlobal; }
    public int getOrdenEnBloque() { return ordenEnBloque; }
    public BloqueCuestionario getBloque() { return bloque; }
    public Pregunta getPregunta() { return pregunta; }
    private RespuestaCandidato respuesta;
    private boolean respuestaCargada;
    public void cargarRespuesta(RespuestaCandidato respuesta) {
        if (respuesta != null && !Dominio.mismo(this,respuesta.getPreguntaCuestionario(),getIdPreguntaCuestionario(),respuesta.getPreguntaCuestionario().getIdPreguntaCuestionario())) throw new IllegalArgumentException("Respuesta ajena");
        this.respuesta = respuesta; respuestaCargada = true;
    }
    public RespuestaCandidato getRespuesta() { if (!respuestaCargada) throw new IllegalStateException("Respuesta no cargada"); return respuesta; }
    public boolean isRespondida() { return getRespuesta() != null; }
}
