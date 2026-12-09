package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorPreguntas;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAuditoria;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import java.lang.reflect.*;
import java.time.*;
import java.util.*;

public class VerificarBajaPregunta {
    static int pruebas;
    static void ok(boolean v){if(!v)throw new AssertionError("Comprobación "+(pruebas+1));pruebas++;}
    static <T> T dao(Class<T> t, InvocationHandler h){return t.cast(Proxy.newProxyInstance(t.getClassLoader(),new Class<?>[]{t},h));}
    static ExcepcionNegocio error(Runnable r){try{r.run();throw new AssertionError("Se esperaba excepción");}catch(ExcepcionNegocio e){return e;}}
    public static void ejecutar(EjecutorTransaccional tx){
        pruebas=0;
        var c=new Competencia(1,"C1","Comunicación",null,TipoCompetencia.ACTITUDINAL,false);
        var f=new Factor(2,"F2","Escucha",null,1,false,c);
        var o=new OpcionRespuesta(3,"Frecuencia",null,false);
        var p=new Pregunta(42,"ORIGINAL","¿ORIGINAL?",null,false,f,o);
        var otra=new Pregunta(43,"OTRA","¿OTRA?",null,false,f,o);
        var consultor=new Consultor(1,"CONSULTOR","Apellido","Nombre",null,true);
        var inactivo=new Consultor(2,"INACTIVO","Apellido","Nombre",null,false);
        var acciones=new ArrayList<String>();var registros=new ArrayList<RegistroAuditoria>();boolean[] fallaBaja={false},fallaAuditoria={false};
        var pd=dao(PreguntaDAO.class,(obj,m,a)->switch(m.getName()){
            case "buscarPorId" -> (int)a[0]==42?p:(int)a[0]==43?otra:null;
            case "eliminar" -> {acciones.add("baja");if(fallaBaja[0])throw new IllegalStateException("Fallo de baja simulado");((Pregunta)a[0]).eliminarLogicamente();yield null;}
            default -> throw new AssertionError(m);});
        var aud=new ServicioAuditoria(r->{acciones.add("auditoría");if(fallaAuditoria[0])throw new IllegalStateException("Fallo de auditoría simulado");registros.add(r);});
        var g=new GestorPreguntas(pd,dao(CompetenciaDAO.class,(obj,m,a)->{throw new AssertionError(m);}),dao(FactorDAO.class,(obj,m,a)->{throw new AssertionError(m);}),tx,dao(OpcionRespuestaDAO.class,(obj,m,a)->{throw new AssertionError(m);}),aud);
        ok(error(()->g.eliminar(42,null)).getCodigo()==CodigoError.VALIDACION);
        ok(error(()->g.eliminar(42,inactivo)).getCodigo()==CodigoError.VALIDACION);
        ok(error(()->g.eliminar(0,consultor)).getCodigo()==CodigoError.NO_ENCONTRADO);
        ok(error(()->g.eliminar(99,consultor)).getCodigo()==CodigoError.NO_ENCONTRADO);
        ok(acciones.isEmpty()&&registros.isEmpty()&&!p.isEliminado());
        var antes=OffsetDateTime.now(ZoneOffset.UTC);g.eliminar(42,consultor);var despues=OffsetDateTime.now(ZoneOffset.UTC);
        ok(p.isEliminado()&&!otra.isEliminado());ok(acciones.equals(List.of("baja","auditoría")));ok(registros.size()==1);
        var r=registros.getFirst();ok(r.getAccion()==TipoAccionAuditoria.BAJA_LOGICA);ok(r.getIdEntidadAfectada()==42&&r.getEntidadAfectada().equals("Pregunta"));ok(r.getConsultor()==consultor);ok(!r.getFechaHora().isBefore(antes)&&!r.getFechaHora().isAfter(despues));
        ok(error(()->g.eliminar(42,consultor)).getCodigo()==CodigoError.NO_ENCONTRADO);ok(registros.size()==1&&acciones.size()==2);
        fallaBaja[0]=true;try{g.eliminar(43,consultor);throw new AssertionError("No propagó fallo de baja");}catch(IllegalStateException e){ok(e.getMessage().equals("Fallo de baja simulado"));}ok(!otra.isEliminado()&&registros.size()==1&&acciones.getLast().equals("baja"));
        fallaBaja[0]=false;fallaAuditoria[0]=true;try{g.eliminar(43,consultor);throw new AssertionError("No propagó fallo de auditoría");}catch(IllegalStateException e){ok(e.getMessage().equals("Fallo de auditoría simulado"));}ok(registros.size()==1&&acciones.getLast().equals("auditoría"));
        // El doble de transacciones no revierte objetos en memoria: rollback real pendiente.
        System.out.println("OK: "+pruebas+" comprobaciones de CU023 con DAO simulados.");
    }
}
