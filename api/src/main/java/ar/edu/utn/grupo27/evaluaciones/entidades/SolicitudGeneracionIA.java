package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class SolicitudGeneracionIA {
    private int idSolicitud;
    private final OffsetDateTime fechaHora;
    private final String prompt;
    private final String tipoSolicitud;
    private String estado;

    public SolicitudGeneracionIA(int idSolicitud, OffsetDateTime fechaHora, String prompt, String tipoSolicitud, String estado) {
        this.idSolicitud = Dominio.id(idSolicitud);
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora");
        this.prompt = Dominio.texto(prompt, 0, true, "prompt");
        this.tipoSolicitud = Dominio.texto(tipoSolicitud, 50, true, "tipoSolicitud");
        this.estado = Dominio.texto(estado, 50, true, "estado");
    }

    public void asignarId(int id) { if (idSolicitud != 0) throw new IllegalStateException("Id ya asignado"); idSolicitud = Dominio.positivo(id,"id"); }
    public int getIdSolicitud() { return idSolicitud; }
    public OffsetDateTime getFechaHora() { return fechaHora; }
    public String getPrompt() { return prompt; }
    public String getTipoSolicitud() { return tipoSolicitud; }
    public String getEstado() { return estado; }
    public void cambiarEstado(String estado) { this.estado = Dominio.texto(estado,50,true,"estado"); }
}
