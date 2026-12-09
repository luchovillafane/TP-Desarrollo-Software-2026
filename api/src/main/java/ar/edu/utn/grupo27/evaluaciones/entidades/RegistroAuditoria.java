package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class RegistroAuditoria {
    private int idRegistroAuditoria;
    private final OffsetDateTime fechaHora;
    private final TipoAccionAuditoria accion;
    private final String entidadAfectada;
    private final int idEntidadAfectada;
    private final String descripcion;
    private final Consultor consultor;

    public RegistroAuditoria(int idRegistroAuditoria, OffsetDateTime fechaHora, TipoAccionAuditoria accion, String entidadAfectada, int idEntidadAfectada, String descripcion, Consultor consultor) {
        this.idRegistroAuditoria = Dominio.id(idRegistroAuditoria);
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora");
        this.accion = Objects.requireNonNull(accion, "accion");
        this.entidadAfectada = Dominio.texto(entidadAfectada, 100, true, "entidadAfectada");
        this.idEntidadAfectada = Dominio.positivo(idEntidadAfectada, "idEntidadAfectada");
        this.descripcion = Dominio.texto(descripcion, 0, false, "descripcion");
        this.consultor = Objects.requireNonNull(consultor, "consultor");
    }

    public void asignarId(int id) { if (idRegistroAuditoria != 0) throw new IllegalStateException("Id ya asignado"); idRegistroAuditoria = Dominio.positivo(id,"id"); }
    public int getIdRegistroAuditoria() { return idRegistroAuditoria; }
    public OffsetDateTime getFechaHora() { return fechaHora; }
    public TipoAccionAuditoria getAccion() { return accion; }
    public String getEntidadAfectada() { return entidadAfectada; }
    public int getIdEntidadAfectada() { return idEntidadAfectada; }
    public String getDescripcion() { return descripcion; }
    public Consultor getConsultor() { return consultor; }
}
