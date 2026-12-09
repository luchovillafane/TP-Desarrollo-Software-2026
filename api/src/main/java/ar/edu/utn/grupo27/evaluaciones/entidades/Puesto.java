package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public class Puesto {
    private int idPuesto;
    private final String codigo;
    private final String nombre;
    private final String descripcion;
    private boolean eliminado;
    private final Empresa empresa;
    private List<RequisitoCompetenciaPuesto> requisitos; // null significa no cargada por el DAO

    public Puesto(int idPuesto, String codigo, String nombre, String descripcion, boolean eliminado, Empresa empresa) {
        this.idPuesto = Dominio.id(idPuesto);
        this.codigo = Dominio.texto(codigo, 50, true, "codigo");
        this.nombre = Dominio.texto(nombre, 150, true, "nombre");
        this.descripcion = Dominio.texto(descripcion, 0, false, "descripcion");
        this.eliminado = eliminado;
        this.empresa = Objects.requireNonNull(empresa, "empresa");
    }

    public void asignarId(int id) { if (idPuesto != 0) throw new IllegalStateException("Id ya asignado"); idPuesto = Dominio.positivo(id,"id"); }
    public int getIdPuesto() { return idPuesto; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public boolean isEliminado() { return eliminado; }
    public Empresa getEmpresa() { return empresa; }
    public List<RequisitoCompetenciaPuesto> getRequisitos() { return Dominio.cargada(requisitos, "requisitos"); }
    public void cargarRequisitos(List<RequisitoCompetenciaPuesto> valores) {
        var copia = List.copyOf(valores);
        for (var v : copia) if (!Dominio.mismo(this,v.getPuesto(),idPuesto,v.getPuesto().getIdPuesto())) throw new IllegalArgumentException("Relacion ajena: requisitos");
        this.requisitos = copia;
    }
    public void eliminarLogicamente() { eliminado = true; }
    public List<RequisitoCompetenciaPuesto> obtenerRequisitosCompetencias() { return getRequisitos(); }
    public List<Competencia> obtenerCompetenciasNoEvaluables() { return getRequisitos().stream().map(RequisitoCompetenciaPuesto::getCompetencia).filter(c -> !c.tieneFactoresEvaluables()).toList(); }
    public void agregarCompetencia(Competencia competencia, BigDecimal puntajeMinimo) {
        var nuevos = new ArrayList<>(getRequisitos());
        if (nuevos.stream().anyMatch(r -> Dominio.mismo(r.getCompetencia(), competencia, r.getCompetencia().getIdCompetencia(), competencia.getIdCompetencia()))) throw new IllegalArgumentException("Competencia repetida");
        nuevos.add(new RequisitoCompetenciaPuesto(0, puntajeMinimo, this, competencia));
        cargarRequisitos(nuevos);
    }
    public void quitarCompetencia(Competencia competencia) { cargarRequisitos(getRequisitos().stream().filter(r -> !Dominio.mismo(r.getCompetencia(), competencia, r.getCompetencia().getIdCompetencia(), competencia.getIdCompetencia())).toList()); }
}
