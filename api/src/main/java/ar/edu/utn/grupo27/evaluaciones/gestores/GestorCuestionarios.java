package ar.edu.utn.grupo27.evaluaciones.gestores;
import ar.edu.utn.grupo27.evaluaciones.configuracion.*;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.dao.EjecucionCuestionarioDAO.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
@Service
public class GestorCuestionarios {
    private final EjecucionCuestionarioDAO dao;private final ModeloEvaluacionDAO modelos;private final ResultadoCompetenciaDAO resultados;private final EjecutorTransaccional tx;
    private final EstrategiaSeleccionPreguntas selector;private final CalculadorResultados calculador=new CalculadorResultados();
    public GestorCuestionarios(EjecucionCuestionarioDAO dao,ModeloEvaluacionDAO modelos,ResultadoCompetenciaDAO resultados,EjecutorTransaccional tx,EstrategiaSeleccionPreguntas selector){this.dao=dao;this.modelos=modelos;this.resultados=resultados;this.tx=tx;this.selector=Objects.requireNonNull(selector);}
    // DTO exclusivos de candidato: sin pesos, claves, resultados ni datos de otros candidatos.
    public record Item(int id,String descripcion){}
    public record Pregunta(int id,String enunciado,List<Item> items,Integer seleccion){}
    public record Vista(String estado,String candidato,String puesto,String instrucciones,int bloque,int numero,int total,List<Pregunta> preguntas,long segundosRestantes,int accesos,int maximoAccesos,String mensaje){}
    public record Seleccion(int pregunta,int item){}
    public record Envio(int bloque,List<Seleccion> respuestas){}
    public record Inicio(Vista vista,Integer acceso){}
    private record Contexto(Cuestionario q,ModeloEvaluacion m,OffsetDateTime ahora,Integer ultimo,EstadoCuestionario estado){}
    private static ExcepcionNegocio error(String msg){return new ExcepcionNegocio(CodigoError.VALIDACION,List.of(new ErrorCampo("cuestionario",msg)));}
    private Contexto contexto(PrincipalCandidato p,Integer acceso,boolean validarNuevo){
        var q=dao.bloquear(p.idCuestionario(),p.idCandidato());if(q==null)throw error("Cuestionario no disponible.");
        var m=Objects.requireNonNull(modelos.buscarPorProceso(q.getProcesoEvaluacion().getIdProcesoEvaluacion()));var ahora=OffsetDateTime.now(ZoneOffset.UTC);
        Integer ultimo=q.getAccesos().stream().map(AccesoCuestionario::getIdAcceso).max(Integer::compareTo).orElse(null);
        var estado=PoliticaAccesoCuestionario.validar(q.getEstado(),q.getFechaGeneracion(),q.getFechaInicio(),ahora,m.tiempoMaximoEstadoActivo(),m.tiempoMaximoCuestionario(),q.getCantidadAccesos(),m.maximoAccesos(),validarNuevo&&acceso==null);
        if(estado!=q.getEstado())dao.cambiarEstado(q.getIdCuestionario(),q.getEstado(),estado,ahora);
        return new Contexto(q,m,ahora,ultimo,estado);
    }
    private static boolean vigente(Contexto c){return c.estado==EstadoCuestionario.ACTIVO||c.estado==EstadoCuestionario.EN_PROCESO;}
    private static boolean habilitado(Contexto c,Integer acceso){return acceso!=null&&acceso.equals(c.ultimo);}
    private static Map<Integer,PreguntaEvaluacion> indice(ModeloEvaluacion m){var r=new HashMap<Integer,PreguntaEvaluacion>();for(var c:m.competencias())for(var f:c.factores())for(var p:f.preguntas())r.put(p.idPreguntaEvaluacion(),p);return r;}
    private Vista vista(Contexto c,Integer acceso,String mensaje){
        var q=c.q;var m=c.m;int bid=0,num=0,total=0;List<Pregunta> preguntas=List.of();String estado=c.estado.name();
        long segundos=c.estado==EstadoCuestionario.EN_PROCESO?Math.max(0,Duration.between(c.ahora,q.getFechaInicio().plusMinutes(m.tiempoMaximoCuestionario())).toSeconds()):m.tiempoMaximoCuestionario()*60L;
        if(c.estado==EstadoCuestionario.EN_PROCESO){var bs=dao.bloques(q.getIdCuestionario());total=bs.size();
            if(habilitado(c,acceso)){var b=bs.stream().filter(x->x.estado()==EstadoBloque.EN_PROCESO).findFirst().orElseThrow();bid=b.id();num=b.numero();var idx=indice(m);preguntas=dao.preguntas(bid).stream().map(a->{var p=Objects.requireNonNull(idx.get(a.idHistorica()));return new Pregunta(a.id(),p.enunciado(),p.items().stream().map(i->new Item(i.idItemRespuestaEvaluacion(),i.descripcion())).toList(),a.seleccion());}).toList();}
            else if(acceso!=null){estado="SESION_SUPERADA";mensaje="El cuestionario se abrió en otra sesión. Cerrá sesión para volver a ingresar.";}
            else {estado="REANUDAR";num=bs.stream().filter(x->x.estado()==EstadoBloque.EN_PROCESO).findFirst().orElseThrow().numero();}
        }
        if(c.estado==EstadoCuestionario.SIN_CONTESTAR)mensaje="Venció el plazo para iniciar el cuestionario.";
        if(c.estado==EstadoCuestionario.INCOMPLETO)mensaje="Se superó el tiempo o la cantidad de accesos permitidos.";
        if(c.estado==EstadoCuestionario.COMPLETO)mensaje="El cuestionario ha sido completado con éxito.";
        return new Vista(estado,q.getCandidato().obtenerNombreCompleto(),q.getProcesoEvaluacion().getPuesto().getNombre(),m.instrucciones(),bid,num,total,preguntas,segundos,q.getCantidadAccesos(),m.maximoAccesos(),mensaje);
    }
    public Vista obtenerCuestionario(PrincipalCandidato p,Integer acceso){return tx.escribir(()->vista(contexto(p,acceso,true),acceso,null));}
    public Inicio iniciarOReanudar(PrincipalCandidato p,Integer acceso,String ip){return tx.escribir(()->{
        var c=contexto(p,acceso,true);if(!vigente(c)||acceso!=null)return new Inicio(vista(c,acceso,null),acceso);
        int id=p.idCuestionario();if(c.estado==EstadoCuestionario.ACTIVO){dao.crearBloques(id,selector.seleccionarPreguntas(c.m),c.m.cantidadPreguntasPorBloque(),c.ahora);dao.cambiarEstado(id,c.estado,EstadoCuestionario.EN_PROCESO,c.ahora);}
        int nuevo=dao.registrarAcceso(id,c.ahora,ip!=null&&ip.length()<=45?ip:null);return new Inicio(vista(contexto(p,nuevo,false),nuevo,null),nuevo);
    });}
    public Vista guardarRespuestasParciales(PrincipalCandidato p,Integer acceso,Envio e){return guardar(p,acceso,e,false);}
    public Vista confirmarBloque(PrincipalCandidato p,Integer acceso,Envio e){return guardar(p,acceso,e,true);}
    private Vista guardar(PrincipalCandidato p,Integer acceso,Envio e,boolean cerrar){return tx.escribir(()->{
        var c=contexto(p,acceso,false);if(!vigente(c)||!habilitado(c,acceso))return vista(c,acceso,null);
        if(c.estado!=EstadoCuestionario.EN_PROCESO)throw error("Debe iniciar el cuestionario.");
        var bs=dao.bloques(p.idCuestionario());var b=bs.stream().filter(x->x.estado()==EstadoBloque.EN_PROCESO).findFirst().orElseThrow();
        if(e==null||e.bloque()!=b.id()||e.respuestas()==null)throw error("El bloque ya cambió. Actualizá la pantalla antes de continuar.");
        var ps=dao.preguntas(b.id());var idx=indice(c.m);var mapa=new HashMap<Integer,ItemRespuestaEvaluacion>();
        if(e.respuestas().size()>ps.size())throw error("Respuestas inválidas.");
        for(var r:e.respuestas()){
            if(r==null)throw error("Respuesta inválida.");var a=ps.stream().filter(x->x.id()==r.pregunta()).findFirst().orElseThrow(()->error("Pregunta ajena al bloque."));
            var i=idx.get(a.idHistorica()).items().stream().filter(x->x.idItemRespuestaEvaluacion()==r.item()).findFirst().orElseThrow(()->error("Opción inválida."));
            if(mapa.put(a.id(),i)!=null)throw error("Pregunta repetida.");
        }
        if(cerrar&&mapa.size()!=ps.size())throw error("Respondé todas las preguntas del bloque.");
        mapa.forEach((id,i)->dao.guardarRespuesta(id,i,c.ahora));
        if(cerrar){dao.cerrarBloque(b.id(),c.ahora);var siguiente=bs.stream().filter(x->x.numero()==b.numero()+1&&x.estado()==EstadoBloque.PENDIENTE).findFirst();
            if(siguiente.isPresent())dao.abrirBloque(siguiente.get().id(),c.ahora);
            else {for(var r:calculador.calcular(c.m,dao.seleccionesCompletas(p.idCuestionario())))resultados.guardar(dao.construirResultado(c.q,r));dao.cambiarEstado(p.idCuestionario(),c.estado,EstadoCuestionario.COMPLETO,c.ahora);}
        }
        return vista(contexto(p,acceso,false),acceso,cerrar?null:"Progreso guardado.");
    });}
}
