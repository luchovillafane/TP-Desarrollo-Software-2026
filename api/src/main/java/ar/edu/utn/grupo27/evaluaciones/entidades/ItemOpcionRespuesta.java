package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class ItemOpcionRespuesta {
    private int idItem;
    private int ordenVisualizacion;
    private String descripcion;
    private final OpcionRespuesta opcionRespuesta;

    public ItemOpcionRespuesta(int idItem, int ordenVisualizacion, String descripcion, OpcionRespuesta opcionRespuesta) {
        this.idItem = Dominio.id(idItem);
        this.ordenVisualizacion = Dominio.positivo(ordenVisualizacion, "ordenVisualizacion");
        this.descripcion = Dominio.texto(descripcion, 0, true, "descripcion");
        this.opcionRespuesta = Objects.requireNonNull(opcionRespuesta, "opcionRespuesta");
    }

    public void asignarId(int id) { if (idItem != 0) throw new IllegalStateException("Id ya asignado"); idItem = Dominio.positivo(id,"id"); }
    public int getIdItem() { return idItem; }
    public int getOrdenVisualizacion() { return ordenVisualizacion; }
    public String getDescripcion() { return descripcion; }
    public OpcionRespuesta getOpcionRespuesta() { return opcionRespuesta; }
    public void modificarDescripcion(String descripcion) { this.descripcion = Dominio.texto(descripcion, 0, true, "descripcion"); }
    public void modificarOrden(int orden) { ordenVisualizacion = Dominio.positivo(orden, "orden"); }
}
