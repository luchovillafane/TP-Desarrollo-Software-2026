package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Competencia {
    private int idCompetencia;
    private final String codigo;
    private final String nombre;
    private final String descripcion;
    private final TipoCompetencia tipo;
    private boolean eliminado;
    private List<Factor> factores; // null significa no cargada por el DAO

    public Competencia(int idCompetencia, String codigo, String nombre, String descripcion, TipoCompetencia tipo, boolean eliminado) {
        this.idCompetencia = Dominio.id(idCompetencia);
        this.codigo = Dominio.texto(codigo, 50, true, "codigo");
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.descripcion = Dominio.texto(descripcion, 0, false, "descripcion");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.eliminado = eliminado;
    }

    public void asignarId(int id) { if (idCompetencia != 0) throw new IllegalStateException("Id ya asignado"); idCompetencia = Dominio.positivo(id,"id"); }
    public int getIdCompetencia() { return idCompetencia; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public TipoCompetencia getTipo() { return tipo; }
    public boolean isEliminado() { return eliminado; }
    public List<Factor> getFactores() { return Dominio.cargada(factores, "factores"); }
    public void cargarFactores(List<Factor> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getCompetencia(),idCompetencia,v.getCompetencia().getIdCompetencia())) throw new IllegalArgumentException("Relacion ajena: factores");
        this.factores = copia;
    }
    public void eliminarLogicamente() { eliminado = true; }
    public boolean tieneFactoresEvaluables() { if (eliminado) return false; var vigentes = getFactores().stream().filter(f -> !f.isEliminado()).toList(); return vigentes.stream().anyMatch(Factor::tieneMinimoPreguntas); }
}
