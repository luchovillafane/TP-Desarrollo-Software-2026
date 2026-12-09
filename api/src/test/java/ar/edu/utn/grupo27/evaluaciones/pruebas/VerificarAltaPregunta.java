package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAuditoria;
import ar.edu.utn.grupo27.evaluaciones.dto.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorPreguntas;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.util.*;

public class VerificarAltaPregunta {
    static int pruebas;
    static void ok(boolean v) {if(!v)throw new AssertionError("Comprobación "+(pruebas+1));pruebas++;}
    static <T> T dao(Class<T> tipo,InvocationHandler h){return tipo.cast(Proxy.newProxyInstance(tipo.getClassLoader(),new Class<?>[]{tipo},h));}
    static ExcepcionNegocio error(Runnable r){try{r.run();throw new AssertionError("Se esperaba excepción");}catch(ExcepcionNegocio e){return e;}}
    static ItemPonderacionDTO peso(int id,String v){return new ItemPonderacionDTO(id,999,"IGNORAR",v==null?null:new BigDecimal(v));}
    static PreguntaAltaDTO alta(){return new PreguntaAltaDTO("C1","F2","  nueva  ","¿escucha?","",3,List.of(peso(10,"4.1234"),peso(11,"5.8766")));}
    public static void ejecutar(EjecutorTransaccional tx){
        var c=new Competencia(1,"C1","Comunicación",null,TipoCompetencia.ACTITUDINAL,false);
        var otra=new Competencia(7,"C7","Otra",null,TipoCompetencia.TECNICA,false);
        var f=new Factor(2,"F2","Escucha",null,1,false,c);
        var ajeno=new Factor(8,"F8","Otro",null,1,false,otra);
        var o=new OpcionRespuesta(3,"Frecuencia",null,false);
        o.cargarItems(List.of(new ItemOpcionRespuesta(11,2,"Siempre",o),new ItemOpcionRespuesta(10,1,"Nunca",o)));
        var guardadas=new ArrayList<Pregunta>();boolean[] dup={false,false};
        var pd=dao(PreguntaDAO.class,(obj,m,a)->switch(m.getName()){
            case "existePorNombreEnFactor" -> dup[0];case "existePorEnunciadoEnFactor" -> dup[1];
            case "guardar" -> {var p=(Pregunta)a[0];ok(p.validarPonderaciones());p.asignarId(100+guardadas.size());guardadas.add(p);yield null;}
            default -> throw new AssertionError(m);});
        var cd=dao(CompetenciaDAO.class,(obj,m,a)->switch(m.getName()){case "buscarPorCodigo" -> a[0].equals("C1")?c:null;case "listarActivas" -> List.of(c);default -> throw new AssertionError(m);});
        var fd=dao(FactorDAO.class,(obj,m,a)->switch(m.getName()){case "buscarPorCodigo" -> a[0].equals("F2")?f:a[0].equals("F8")?ajeno:null;case "buscarPorCompetencia" -> List.of(f);default -> throw new AssertionError(m);});
        var od=dao(OpcionRespuestaDAO.class,(obj,m,a)->switch(m.getName()){case "listarActivas" -> List.of(o);case "buscarPorId" -> ((int)a[0])==3?o:null;default -> throw new AssertionError(m);});
        var g=new GestorPreguntas(pd,cd,fd,tx,od,new ServicioAuditoria(r->{throw new AssertionError("Auditoría inesperada");}));
        ok(g.listarOpcionesRespuesta().getFirst().getIdOpcionRespuesta()==3);
        var it=g.obtenerItemsOpcionRespuesta(3);ok(it.getFirst().getIdItem()==10&&it.getLast().getIdItem()==11&&it.getFirst().getPonderacion()==null);
        ok(error(()->g.obtenerItemsOpcionRespuesta(4)).getErrores().getFirst().campo().equals("idOpcionRespuesta"));
        ok(error(()->g.crear(new PreguntaAltaDTO())).getErrores().size()==6);
        var a=alta();a.setNombre("a".repeat(101));a.setEnunciado("b".repeat(501));a.setDescripcion("c".repeat(501));ok(error(()->g.crear(a)).getErrores().size()==3);
        var rel=alta();rel.setCodigoFactor("F8");ok(error(()->g.crear(rel)).getErrores().getFirst().campo().equals("codigoFactor"));
        var no=alta();no.setIdOpcionRespuesta(99);ok(error(()->g.crear(no)).getErrores().getFirst().campo().equals("idOpcionRespuesta"));
        dup[0]=dup[1]=true;var de=error(()->g.crear(alta()));ok(de.getCodigo()==CodigoError.DUPLICADO&&de.getErrores().size()==2);dup[0]=dup[1]=false;
        for(var pesos:List.of(List.of(peso(10,"-1"),peso(11,"11")),List.of(peso(10,"4"),peso(11,"5")),List.of(peso(10,"6"),peso(11,"5")),List.of(peso(10,"10")),List.of(peso(10,"5"),peso(10,"5")),List.of(peso(10,"5"),peso(99,"5")),List.of(peso(10,"5.00001"),peso(11,"4.99999")),List.of(peso(10,null),peso(11,"10")))){
            var inv=alta();inv.setPonderaciones(pesos);ok(error(()->g.crear(inv)).getErrores().stream().anyMatch(e->e.campo().equals("ponderaciones")));}
        ok(guardadas.isEmpty());var p=g.crear(alta());ok(p.getIdPregunta()==100&&p.getNombre().equals("NUEVA")&&p.getEnunciado().equals("¿ESCUCHA?"));
        ok(guardadas.getFirst().getDescripcion()==null);ok(guardadas.getFirst().getPonderaciones().getFirst().getItem().getDescripcion().equals("Nunca"));
        var cero=alta();cero.setPonderaciones(List.of(peso(10,"0"),peso(11,"10")));ok(g.crear(cero).getIdPregunta()==101);
        System.out.println("OK: "+pruebas+" comprobaciones de CU021 con DAO simulados.");
    }
}
