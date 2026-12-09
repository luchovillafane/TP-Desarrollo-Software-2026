package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dao.jdbc.BloqueoEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoProcesoEvaluacion;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioConfiguracion.Parametros;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
@Service
public class GestorEvaluaciones {
    private final CandidatoDAO candidatos; private final CuestionarioDAO cuestionarios; private final PuestoDAO puestos; private final ProcesoEvaluacionDAO procesos; private final ModeloEvaluacionDAO modelos; private final ConstructorModeloEvaluacion constructor; private final GeneradorCuestionarios generador; private final ServicioClavesAcceso claves; private final ServicioConfiguracion configuracion; private final EjecutorTransaccional tx; private final BloqueoEvaluacion bloqueo;
    public GestorEvaluaciones(CandidatoDAO candidatos,CuestionarioDAO cuestionarios,PuestoDAO puestos,ProcesoEvaluacionDAO procesos,ModeloEvaluacionDAO modelos,ConstructorModeloEvaluacion constructor,GeneradorCuestionarios generador,ServicioClavesAcceso claves,ServicioConfiguracion configuracion,EjecutorTransaccional tx,BloqueoEvaluacion bloqueo){this.candidatos=candidatos;this.cuestionarios=cuestionarios;this.puestos=puestos;this.procesos=procesos;this.modelos=modelos;this.constructor=constructor;this.generador=generador;this.claves=claves;this.configuracion=configuracion;this.tx=tx;this.bloqueo=bloqueo;}
    // Objeto por sesión; nunca almacenar estado mutable en el singleton ni registrar claves en logs.
    public static final class Borrador {
        private final UUID id=UUID.randomUUID(); private final Instant vence=Instant.now().plusSeconds(600);
        private final String codigo,nombre,empresa; private final List<CompetenciaEvaluacion> competencias; private final Parametros cfg;
        private final List<CandidatoEvaluacionDTO> filas; private final List<String> hashes; private Integer confirmado; private boolean incierto;
        Borrador(Puesto p,List<CompetenciaEvaluacion> cs,Parametros cfg,List<CandidatoEvaluacionDTO> filas,List<String> hashes){codigo=p.getCodigo();nombre=p.getNombre();empresa=p.getEmpresa().getNombre();competencias=List.copyOf(cs);this.cfg=cfg;this.filas=List.copyOf(filas);this.hashes=List.copyOf(hashes);}
        public List<CompetenciaEvaluacion> competencias(){return competencias;} public UUID id(){return id;} public String nombre(){return nombre;} public List<CandidatoEvaluacionDTO> filas(){return filas;} public Integer confirmado(){return confirmado;} public boolean vencido(){return Instant.now().isAfter(vence);} public boolean incierto(){return incierto;}
    }
    private static ExcepcionNegocio error(String campo,String texto){return new ExcepcionNegocio(CodigoError.VALIDACION,List.of(new ErrorCampo(campo,texto)));}
    private static String texto(String v,int max){v=v==null?"":v.strip();if(v.length()>max)throw error("filtros","Un campo supera la longitud permitida.");return v;}
    private static List<String> numeros(List<String> ids){if(ids==null||ids.isEmpty()||ids.size()>200)throw error("candidatos","Seleccione entre 1 y 200 candidatos.");var result=new ArrayList<String>();for(String id:ids){String n=texto(id,50);if(n.isEmpty()||result.contains(n))throw error("candidatos","Candidatos inválidos o repetidos.");result.add(n);}return List.copyOf(result);}
    private static CandidatoGestionDTO dto(Candidato c){return new CandidatoGestionDTO(c.getNroCandidato(),c.getApellido(),c.getNombre(),c.getTipoDocumento(),c.getNroDocumento(),null,null,null,null,null);}
    private Candidato candidato(String nro){var c=candidatos.buscarPorNroCandidato(nro);if(c==null||c.isEliminado())throw error("candidatos","Un candidato ya no está disponible: "+nro);return c;}
    private Puesto puesto(String codigo){var p=puestos.buscarPorCodigo(texto(codigo,50));if(p==null||p.isEliminado())throw error("puesto","Seleccione un puesto vigente.");return p;}
    public List<CandidatoGestionDTO> buscarCandidatos(String apellido,String nombre,String nro){String a=texto(apellido,100),n=texto(nombre,150),num=texto(nro,50);if(a.isEmpty()&&n.isEmpty()&&num.isEmpty())throw error("filtros","Ingrese al menos un filtro.");return tx.leerReporte(()->candidatos.buscar(a,n,num).stream().map(GestorEvaluaciones::dto).toList());}
    public List<CandidatoGestionDTO> validarDisponibilidad(List<String> ids){var ns=numeros(ids);return tx.leerReporte(()->noDisponibles(ns));}
    private List<CandidatoGestionDTO> noDisponibles(List<String> ns){return ns.stream().map(this::candidato).filter(c->cuestionarios.buscarActivoOEnProcesoPorCandidato(c)!=null).map(GestorEvaluaciones::dto).toList();}
    private void exigirDisponibles(List<String> ns){var no=noDisponibles(ns);if(!no.isEmpty())throw error("candidatos","Poseen cuestionario activo o en proceso: "+String.join("; ",no.stream().map(c->c.getApellido()+", "+c.getNombre()+" ("+c.getNroCandidato()+")").toList()));}
    public List<PuestoGestionDTO> listarPuestos(){return tx.leerReporte(()->puestos.listarActivos().stream().map(p->new PuestoGestionDTO(p.getCodigo(),p.getNombre(),p.getDescripcion(),p.getEmpresa().getNombre())).toList());}
    public PuestoEvaluacionDTO seleccionarPuesto(String codigo){return tx.leerReporte(()->constructor.inspeccionar(puesto(codigo)).detalle());}
    public Borrador prepararEvaluacion(List<String> ids,String codigo){var ns=numeros(ids);return tx.leerReporte(()->{
        exigirDisponibles(ns);var p=puesto(codigo);var modelo=constructor.inspeccionar(p);exigirEvaluable(modelo);
        var filas=new ArrayList<CandidatoEvaluacionDTO>();var hashes=new ArrayList<String>();var usadas=new HashSet<String>();
        for(var nro:ns){var c=candidato(nro);String k;do{k=generador.generarClaveAcceso();}while(!usadas.add(k));filas.add(new CandidatoEvaluacionDTO(nro,c.getApellido(),c.getNombre(),c.getTipoDocumento(),c.getNroDocumento(),k));hashes.add(claves.proteger(k));}
        return new Borrador(p,modelo.competencias(),configuracion.obtener(),filas,hashes);
    });}
    private void exigirEvaluable(ConstructorModeloEvaluacion.Inspeccion m){if(!m.detalle().getCompetenciasNoEvaluables().isEmpty())throw error("puesto","Competencias no evaluables: "+String.join("; ",m.detalle().getCompetenciasNoEvaluables()));}
    public int confirmarEvaluacion(Borrador b){
        if(b.incierto||b.vencido())throw error("evaluacion","La preparación venció o su resultado debe verificarse antes de repetir.");if(b.confirmado!=null)return b.confirmado;
        try {int id=tx.escribir(()->{
            var ns=b.filas.stream().map(CandidatoEvaluacionDTO::getNroCandidato).toList();
            bloqueo.bloquearCatalogo();ns.stream().sorted().forEach(bloqueo::bloquearCandidato);exigirDisponibles(ns);
            var p=puesto(b.codigo);var m=constructor.inspeccionar(p);exigirEvaluable(m);
            if(!m.competencias().equals(b.competencias)||!p.getNombre().equals(b.nombre)||!p.getEmpresa().getNombre().equals(b.empresa))throw error("puesto","El catálogo cambió. Prepará nuevamente la evaluación.");
            var cs=ns.stream().map(this::candidato).toList();
            for(int i=0;i<cs.size();i++){var c=cs.get(i);var f=b.filas.get(i);if(!c.getNombre().equals(f.getNombre())||!c.getApellido().equals(f.getApellido())||c.getTipoDocumento()!=f.getTipoDocumento()||!c.getNroDocumento().equals(f.getNroDocumento()))throw error("candidatos","Los datos de un candidato cambiaron. Prepará nuevamente.");}
            var ahora=OffsetDateTime.now(ZoneOffset.UTC);var proceso=new ProcesoEvaluacion(0,ahora,"EVALUACIÓN "+ahora.toLocalDate()+" "+b.id.toString().substring(0,8).toUpperCase(Locale.ROOT),ahora,null,EstadoProcesoEvaluacion.EN_CURSO,null,p);
            procesos.guardar(proceso);var cfg=b.cfg;modelos.guardar(new ModeloEvaluacion(0,proceso.getIdProcesoEvaluacion(),ahora,cfg.instrucciones(),cfg.minutos(),cfg.dias(),cfg.accesos(),cfg.preguntas(),m.competencias()));
            for(int i=0;i<cs.size();i++)cuestionarios.guardar(generador.generarInicial(proceso,cs.get(i),b.hashes.get(i),cfg,ahora));
            return proceso.getIdProcesoEvaluacion();
        });b.confirmado=id;return id;}catch(ExcepcionPersistencia e){b.incierto=true;throw e;}
    }
}
