package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

/** Reporte en memoria; presentacion e impresion a cargo del caso de uso. */
public abstract class Reporte {
    private final int idReporte;
    private final TipoReporte tipo;
    private final OffsetDateTime fechaHoraEmision;
    private final String titulo;
    protected Reporte(int idReporte, TipoReporte tipo, OffsetDateTime fechaHoraEmision, String titulo) {
        this.idReporte = Dominio.id(idReporte); this.tipo=Objects.requireNonNull(tipo); this.fechaHoraEmision=Objects.requireNonNull(fechaHoraEmision); this.titulo=Dominio.texto(titulo,0,true,"titulo");
    }
    public int getIdReporte(){return idReporte;}
    public TipoReporte getTipo(){return tipo;}
    public OffsetDateTime getFechaHoraEmision(){return fechaHoraEmision;}
    public String getTitulo(){return titulo;}
}
