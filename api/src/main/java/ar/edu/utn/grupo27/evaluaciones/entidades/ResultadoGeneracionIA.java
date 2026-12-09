package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class ResultadoGeneracionIA {
    private int idResultado;
    private final String contenidoGenerado;
    private boolean aceptado;
    private final SolicitudGeneracionIA solicitud;

    public ResultadoGeneracionIA(int idResultado, String contenidoGenerado, boolean aceptado, SolicitudGeneracionIA solicitud) {
        this.idResultado = Dominio.id(idResultado);
        this.contenidoGenerado = Dominio.texto(contenidoGenerado, 0, true, "contenidoGenerado");
        this.aceptado = aceptado;
        this.solicitud = Objects.requireNonNull(solicitud, "solicitud");
    }

    public void asignarId(int id) { if (idResultado != 0) throw new IllegalStateException("Id ya asignado"); idResultado = Dominio.positivo(id,"id"); }
    public int getIdResultado() { return idResultado; }
    public String getContenidoGenerado() { return contenidoGenerado; }
    public boolean isAceptado() { return aceptado; }
    public SolicitudGeneracionIA getSolicitud() { return solicitud; }
    public void aceptar() { aceptado = true; }
    public void rechazar() { aceptado = false; }
}
