package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class RespuestaCandidato {
    private int idRespuesta;
    private final OffsetDateTime fechaHora;
    private final BigDecimal puntajeObtenido;
    private final PreguntaCuestionario preguntaCuestionario;
    private final ItemOpcionRespuesta item;

    public RespuestaCandidato(int idRespuesta, OffsetDateTime fechaHora, BigDecimal puntajeObtenido, PreguntaCuestionario preguntaCuestionario, ItemOpcionRespuesta item) {
        this.idRespuesta = Dominio.id(idRespuesta);
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora");
        this.puntajeObtenido = Dominio.puntaje(puntajeObtenido);
        this.preguntaCuestionario = Objects.requireNonNull(preguntaCuestionario, "preguntaCuestionario");
        this.item = Objects.requireNonNull(item, "item");
    }

    public void asignarId(int id) { if (idRespuesta != 0) throw new IllegalStateException("Id ya asignado"); idRespuesta = Dominio.positivo(id,"id"); }
    public int getIdRespuesta() { return idRespuesta; }
    public OffsetDateTime getFechaHora() { return fechaHora; }
    public BigDecimal getPuntajeObtenido() { return puntajeObtenido; }
    public PreguntaCuestionario getPreguntaCuestionario() { return preguntaCuestionario; }
    public ItemOpcionRespuesta getItem() { return item; }
}
