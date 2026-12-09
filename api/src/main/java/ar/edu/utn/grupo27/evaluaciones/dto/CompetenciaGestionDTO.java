package ar.edu.utn.grupo27.evaluaciones.dto;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoCompetencia;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class CompetenciaGestionDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private TipoCompetencia tipo;

    public CompetenciaGestionDTO() { }

    public CompetenciaGestionDTO(String codigo,
            String nombre,
            String descripcion,
            TipoCompetencia tipo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public TipoCompetencia getTipo() { return tipo; }
    public void setTipo(TipoCompetencia tipo) {
        this.tipo = tipo;
    }

}
