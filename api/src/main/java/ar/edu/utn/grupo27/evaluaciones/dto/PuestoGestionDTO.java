package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class PuestoGestionDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private String empresa;

    public PuestoGestionDTO() { }

    public PuestoGestionDTO(String codigo,
            String nombre,
            String descripcion,
            String empresa) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.empresa = empresa;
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

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

}
