package ar.edu.utn.grupo27.evaluaciones.dto;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCuestionario;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class CandidatoCuestionarioDTO {
    private String nroCandidato;
    private String apellido;
    private String nombre;
    private TipoDocumento tipoDocumento;
    private String nroDocumento;
    private String claveAcceso;
    private EstadoCuestionario estadoCuestionario;

    public CandidatoCuestionarioDTO() { }

    public CandidatoCuestionarioDTO(String nroCandidato,
            String apellido,
            String nombre,
            TipoDocumento tipoDocumento,
            String nroDocumento,
            String claveAcceso,
            EstadoCuestionario estadoCuestionario) {
        this.nroCandidato = nroCandidato;
        this.apellido = apellido;
        this.nombre = nombre;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.claveAcceso = claveAcceso;
        this.estadoCuestionario = estadoCuestionario;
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

    public String getClaveAcceso() { return claveAcceso; }
    public void setClaveAcceso(String claveAcceso) {
        this.claveAcceso = claveAcceso;
    }

    public EstadoCuestionario getEstadoCuestionario() { return estadoCuestionario; }
    public void setEstadoCuestionario(EstadoCuestionario estadoCuestionario) {
        this.estadoCuestionario = estadoCuestionario;
    }

}
