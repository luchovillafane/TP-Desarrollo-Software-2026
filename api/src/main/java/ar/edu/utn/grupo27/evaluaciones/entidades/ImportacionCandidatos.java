package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class ImportacionCandidatos {
    private int idImportacion;
    private final OffsetDateTime fechaHora;
    private final String nombreArchivo;
    private List<DetalleImportacionCandidato> detalles; // null significa no cargada por el DAO

    public ImportacionCandidatos(int idImportacion, OffsetDateTime fechaHora, String nombreArchivo) {
        this.idImportacion = Dominio.id(idImportacion);
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora");
        this.nombreArchivo = Dominio.texto(nombreArchivo, 255, true, "nombreArchivo");
    }

    public void asignarId(int id) { if (idImportacion != 0) throw new IllegalStateException("Id ya asignado"); idImportacion = Dominio.positivo(id,"id"); }
    public int getIdImportacion() { return idImportacion; }
    public OffsetDateTime getFechaHora() { return fechaHora; }
    public String getNombreArchivo() { return nombreArchivo; }
    public List<DetalleImportacionCandidato> getDetalles() { return Dominio.cargada(detalles, "detalles"); }
    public void cargarDetalles(List<DetalleImportacionCandidato> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getImportacion(),idImportacion,v.getImportacion().getIdImportacion())) throw new IllegalArgumentException("Relacion ajena: detalles");
        this.detalles = copia;
    }
    public int getCantidadCreados() { return Math.toIntExact(getDetalles().stream().filter(d -> d.getResultado() == ResultadoImportacion.CREADO).count()); }
    public int getCantidadActualizados() { return Math.toIntExact(getDetalles().stream().filter(d -> d.getResultado() == ResultadoImportacion.ACTUALIZADO).count()); }
    public int getCantidadEliminados() { return Math.toIntExact(getDetalles().stream().filter(d -> d.getResultado() == ResultadoImportacion.ELIMINADO).count()); }
    public int getCantidadRechazados() { return Math.toIntExact(getDetalles().stream().filter(d -> d.getResultado() == ResultadoImportacion.RECHAZADO).count()); }
}
