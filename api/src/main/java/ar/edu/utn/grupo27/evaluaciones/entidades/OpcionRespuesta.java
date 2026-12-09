package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class OpcionRespuesta {
    private int idOpcionRespuesta;
    private final String nombre;
    private final String descripcion;
    private boolean eliminado;
    private List<ItemOpcionRespuesta> items; // null significa no cargada por el DAO

    public OpcionRespuesta(int idOpcionRespuesta, String nombre, String descripcion, boolean eliminado) {
        this.idOpcionRespuesta = Dominio.id(idOpcionRespuesta);
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.descripcion = Dominio.texto(descripcion, 0, false, "descripcion");
        this.eliminado = eliminado;
    }

    public void asignarId(int id) { if (idOpcionRespuesta != 0) throw new IllegalStateException("Id ya asignado"); idOpcionRespuesta = Dominio.positivo(id,"id"); }
    public int getIdOpcionRespuesta() { return idOpcionRespuesta; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public boolean isEliminado() { return eliminado; }
    public List<ItemOpcionRespuesta> getItems() { return Dominio.cargada(items, "items"); }
    public void cargarItems(List<ItemOpcionRespuesta> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getOpcionRespuesta(),idOpcionRespuesta,v.getOpcionRespuesta().getIdOpcionRespuesta())) throw new IllegalArgumentException("Relacion ajena: items");
        this.items = copia;
    }
    public void eliminarLogicamente() { eliminado = true; }
    public List<ItemOpcionRespuesta> obtenerItems() { return getItems().stream().sorted(Comparator.comparingInt(ItemOpcionRespuesta::getOrdenVisualizacion)).toList(); }
    public boolean validarOrdenConsecutivo() { var items = obtenerItems(); if (items.size()<2) return false; for(int i=0;i<items.size();i++) if(items.get(i).getOrdenVisualizacion()!=i+1) return false; return true; }
}
