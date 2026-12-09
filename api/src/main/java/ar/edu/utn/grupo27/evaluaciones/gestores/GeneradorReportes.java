package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCuestionario;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalConsultor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;

/** CU028: una lectura consistente por operación; el reporte no se persiste. */
@Service
public class GeneradorReportes {
    private final PuestoDAO puestos;
    private final ProcesoEvaluacionDAO procesos;
    private final CuestionarioDAO cuestionarios;
    private final ResultadoCompetenciaDAO resultados;
    private final EjecutorTransaccional tx;
    private final ModeloEvaluacionDAO modelos;

    public GeneradorReportes(PuestoDAO puestos, ProcesoEvaluacionDAO procesos, CuestionarioDAO cuestionarios,
                            ResultadoCompetenciaDAO resultados, ModeloEvaluacionDAO modelos, EjecutorTransaccional tx) {
        this.puestos=puestos; this.procesos=procesos; this.cuestionarios=cuestionarios; this.resultados=resultados; this.modelos=Objects.requireNonNull(modelos); this.tx=tx;
    }
    public List<PuestoOrdenMeritoDTO> buscarPuestos(String codigo, String nombre, String empresa) {
        String c=normal(codigo), n=normal(nombre), e=normal(empresa);
        var errores=new ArrayList<ErrorCampo>();
        if(c.isEmpty()&&n.isEmpty()&&e.isEmpty()) errores.add(new ErrorCampo("criterios","Ingrese al menos un criterio de búsqueda."));
        if(c.length()>50) errores.add(new ErrorCampo("codigo","El código admite hasta 50 caracteres."));
        if(n.length()>150) errores.add(new ErrorCampo("nombre","El nombre admite hasta 150 caracteres."));
        if(e.length()>150) errores.add(new ErrorCampo("empresa","La empresa admite hasta 150 caracteres."));
        if(!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION,errores);
        return tx.leerReporte(()->puestos.buscar(c,n,e).stream().filter(p->!p.isEliminado()).map(p->{
            var qs=cuestionarios.buscarPorPuesto(p);
            return new PuestoOrdenMeritoDTO(p.getIdPuesto(),p.getCodigo(),p.getNombre(),p.getEmpresa().getNombre(),
                contarCandidatosDistintos(qs),contarEvaluacionesCompletas(qs));
        }).toList());
    }
    public List<EvaluacionOrdenMeritoDTO> obtenerEvaluaciones(int idPuesto) {
        return tx.leerReporte(()->procesos.buscarPorPuesto(puestoVigente(idPuesto)).stream().map(p->
            new EvaluacionOrdenMeritoDTO(p.getIdProcesoEvaluacion(),p.getNombreEvaluacion(),p.getFechaInicio(),p.getFechaCierre(),
                contarCandidatosDistintos(cuestionarios.buscarPorProcesos(List.of(p))))).toList());
    }
    public OrdenMeritoDTO generarOrdenMerito(int idPuesto, List<Integer> idsEvaluaciones) {
        var auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof PrincipalConsultor principal)
            || !principal.sesion().isActiva()) throw new ExcepcionNegocio(CodigoError.VALIDACION);
        return generarOrdenMerito(idPuesto,idsEvaluaciones,principal.sesion().getConsultor());
    }
    // No se expone por REST: permite probar el caso de uso sin un servidor de seguridad.
    OrdenMeritoDTO generarOrdenMerito(int idPuesto,List<Integer> idsEvaluaciones,Consultor consultor) {
        if(consultor==null||consultor.getIdConsultor()<=0||!consultor.estaActivo()) throw new ExcepcionNegocio(CodigoError.VALIDACION);
        if(idsEvaluaciones==null||idsEvaluaciones.isEmpty()||idsEvaluaciones.stream().anyMatch(i->i==null||i<=0))
            throw new ExcepcionNegocio(CodigoError.VALIDACION,List.of(new ErrorCampo("evaluaciones","Seleccione al menos una evaluación válida.")));
        var seleccion=new LinkedHashSet<>(idsEvaluaciones);
        return tx.leerReporte(()->{
            var puesto=puestoVigente(idPuesto);
            try {
                var disponibles=procesos.buscarPorPuesto(puesto);
                if(!validarEvaluacionesSeleccionadas(new ArrayList<>(seleccion),disponibles))
                    throw new ExcepcionNegocio(CodigoError.VALIDACION,List.of(new ErrorCampo("evaluaciones","La selección no pertenece a las evaluaciones disponibles del puesto.")));
                var elegidas=disponibles.stream().filter(p->seleccion.contains(p.getIdProcesoEvaluacion())).toList();
                if(elegidas.stream().anyMatch(p->p.getPuesto().getIdPuesto()!=idPuesto)) throw new IllegalArgumentException("Proceso ajeno");
                var historicos=new HashMap<Integer,ModeloEvaluacion>();
                for(var proceso:elegidas){
                    int id=proceso.getIdProcesoEvaluacion();var modelo=modelos.buscarPorProceso(id);
                    if(modelo!=null)historicos.put(id,modelo);
                }
                var filas=new ArrayList<FilaOrdenMerito>();
                var vistos=new HashSet<Integer>();
                for(var q:cuestionarios.buscarPorProcesos(elegidas)) {
                    if(q.getIdCuestionario()<=0||!seleccion.contains(q.getProcesoEvaluacion().getIdProcesoEvaluacion())
                        ||q.getProcesoEvaluacion().getPuesto().getIdPuesto()!=idPuesto) throw new IllegalArgumentException("Cuestionario ajeno");
                    if(!vistos.add(q.getIdCuestionario())) continue;
                    filas.add(new FilaOrdenMerito(q,q.getEstado()==EstadoCuestionario.COMPLETO?resultados.buscarPorCuestionario(q):List.of()));
                }
                // La entidad valida conjunto completo, identidades y mínimos históricos, y ordena sin redondear.
                filas.sort(Comparator.comparing(FilaOrdenMerito::getEstadoCuestionario).thenComparingInt(f->f.getCuestionario().getIdCuestionario()));
                var orden=new OrdenMerito(puesto,OffsetDateTime.now(ZoneOffset.UTC),"Orden de mérito",filas,historicos);
                orden.agruparPorEstado(); orden.ordenarCandidatos();
                var dto=prepararOrdenMeritoDTO(orden,consultor);
                var avisos=new ArrayList<String>();
                if(!historicos.isEmpty())avisos.add("Las evaluaciones nuevas se califican con las competencias y mínimos de su modelo histórico.");
                if(historicos.size()<elegidas.size())avisos.add("Hay evaluaciones anteriores sin modelo histórico completo: se validan sus mínimos registrados contra los requisitos vigentes.");
                if(elegidas.size()>1&&!historicos.isEmpty())avisos.add("Se combinan evaluaciones de distintos procesos. No se ha certificado la equivalencia de sus modelos; el orden conjunto es orientativo.");
                dto.setAdvertencias(avisos);
                return dto;
            } catch(IllegalArgumentException|IllegalStateException ex) {
                throw new ExcepcionNegocio(CodigoError.CONSISTENCIA,List.of(new ErrorCampo("resultados","No se puede emitir el reporte: los resultados o requisitos registrados son inconsistentes.")));
            }
        });
    }
    private Puesto puestoVigente(int id){
        if(id<=0) throw new ExcepcionNegocio(CodigoError.VALIDACION);
        var p=puestos.buscarPorId(id);
        if(p==null||p.isEliminado()) throw new ExcepcionNegocio(CodigoError.NO_ENCONTRADO);
        return p;
    }
    private boolean validarEvaluacionesSeleccionadas(List<Integer> ids,List<ProcesoEvaluacion> disponibles){
        var validos=new HashSet<Integer>();
        for(var p:disponibles) if(p.getIdProcesoEvaluacion()<=0||!validos.add(p.getIdProcesoEvaluacion())) throw new IllegalArgumentException("Evaluación inválida");
        return !ids.isEmpty()&&validos.containsAll(ids);
    }
    private int contarCandidatosDistintos(List<Cuestionario> qs){return Math.toIntExact(qs.stream().map(q->q.getCandidato().getIdCandidato()).distinct().count());}
    private int contarEvaluacionesCompletas(List<Cuestionario> qs){return Math.toIntExact(qs.stream().filter(q->q.getEstado()==EstadoCuestionario.COMPLETO).map(Cuestionario::getIdCuestionario).distinct().count());}
    private OrdenMeritoDTO prepararOrdenMeritoDTO(OrdenMerito o,Consultor c){
        return new OrdenMeritoDTO(o.getPuesto().getNombre(),o.getPuesto().getEmpresa().getNombre(),o.getFechaHoraEmision(),c.getApellido()+", "+c.getNombre(),
            o.getCantidadAprobados(),o.getCantidadNoAprobados(),o.getCantidadSinCompletar(),
            o.getAprobados().stream().map(this::fila).toList(),o.getNoAprobados().stream().map(this::fila).toList(),o.getSinCompletar().stream().map(this::fila).toList());
    }
    private FilaOrdenMeritoDTO fila(FilaOrdenMerito f){
        var q=f.getCuestionario();var p=q.getProcesoEvaluacion();var puntaje=f.getPuntajeTotal();
        return new FilaOrdenMeritoDTO(f.getPosicion(),f.getApellidoNombre(),f.getDocumento(),f.getTipoDocumento(),f.getNroDocumento(),
            puntaje==null?null:puntaje.setScale(2,RoundingMode.HALF_UP),f.getEstado(),f.getEstadoCuestionario(),f.getFechaInicio(),f.getFechaFinalizacion(),f.getUltimoAcceso(),f.getCantidadAccesos(),q.getIdCuestionario(),p.getIdProcesoEvaluacion(),p.getNombreEvaluacion());
    }
    private static String normal(String s){return s==null?"":s.strip().toUpperCase(Locale.ROOT);}
}
