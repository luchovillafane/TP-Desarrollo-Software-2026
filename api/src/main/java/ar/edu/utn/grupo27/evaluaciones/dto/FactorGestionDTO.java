package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class FactorGestionDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private int nroOrden;
    private String competencia;

    public FactorGestionDTO() { }

    public FactorGestionDTO(String codigo,
            String nombre,
            String descripcion,
            int nroOrden,
            String competencia) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.nroOrden = nroOrden;
        this.competencia = competencia;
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

    public int getNroOrden() { return nroOrden; }
    public void setNroOrden(int nroOrden) {
        this.nroOrden = nroOrden;
    }

    public String getCompetencia() { return competencia; }
    public void setCompetencia(String competencia) {
        this.competencia = competencia;
    }

}
