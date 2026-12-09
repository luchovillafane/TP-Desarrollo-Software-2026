package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.util.*;
import org.springframework.stereotype.Component;
@Component
public class ConstructorModeloEvaluacion {
    private final FactorDAO factores; private final PreguntaDAO preguntas;
    public ConstructorModeloEvaluacion(FactorDAO factores,PreguntaDAO preguntas){this.factores=factores;this.preguntas=preguntas;}
    public record Inspeccion(PuestoEvaluacionDTO detalle,List<CompetenciaEvaluacion> competencias){}
    public Inspeccion inspeccionar(Puesto puesto){
        var no=new ArrayList<String>(); var requisitos=new ArrayList<RequisitoCompetenciaDTO>(); var cs=new ArrayList<CompetenciaEvaluacion>();
        for(var req:puesto.getRequisitos()){
            var c=req.getCompetencia(); requisitos.add(new RequisitoCompetenciaDTO(c.getCodigo(),c.getNombre(),c.getTipo(),req.getPuntajeMinimo()));
            var fs=new ArrayList<FactorEvaluacion>();
            if(!c.isEliminado()) for(var f:factores.buscarPorCompetencia(c)){
                var ps=preguntas.buscarPorFactor(f).stream().filter(q->!q.isEliminado()&&!q.getOpcionRespuesta().isEliminado()).toList();
                if(ps.size()<2) continue;
                var historicas=new ArrayList<PreguntaEvaluacion>();
                for(var q:ps){
                    if(!q.validarPonderaciones()) throw new ExcepcionNegocio(CodigoError.CONSISTENCIA);
                    var o=q.getOpcionRespuesta(); var items=q.getPonderaciones().stream().map(w->new ItemRespuestaEvaluacion(0,w.getItem().getIdItem(),w.getItem().getOrdenVisualizacion(),w.getItem().getDescripcion(),w.getPonderacion())).sorted(Comparator.comparingInt(ItemRespuestaEvaluacion::ordenVisualizacion)).toList();
                    historicas.add(new PreguntaEvaluacion(0,q.getIdPregunta(),o.getIdOpcionRespuesta(),q.getNombre(),q.getEnunciado(),q.getDescripcion(),o.getNombre(),items));
                }
                fs.add(new FactorEvaluacion(0,f.getIdFactor(),f.getNombre(),historicas));
            }
            if(fs.isEmpty()) no.add(c.getNombre()); else cs.add(new CompetenciaEvaluacion(0,c.getIdCompetencia(),c.getNombre(),req.getPuntajeMinimo(),fs));
        }
        if(requisitos.isEmpty()) no.add("El puesto no tiene competencias requeridas");
        return new Inspeccion(new PuestoEvaluacionDTO(puesto.getCodigo(),puesto.getNombre(),puesto.getEmpresa().getNombre(),requisitos,no),List.copyOf(cs));
    }
}
