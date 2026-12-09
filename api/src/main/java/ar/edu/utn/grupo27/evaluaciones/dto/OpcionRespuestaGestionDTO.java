package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class OpcionRespuestaGestionDTO {
    private int idOpcionRespuesta;
    private String nombre;
    private String descripcion;

    public OpcionRespuestaGestionDTO() { }

    public OpcionRespuestaGestionDTO(int idOpcionRespuesta,
            String nombre,
            String descripcion) {
        this.idOpcionRespuesta = idOpcionRespuesta;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getIdOpcionRespuesta() { return idOpcionRespuesta; }
    public void setIdOpcionRespuesta(int idOpcionRespuesta) {
        this.idOpcionRespuesta = idOpcionRespuesta;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

}
