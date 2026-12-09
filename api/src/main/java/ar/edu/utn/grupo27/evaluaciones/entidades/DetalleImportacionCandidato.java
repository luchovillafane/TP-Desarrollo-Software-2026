package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class DetalleImportacionCandidato {
    private int idDetalle;
    private final int nroFila;
    private final ResultadoImportacion resultado;
    private final String observacion;
    private final ImportacionCandidatos importacion;
    private final Candidato candidato;

    public DetalleImportacionCandidato(int idDetalle, int nroFila, ResultadoImportacion resultado, String observacion, ImportacionCandidatos importacion, Candidato candidato) {
        this.idDetalle = Dominio.id(idDetalle);
        this.nroFila = Dominio.positivo(nroFila, "nroFila");
        this.resultado = Objects.requireNonNull(resultado, "resultado");
        this.observacion = Dominio.texto(observacion, 0, false, "observacion");
        this.importacion = Objects.requireNonNull(importacion, "importacion");
        this.candidato = candidato;
        if (resultado != ResultadoImportacion.RECHAZADO && candidato == null) throw new IllegalArgumentException("Falta candidato");
    }

    public void asignarId(int id) { if (idDetalle != 0) throw new IllegalStateException("Id ya asignado"); idDetalle = Dominio.positivo(id,"id"); }
    public int getIdDetalle() { return idDetalle; }
    public int getNroFila() { return nroFila; }
    public ResultadoImportacion getResultado() { return resultado; }
    public String getObservacion() { return observacion; }
    public ImportacionCandidatos getImportacion() { return importacion; }
    public Candidato getCandidato() { return candidato; }
}
