package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class ExportacionResultados {
    private int idExportacion;
    private final OffsetDateTime fechaHora;
    private final String nombreArchivo;
    private final String rutaDestino;
    private final Puesto puesto;

    public ExportacionResultados(int idExportacion, OffsetDateTime fechaHora, String nombreArchivo, String rutaDestino, Puesto puesto) {
        this.idExportacion = Dominio.id(idExportacion);
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora");
        this.nombreArchivo = Dominio.texto(nombreArchivo, 255, true, "nombreArchivo");
        this.rutaDestino = Dominio.texto(rutaDestino, 0, false, "rutaDestino");
        this.puesto = Objects.requireNonNull(puesto, "puesto");
    }

    public void asignarId(int id) { if (idExportacion != 0) throw new IllegalStateException("Id ya asignado"); idExportacion = Dominio.positivo(id,"id"); }
    public int getIdExportacion() { return idExportacion; }
    public OffsetDateTime getFechaHora() { return fechaHora; }
    public String getNombreArchivo() { return nombreArchivo; }
    public String getRutaDestino() { return rutaDestino; }
    public Puesto getPuesto() { return puesto; }
}
