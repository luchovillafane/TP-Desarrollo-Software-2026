package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import java.util.*;
import org.springframework.stereotype.Service;

/** Coordinador técnico del CU033, separado del alta para no persistir preguntas durante generación. */
@Service
public class GestorGeneracionPreguntas {
    private final CompetenciaDAO competencias; private final FactorDAO factores; private final OpcionRespuestaDAO opciones;
    private final ServicioGenAI ia; private final EjecutorTransaccional tx;
    public GestorGeneracionPreguntas(CompetenciaDAO c, FactorDAO f, OpcionRespuestaDAO o, ServicioGenAI ia, EjecutorTransaccional tx) {
        competencias=c;factores=f;opciones=o;this.ia=ia;this.tx=tx;
    }
    public record Generada(String codigoCompetencia,String codigoFactor,PropuestaIA propuesta,ResultadoGeneracionIA resultado,boolean simulada) {}
    public Generada generar(String cc,String cf) {
        String c=normal(cc),f=normal(cf);
        var errores=new ArrayList<ErrorCampo>();
        if(c.isEmpty() || c.length()>50) errores.add(new ErrorCampo("codigoCompetencia","Seleccione una competencia válida."));
        if(f.isEmpty() || f.length()>50) errores.add(new ErrorCampo("codigoFactor","Seleccione un factor válido."));
        if(!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION,errores);
        var contexto=tx.leerReporte(()->{
            var co=competencias.buscarPorCodigo(c); var fa=factores.buscarPorCodigo(f);
            if(co==null || co.isEliminado()) errores.add(new ErrorCampo("codigoCompetencia","La competencia no está disponible."));
            if(fa==null || fa.isEliminado() || co==null || fa.getCompetencia().getIdCompetencia()!=co.getIdCompetencia()) errores.add(new ErrorCampo("codigoFactor","El factor no pertenece a la competencia vigente."));
            if(!errores.isEmpty()) throw new ExcepcionNegocio(CodigoError.VALIDACION,errores);
            var os=new ArrayList<PropuestaIA.Opcion>();
            for(var o:opciones.listarActivas()) {
                if(o.isEliminado())continue;
                var completa=opciones.buscarPorId(o.getIdOpcionRespuesta());
                if(completa!=null && !completa.isEliminado() && completa.validarOrdenConsecutivo())
                    os.add(new PropuestaIA.Opcion(completa.getIdOpcionRespuesta(),completa.getNombre(),completa.getDescripcion(),completa.obtenerItems().stream().map(ItemOpcionRespuesta::getDescripcion).toList()));
            }
            if(os.isEmpty())throw new ExcepcionNegocio(CodigoError.VALIDACION,List.of(new ErrorCampo("opciones","No hay opciones de respuesta disponibles.")));
            return new PropuestaIA.Contexto(co.getCodigo(),co.getNombre(),co.getDescripcion(),fa.getCodigo(),fa.getNombre(),fa.getDescripcion(),List.copyOf(os));
        });
        var r=ia.generarPregunta(ia.construirPrompt(contexto));
        return new Generada(contexto.codigoCompetencia(),contexto.codigoFactor(),ia.leerPropuesta(r).validar(contexto),r,ia.esSimulada());
    }
    public void aceptar(ResultadoGeneracionIA r){ia.aceptar(r);}
    private static String normal(String s){return s==null?"":s.strip().toUpperCase(Locale.ROOT);}
}
