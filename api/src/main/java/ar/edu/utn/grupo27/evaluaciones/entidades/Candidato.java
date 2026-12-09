package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Candidato {
    private int idCandidato;
    private final String nroCandidato;
    private final String apellido;
    private final String nombre;
    private final TipoDocumento tipoDocumento;
    private final String nroDocumento;
    private final LocalDate fechaNacimiento;
    private final Genero genero;
    private final String nacionalidad;
    private final String email;
    private final String escolaridad;
    private boolean eliminado;

    public Candidato(int idCandidato, String nroCandidato, String apellido, String nombre, TipoDocumento tipoDocumento, String nroDocumento, LocalDate fechaNacimiento, Genero genero, String nacionalidad, String email, String escolaridad, boolean eliminado) {
        this.idCandidato = Dominio.id(idCandidato);
        this.nroCandidato = Dominio.texto(nroCandidato, 50, true, "nroCandidato");
        this.apellido = Dominio.texto(apellido, 100, true, "apellido");
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.tipoDocumento = Objects.requireNonNull(tipoDocumento, "tipoDocumento");
        this.nroDocumento = Dominio.texto(nroDocumento, 32, true, "nroDocumento");
        this.fechaNacimiento = fechaNacimiento;
        this.genero = genero;
        this.nacionalidad = Dominio.texto(nacionalidad, 100, false, "nacionalidad");
        this.email = Dominio.texto(email, 254, false, "email");
        this.escolaridad = Dominio.texto(escolaridad, 100, false, "escolaridad");
        this.eliminado = eliminado;
    }

    public void asignarId(int id) { if (idCandidato != 0) throw new IllegalStateException("Id ya asignado"); idCandidato = Dominio.positivo(id,"id"); }
    public int getIdCandidato() { return idCandidato; }
    public String getNroCandidato() { return nroCandidato; }
    public String getApellido() { return apellido; }
    public String getNombre() { return nombre; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public String getNroDocumento() { return nroDocumento; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public Genero getGenero() { return genero; }
    public String getNacionalidad() { return nacionalidad; }
    public String getEmail() { return email; }
    public String getEscolaridad() { return escolaridad; }
    public boolean isEliminado() { return eliminado; }
    public void eliminarLogicamente() { eliminado = true; }
    public String obtenerNombreCompleto() { return apellido + ", " + nombre; }
}
