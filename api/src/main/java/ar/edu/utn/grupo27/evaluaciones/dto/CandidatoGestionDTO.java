package ar.edu.utn.grupo27.evaluaciones.dto;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.Genero;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import java.time.LocalDate;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class CandidatoGestionDTO {
    private String nroCandidato;
    private String apellido;
    private String nombre;
    private TipoDocumento tipoDocumento;
    private String nroDocumento;
    private LocalDate fechaNacimiento;
    private Genero genero;
    private String nacionalidad;
    private String email;
    private String escolaridad;

    public CandidatoGestionDTO() { }

    public CandidatoGestionDTO(String nroCandidato,
            String apellido,
            String nombre,
            TipoDocumento tipoDocumento,
            String nroDocumento,
            LocalDate fechaNacimiento,
            Genero genero,
            String nacionalidad,
            String email,
            String escolaridad) {
        this.nroCandidato = nroCandidato;
        this.apellido = apellido;
        this.nombre = nombre;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.fechaNacimiento = fechaNacimiento;
        this.genero = genero;
        this.nacionalidad = nacionalidad;
        this.email = email;
        this.escolaridad = escolaridad;
    }

    public String getNroCandidato() { return nroCandidato; }
    public void setNroCandidato(String nroCandidato) {
        this.nroCandidato = nroCandidato;
    }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNroDocumento() { return nroDocumento; }
    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Genero getGenero() { return genero; }
    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getEscolaridad() { return escolaridad; }
    public void setEscolaridad(String escolaridad) {
        this.escolaridad = escolaridad;
    }

}
