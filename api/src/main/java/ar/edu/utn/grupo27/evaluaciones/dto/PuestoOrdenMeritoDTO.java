package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class PuestoOrdenMeritoDTO {
    private int idPuesto;
    private String codigo;
    private String nombre;
    private String empresa;
    private int cantidadCandidatos;
    private int evaluacionesCompletas;

    public PuestoOrdenMeritoDTO() { }

    public PuestoOrdenMeritoDTO(int idPuesto,
            String codigo,
            String nombre,
            String empresa,
            int cantidadCandidatos,
            int evaluacionesCompletas) {
        this.idPuesto = idPuesto;
        this.codigo = codigo;
        this.nombre = nombre;
        this.empresa = empresa;
        this.cantidadCandidatos = cantidadCandidatos;
        this.evaluacionesCompletas = evaluacionesCompletas;
    }

    public int getIdPuesto() { return idPuesto; }
    public void setIdPuesto(int idPuesto) {
        this.idPuesto = idPuesto;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public int getCantidadCandidatos() { return cantidadCandidatos; }
    public void setCantidadCandidatos(int cantidadCandidatos) {
        this.cantidadCandidatos = cantidadCandidatos;
    }

    public int getEvaluacionesCompletas() { return evaluacionesCompletas; }
    public void setEvaluacionesCompletas(int evaluacionesCompletas) {
        this.evaluacionesCompletas = evaluacionesCompletas;
    }

}
