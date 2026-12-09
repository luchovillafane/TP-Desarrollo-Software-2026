package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.CalculadorResultados;
import java.math.*;
import java.time.*;
import java.util.*;
/** Ensayo puro: mismos valores que genera CU026, consumidos por CU028. */
public final class VerificarIntegracionMerito {
    private static int n;
    private static final OffsetDateTime T=OffsetDateTime.parse("2026-11-26T12:00:00Z");
    private static BigDecimal b(String s){return new BigDecimal(s);}
    private static void ok(boolean v,String m){if(!v)throw new AssertionError(m);n++;System.out.println("OK: "+m);}
    private static void rechazar(Runnable r,String m){try{r.run();}catch(IllegalArgumentException|IllegalStateException ex){ok(true,m);return;}throw new AssertionError(m);}
    private static PreguntaEvaluacion pregunta(int id,String peso){return new PreguntaEvaluacion(id,id,1,"P"+id,"Enunciado "+id,null,"Escala",List.of(new ItemRespuestaEvaluacion(id*10+1,1,1,"A",b(peso)),new ItemRespuestaEvaluacion(id*10+2,2,2,"B",BigDecimal.TEN.subtract(b(peso)))));}
    public static int verificar(){n=0;
        var puesto=new Puesto(1,"P1","ANALISTA",null,false,new Empresa(1,"EMPRESA",true));
        var c=new Competencia(1,"C1","COMUNICACION",null,TipoCompetencia.TECNICA,false);
        var f1=new Factor(1,"F1","CLARIDAD",null,1,false,c);var f2=new Factor(2,"F2","ESCUCHA",null,2,false,c);
        puesto.cargarRequisitos(List.of(new RequisitoCompetenciaPuesto(1,b("8"),puesto,c)));
        var proceso=new ProcesoEvaluacion(1,T,"NUEVA",T,null,EstadoProcesoEvaluacion.EN_CURSO,null,puesto);
        var viejo=new ProcesoEvaluacion(2,T,"ANTERIOR",T,null,EstadoProcesoEvaluacion.EN_CURSO,null,puesto);
        var candidato=new Candidato(1,"C1","APELLIDO","NOMBRE",TipoDocumento.DNI,"1234",null,null,null,null,null,false);
        var q=new Cuestionario(1,"X",EstadoCuestionario.COMPLETO,T,T,T,T,3,4,proceso,candidato);
        var q2=new Cuestionario(2,"X",EstadoCuestionario.COMPLETO,T,T,T,T,3,4,viejo,candidato);
        var q3=new Cuestionario(3,"X",EstadoCuestionario.ACTIVO,T,null,null,T,3,4,proceso,candidato);
        var h1=new FactorEvaluacion(11,1,"CLARIDAD",List.of(pregunta(1,"4.0001"),pregunta(2,"2")));
        var h2=new FactorEvaluacion(12,2,"ESCUCHA",List.of(pregunta(3,"4"),pregunta(4,"4")));
        var hc=new CompetenciaEvaluacion(10,1,"COMUNICACION",b("3.5"),List.of(h1,h2));
        var modelo=new ModeloEvaluacion(1,1,T,"I",60,7,3,4,List.of(hc));var modelos=Map.of(1,modelo);
        var calculado=new CalculadorResultados().calcular(modelo,Map.of(1,11,2,21,3,31,4,41)).getFirst();
        var rc=new ResultadoCompetencia(1,hc.puntajeMinimo(),calculado.puntaje(),q,c);
        var rf1=new ResultadoFactor(1,calculado.factores().get(0).puntaje(),rc,f1);var rf2=new ResultadoFactor(2,calculado.factores().get(1).puntaje(),rc,f2);
        rc.cargarResultadosFactores(List.of(rf1,rf2));var fila=new FilaOrdenMerito(q,List.of(rc));
        var anterior=new FilaOrdenMerito(q2,List.of(new ResultadoCompetencia(2,b("8"),b("9"),q2,c)));
        var activo=new FilaOrdenMerito(q3,List.of());
        var orden=new OrdenMerito(puesto,T,"Orden",List.of(fila,anterior,activo),modelos);orden.ordenarCandidatos();
        ok(orden.getCantidadAprobados()==2,"Aprobación histórica y heredada");
        ok(fila.getPuntajeTotal().compareTo(b("3.5"))==0,"Puntaje CU026 sin recalificar");
        ok(fila.getPosicion()==2&&anterior.getPosicion()==1,"Ranking entre procesos");
        ok(orden.getCantidadSinCompletar()==1&&activo.getPuntajeTotal()==null&&activo.getPosicion()==null,"Activo sin puntaje");
        ok(rf1.getPuntajeObtenido().compareTo(b("3.0001"))==0,"Admite diferencia legítima de redondeo de factores");
        rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(fila)),"Sin historia no se aceptan mínimos distintos");
        var mal=new ResultadoCompetencia(3,b("8"),b("3.5"),q,c);mal.cargarResultadosFactores(List.of(new ResultadoFactor(3,b("3"),mal,f1),new ResultadoFactor(4,b("4"),mal,f2)));
        rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(new FilaOrdenMerito(q,List.of(mal))),modelos),"Mínimo manipulado rechazado");
        rc.cargarResultadosFactores(List.of(rf1));rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(fila),modelos),"Factor faltante rechazado");
        rc.cargarResultadosFactores(List.of(rf1,rf1));rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(fila),modelos),"Factor repetido rechazado");
        rc.cargarResultadosFactores(List.of(rf1,new ResultadoFactor(5,b("8"),rc,f2)));rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(fila),modelos),"Puntaje incompatible rechazado");
        rc.cargarResultadosFactores(List.of(rf1,rf2));
        var ajeno=new ModeloEvaluacion(3,2,T,"I",60,7,3,4,List.of(hc));rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(fila),Map.of(1,ajeno)),"Modelo ajeno rechazado");
        rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(fila,fila),modelos),"Cuestionario duplicado rechazado");
        puesto.cargarRequisitos(List.of());ok(new OrdenMerito(puesto,T,"Orden",List.of(fila),modelos).getCantidadAprobados()==1,"Cambio de catálogo no altera evaluación histórica");
        rechazar(()->new OrdenMerito(puesto,T,"Orden",List.of(anterior)),"Legado sin requisitos rechazado");
        System.out.println("E8.10: "+n+" comprobaciones OK");return n;
    }
    public static void main(String[] args){verificar();}
}
