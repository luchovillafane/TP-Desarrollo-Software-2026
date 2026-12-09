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

public class VerificarModificacionPregunta {
    static int pruebas;
    static void ok(boolean v){if(!v)throw new AssertionError("Comprobación "+(pruebas+1));pruebas++;}
    static <T> T dao(Class<T> t,InvocationHandler h){return t.cast(Proxy.newProxyInstance(t.getClassLoader(),new Class<?>[]{t},h));}
    static ExcepcionNegocio error(Runnable r){try{r.run();throw new AssertionError("Se esperaba excepción");}catch(ExcepcionNegocio e){return e;}}
    static ItemPonderacionDTO peso(int id,String v){return new ItemPonderacionDTO(id,999,"IGNORAR",v==null?null:new BigDecimal(v));}
    static PreguntaModificacionDTO datos(){return new PreguntaModificacionDTO(42,"C1","F2","ORIGINAL","¿ORIGINAL?",null,3,List.of(peso(10,"4"),peso(11,"6")));}
    public static void ejecutar(EjecutorTransaccional tx){
        pruebas=0;
        var c=new Competencia(1,"C1","Comunicación",null,TipoCompetencia.ACTITUDINAL,false);
        var f=new Factor(2,"F2","Escucha",null,1,false,c);
        var o=new OpcionRespuesta(3,"Frecuencia",null,false);
        var o2=new OpcionRespuesta(4,"Acuerdo",null,false);
        var i1=new ItemOpcionRespuesta(10,1,"Nunca",o);var i2=new ItemOpcionRespuesta(11,2,"Siempre",o);
        o.cargarItems(List.of(i2,i1));
        o2.cargarItems(List.of(new ItemOpcionRespuesta(21,2,"Sí",o2),new ItemOpcionRespuesta(20,1,"No",o2)));
        var p=new Pregunta(42,"ORIGINAL","¿ORIGINAL?",null,false,f,o);
        p.cargarPonderaciones(List.of(new PonderacionPreguntaOpcion(1,new BigDecimal("6"),p,i2),new PonderacionPreguntaOpcion(2,new BigDecimal("4"),p,i1)));
        boolean[] dup={false,false};int[] escrituras={0};
        var pd=dao(PreguntaDAO.class,(obj,m,a)->switch(m.getName()){
            case "buscarPorId" -> (int)a[0]==42?p:null;
            case "existeOtroPorNombreEnFactor" -> {if((int)a[2]!=42||a[0]!=f)throw new AssertionError("exclusión incorrecta");yield dup[0];}
            case "existeOtroPorEnunciadoEnFactor" -> {if((int)a[2]!=42||a[0]!=f)throw new AssertionError("exclusión incorrecta");yield dup[1];}
            case "actualizar" -> {if(a[0]!=p||!p.validarPonderaciones())throw new AssertionError("actualización inválida");escrituras[0]++;yield null;}
            default -> throw new AssertionError(m);});
        var cd=dao(CompetenciaDAO.class,(obj,m,a)->{throw new AssertionError(m);});
        var fd=dao(FactorDAO.class,(obj,m,a)->{throw new AssertionError(m);});
        var od=dao(OpcionRespuestaDAO.class,(obj,m,a)->switch(m.getName()){case "buscarPorId" -> (int)a[0]==3?o:(int)a[0]==4?o2:null;default -> throw new AssertionError(m);});
        var g=new GestorPreguntas(pd,cd,fd,tx,od,new ServicioAuditoria(r->{throw new AssertionError("Auditoría inesperada");}));
        var d=g.obtenerPregunta(42);ok(d.getIdPregunta()==42&&d.getCodigoCompetencia().equals("C1")&&d.getCodigoFactor().equals("F2"));
        ok(d.getPonderaciones().getFirst().getIdItem()==10&&d.getPonderaciones().getLast().getIdItem()==11);
        ok(d.getPonderaciones().getFirst().getPonderacion().compareTo(new BigDecimal("4"))==0);
        ok(error(()->g.obtenerPregunta(99)).getCodigo()==CodigoError.NO_ENCONTRADO);
        ok(error(()->g.modificar(new PreguntaModificacionDTO())).getErrores().size()==7);
        var vac=datos();vac.setNombre("");vac.setEnunciado("");ok(error(()->g.modificar(vac)).getErrores().size()==2);
        var largo=datos();largo.setNombre("x".repeat(101));largo.setEnunciado("x".repeat(501));largo.setDescripcion("x".repeat(501));ok(error(()->g.modificar(largo)).getErrores().size()==3);
        var otra=datos();otra.setCodigoCompetencia("C9");otra.setCodigoFactor("F9");ok(error(()->g.modificar(otra)).getErrores().size()==2);
        var sin=datos();sin.setIdPregunta(99);ok(error(()->g.modificar(sin)).getCodigo()==CodigoError.NO_ENCONTRADO);
        dup[0]=dup[1]=true;var de=error(()->g.modificar(datos()));ok(de.getCodigo()==CodigoError.DUPLICADO&&de.getErrores().size()==2);dup[0]=dup[1]=false;
        var op=datos();op.setIdOpcionRespuesta(99);ok(error(()->g.modificar(op)).getErrores().getFirst().campo().equals("idOpcionRespuesta"));
        for(var pesos:List.of(List.of(peso(10,"-1"),peso(11,"11")),List.of(peso(10,"4"),peso(11,"5")),List.of(peso(10,"6"),peso(11,"5")),List.of(peso(11,"10")),List.of(peso(10,"5"),peso(10,"5")),List.of(peso(10,"5"),peso(99,"5")),List.of(peso(10,"5.00001"),peso(11,"4.99999")),List.of(peso(10,null),peso(11,"10")))){
            var inv=datos();inv.setPonderaciones(pesos);ok(error(()->g.modificar(inv)).getErrores().stream().anyMatch(e->e.campo().equals("ponderaciones")));}
        ok(escrituras[0]==0&&p.getNombre().equals("ORIGINAL")&&p.getOpcionRespuesta()==o);
        g.modificar(datos());ok(escrituras[0]==1&&p.getIdPregunta()==42&&p.validarPonderaciones());
        var cambio=datos();cambio.setNombre(" nuevo ");cambio.setEnunciado("¿nuevo?");cambio.setDescripcion("   ");cambio.setIdOpcionRespuesta(4);cambio.setPonderaciones(List.of(peso(20,"0"),peso(21,"10")));g.modificar(cambio);
        ok(escrituras[0]==2&&p.getNombre().equals("NUEVO")&&p.getEnunciado().equals("¿NUEVO?")&&p.getDescripcion()==null);
        ok(p.getOpcionRespuesta()==o2&&p.getFactor()==f&&p.getPonderaciones().getFirst().getItem().getIdItem()==20&&p.validarPonderaciones());
        p.eliminarLogicamente();ok(error(()->g.modificar(cambio)).getCodigo()==CodigoError.NO_ENCONTRADO);ok(escrituras[0]==2);
        System.out.println("OK: "+pruebas+" comprobaciones de CU022 con DAO simulados.");
    }
}
