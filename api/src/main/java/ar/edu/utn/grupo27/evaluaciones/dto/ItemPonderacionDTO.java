package ar.edu.utn.grupo27.evaluaciones.dto;

import java.math.BigDecimal;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class ItemPonderacionDTO {
    private int idItem;
    private int ordenVisualizacion;
    private String descripcion;
    private BigDecimal ponderacion;

    public ItemPonderacionDTO() { }

    public ItemPonderacionDTO(int idItem,
            int ordenVisualizacion,
            String descripcion,
            BigDecimal ponderacion) {
        this.idItem = idItem;
        this.ordenVisualizacion = ordenVisualizacion;
        this.descripcion = descripcion;
        this.ponderacion = ponderacion;
    }

    public int getIdItem() { return idItem; }
    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

    public int getOrdenVisualizacion() { return ordenVisualizacion; }
    public void setOrdenVisualizacion(int ordenVisualizacion) {
        this.ordenVisualizacion = ordenVisualizacion;
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPonderacion() { return ponderacion; }
    public void setPonderacion(BigDecimal ponderacion) {
        this.ponderacion = ponderacion;
    }

}
