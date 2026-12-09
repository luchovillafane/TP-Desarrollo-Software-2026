package ar.edu.utn.grupo27.evaluaciones.entidades;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.*;
import java.time.*;
import java.util.*;

public final class OrdenMerito extends Reporte {
    private final Puesto puesto;
    private List<FilaOrdenMerito> filas;
    public OrdenMerito(Puesto puesto, OffsetDateTime fecha, String titulo, List<FilaOrdenMerito> filas) {
        this(puesto,fecha,titulo,filas,Map.of());
    }
    /** Modelos sellados por proceso; ausencia corresponde a los registros heredados. */
    public OrdenMerito(Puesto puesto, OffsetDateTime fecha, String titulo, List<FilaOrdenMerito> filas,
                      Map<Integer,ModeloEvaluacion> modelos) {
        super(0,TipoReporte.ORDEN_MERITO,fecha,titulo); this.puesto=Objects.requireNonNull(puesto); this.filas=List.copyOf(filas);
        Objects.requireNonNull(modelos);
        Set<Integer> ids=new HashSet<>();
        for(var f:this.filas){
            var q=f.getCuestionario(); var proceso=q.getProcesoEvaluacion(); var p=proceso.getPuesto();
            if(q.getIdCuestionario()<=0 || !ids.add(q.getIdCuestionario()) || !Dominio.mismo(puesto,p,puesto.getIdPuesto(),p.getIdPuesto())) throw new IllegalArgumentException("Cuestionario duplicado o de otro puesto");
            var modelo=modelos.get(proceso.getIdProcesoEvaluacion());
            if(modelo!=null&&(modelo.idModeloEvaluacion()<=0||modelo.idProcesoEvaluacion()!=proceso.getIdProcesoEvaluacion())) throw new IllegalArgumentException("Modelo ajeno o sin identidad");
            // En registros heredados se conserva la política estricta anterior; no inventar historia.
            Map<Integer,BigDecimal> requeridos=new HashMap<>();
            Map<Integer,CompetenciaEvaluacion> historicas=new HashMap<>();
            if(modelo==null){
                for(var r:puesto.obtenerRequisitosCompetencias()){
                    int id=r.getCompetencia().getIdCompetencia();
                    if(id<=0||requeridos.putIfAbsent(id,r.getPuntajeMinimo())!=null)throw new IllegalArgumentException("Requisito duplicado o sin identidad");
                }
            }else{
                for(var c:modelo.competencias()){
                    requeridos.put(c.idCompetencia(),c.puntajeMinimo());historicas.put(c.idCompetencia(),c);
                }
            }
            if(requeridos.isEmpty())throw new IllegalArgumentException("Puesto sin requisitos");
            if(q.getEstado()==EstadoCuestionario.COMPLETO){
                if(f.getResultados().size()!=requeridos.size())throw new IllegalArgumentException("Conjunto de competencias inconsistente");
                for(var resultado:f.getResultados()){
                    int cid=resultado.getCompetencia().getIdCompetencia();var minimo=requeridos.get(cid);
                    if(minimo==null||minimo.compareTo(resultado.getPuntajeRequerido())!=0)throw new IllegalArgumentException("Mínimo registrado inconsistente");
                    if(modelo!=null)validarFactores(resultado,historicas.get(cid));
                }
            }
        }
        // Mantener la validación anterior también para reportes heredados vacíos.
        if(this.filas.isEmpty()&&modelos.isEmpty()&&puesto.obtenerRequisitosCompetencias().isEmpty())throw new IllegalArgumentException("Puesto sin requisitos");
    }
    private static void validarFactores(ResultadoCompetencia resultado,CompetenciaEvaluacion competencia){
        var esperados=new HashSet<>(competencia.factores().stream().map(FactorEvaluacion::idFactor).toList());
        var factores=resultado.getResultadosFactores();
        for(var f:factores)if(!esperados.remove(f.getFactor().getIdFactor()))throw new IllegalArgumentException("Factor ajeno o duplicado");
        if(!esperados.isEmpty())throw new IllegalArgumentException("Resultados por factor incompletos");
        // Cada factor se redondea a 4 decimales al persistir, pero la competencia usa
        // factores exactos. Una diferencia de 0.0001 puede ser legítima por ese doble redondeo.
        var promedio=factores.stream().map(ResultadoFactor::getPuntajeObtenido).reduce(BigDecimal.ZERO,BigDecimal::add)
            .divide(BigDecimal.valueOf(factores.size()),4,RoundingMode.HALF_UP);
        if(promedio.subtract(resultado.getPuntajeObtenido()).abs().compareTo(new BigDecimal("0.0001"))>0)
            throw new IllegalArgumentException("Puntaje de competencia inconsistente con factores");
    }
    public Puesto getPuesto(){return puesto;}
    public List<FilaOrdenMerito> getFilas(){return filas;}
    public List<FilaOrdenMerito> getAprobados(){return grupo(EstadoCandidatoOrdenMerito.APROBADO);}
    public List<FilaOrdenMerito> getNoAprobados(){return grupo(EstadoCandidatoOrdenMerito.NO_APROBADO);}
    public List<FilaOrdenMerito> getSinCompletar(){return grupo(EstadoCandidatoOrdenMerito.SIN_COMPLETAR);}
    private List<FilaOrdenMerito> grupo(EstadoCandidatoOrdenMerito estado){return filas.stream().filter(f->f.getEstado()==estado).toList();}
    public int getCantidadAprobados(){return getAprobados().size();}
    public int getCantidadNoAprobados(){return getNoAprobados().size();}
    public int getCantidadSinCompletar(){return getSinCompletar().size();}
    public void agruparPorEstado(){var orden=new ArrayList<FilaOrdenMerito>(); orden.addAll(getAprobados()); orden.addAll(getNoAprobados()); orden.addAll(getSinCompletar()); filas=List.copyOf(orden);}
    public void ordenarCandidatos(){
        var aprobados=new ArrayList<>(getAprobados());
        aprobados.sort((a,b)-> {int c=b.compararPuntaje(a); return c!=0?c:Integer.compare(a.getCuestionario().getIdCuestionario(),b.getCuestionario().getIdCuestionario());});
        int posicion=0; FilaOrdenMerito anterior=null;
        for(int i=0;i<aprobados.size();i++){var f=aprobados.get(i); if(anterior==null || f.compararPuntaje(anterior)!=0) posicion=i+1; f.posicionar(posicion); anterior=f;}
        var orden=new ArrayList<>(aprobados); orden.addAll(getNoAprobados()); orden.addAll(getSinCompletar()); filas=List.copyOf(orden);
    }
}
