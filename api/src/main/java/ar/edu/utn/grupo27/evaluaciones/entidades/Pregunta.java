package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Pregunta {
    private int idPregunta;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private boolean eliminado;
    private final Factor factor;
    private OpcionRespuesta opcionRespuesta;
    private List<PonderacionPreguntaOpcion> ponderaciones; // null significa no cargada por el DAO

    public Pregunta(int idPregunta, String nombre, String enunciado, String descripcion, boolean eliminado, Factor factor, OpcionRespuesta opcionRespuesta) {
        this.idPregunta = Dominio.id(idPregunta);
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.enunciado = Dominio.texto(enunciado, 2000, true, "enunciado");
        this.descripcion = Dominio.texto(descripcion, 2000, false, "descripcion");
        this.eliminado = eliminado;
        this.factor = Objects.requireNonNull(factor, "factor");
        this.opcionRespuesta = Objects.requireNonNull(opcionRespuesta, "opcionRespuesta");
    }

    public void asignarId(int id) { if (idPregunta != 0) throw new IllegalStateException("Id ya asignado"); idPregunta = Dominio.positivo(id,"id"); }
    public int getIdPregunta() { return idPregunta; }
    public String getNombre() { return nombre; }
    public String getEnunciado() { return enunciado; }
    public String getDescripcion() { return descripcion; }
    public boolean isEliminado() { return eliminado; }
    public Factor getFactor() { return factor; }
    public OpcionRespuesta getOpcionRespuesta() { return opcionRespuesta; }
    public List<PonderacionPreguntaOpcion> getPonderaciones() { return Dominio.cargada(ponderaciones, "ponderaciones"); }
    public void cargarPonderaciones(List<PonderacionPreguntaOpcion> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getPregunta(),idPregunta,v.getPregunta().getIdPregunta())) throw new IllegalArgumentException("Relacion ajena: ponderaciones");
        this.ponderaciones = copia;
    }
    public void eliminarLogicamente() { eliminado = true; }
    public Pregunta(String nombre, String enunciado, String descripcion, Factor factor, OpcionRespuesta opcionRespuesta) {
        this(0, nombre, enunciado, descripcion, false, factor, opcionRespuesta);
        ponderaciones = List.of();
    }
    public void modificarDatos(String nombre, String enunciado, String descripcion) {
        String n = Dominio.texto(nombre, 150, true, "nombre");
        String e = Dominio.texto(enunciado, 2000, true, "enunciado");
        String d = Dominio.texto(descripcion, 2000, false, "descripcion");
        this.nombre = n; this.enunciado = e; this.descripcion = d;
    }
    public void cambiarOpcionRespuesta(OpcionRespuesta opcionRespuesta) {
        Objects.requireNonNull(opcionRespuesta);
        if (!Dominio.mismo(this.opcionRespuesta, opcionRespuesta, this.opcionRespuesta.getIdOpcionRespuesta(), opcionRespuesta.getIdOpcionRespuesta())) limpiarPonderaciones();
        this.opcionRespuesta = opcionRespuesta;
    }
    public void limpiarPonderaciones() { ponderaciones = List.of(); }
    public void agregarPonderacion(ItemOpcionRespuesta item, BigDecimal ponderacion) {
        Objects.requireNonNull(item);
        var pesos = new ArrayList<>(getPonderaciones());
        if (!opcionRespuesta.obtenerItems().stream().anyMatch(i -> mismoItem(i, item)) || !Dominio.mismo(opcionRespuesta, item.getOpcionRespuesta(), opcionRespuesta.getIdOpcionRespuesta(), item.getOpcionRespuesta().getIdOpcionRespuesta())) throw new IllegalArgumentException("Item de otra opcion");
        if (pesos.stream().anyMatch(p -> mismoItem(p.getItem(), item))) throw new IllegalArgumentException("Item repetido");
        pesos.add(new PonderacionPreguntaOpcion(0, ponderacion, this, item));
        cargarPonderaciones(pesos);
    }
    private static boolean mismoItem(ItemOpcionRespuesta a, ItemOpcionRespuesta b) { return Dominio.mismo(a,b,a.getIdItem(),b.getIdItem()); }
    public boolean validarPonderaciones() {
        var items = opcionRespuesta.obtenerItems(); var pesos = getPonderaciones();
        if (items.size() < 2 || items.size() != pesos.size()) return false;
        for (var p : pesos) if (items.stream().filter(i -> mismoItem(i, p.getItem())).count() != 1) return false;
        for (var item : items) if (pesos.stream().filter(p -> mismoItem(p.getItem(), item) && Dominio.mismo(opcionRespuesta, p.getItem().getOpcionRespuesta(), opcionRespuesta.getIdOpcionRespuesta(), p.getItem().getOpcionRespuesta().getIdOpcionRespuesta())).count() != 1) return false;
        return pesos.stream().allMatch(PonderacionPreguntaOpcion::validarRango) && pesos.stream().map(PonderacionPreguntaOpcion::getPonderacion).reduce(BigDecimal.ZERO,BigDecimal::add).compareTo(BigDecimal.TEN)==0;
    }
}
