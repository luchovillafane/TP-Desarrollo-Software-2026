package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class ItemRespuestaDTO {
    private int idItem;
    private String descripcion;
    private int ordenVisualizacion;

    public ItemRespuestaDTO() { }

    public ItemRespuestaDTO(int idItem,
            String descripcion,
            int ordenVisualizacion) {
        this.idItem = idItem;
        this.descripcion = descripcion;
        this.ordenVisualizacion = ordenVisualizacion;
    }

    public int getIdItem() { return idItem; }
    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getOrdenVisualizacion() { return ordenVisualizacion; }
    public void setOrdenVisualizacion(int ordenVisualizacion) {
        this.ordenVisualizacion = ordenVisualizacion;
    }

}
