package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.BiFunction;

public final class VerificarOrdenMerito {
    private int pruebas;
    private static final OffsetDateTime FECHA=OffsetDateTime.parse("2026-08-01T12:00:00Z");
    private final Puesto puesto=new Puesto(1,"P01","ANALISTA",null,false,new Empresa(1,"EMPRESA",true));
    private final Competencia a=new Competencia(1,"A","COMUNICACIÓN",null,TipoCompetencia.ACTITUDINAL,false);
    private final Competencia b=new Competencia(2,"B","ANÁLISIS",null,TipoCompetencia.TECNICA,false);
    private final ProcesoEvaluacion e1=proceso(1), e2=proceso(2);
    private final Consultor consultor=new Consultor(1,"CONSULTOR","PEREZ","ANA",null,true);
    private final List<Cuestionario> qs=new ArrayList<>();
    private final Map<Integer,List<ResultadoCompetencia>> rs=new HashMap<>();
    private final List<Integer> leidos=new ArrayList<>();
    private final GeneradorReportes gr;
    private List<ProcesoEvaluacion> evaluaciones=List.of(e1,e2);
    private String[] filtros;
    private VerificarOrdenMerito(EjecutorTransaccional tx){
        puesto.cargarRequisitos(List.of(new RequisitoCompetenciaPuesto(1,bd("6"),puesto,a),new RequisitoCompetenciaPuesto(2,bd("6"),puesto,b)));
        agregar(1,1,e1,EstadoCuestionario.COMPLETO,"9","9");agregar(2,2,e1,EstadoCuestionario.COMPLETO,"7","8");agregar(3,3,e1,EstadoCuestionario.COMPLETO,"8","7");agregar(4,4,e1,EstadoCuestionario.COMPLETO,"6","6");agregar(5,5,e1,EstadoCuestionario.COMPLETO,"8","5");agregar(6,6,e1,EstadoCuestionario.INCOMPLETO,null,null);agregar(7,7,e1,EstadoCuestionario.SIN_CONTESTAR,null,null);agregar(8,8,e1,EstadoCuestionario.CANCELADO,null,null);agregar(9,1,e2,EstadoCuestionario.COMPLETO,"9.001","9");
        var pd=dao(PuestoDAO.class,(m,x)->switch(m){case "buscar"->{filtros=new String[]{(String)x[0],(String)x[1],(String)x[2]};yield List.of(puesto);}case "buscarPorId"->(int)x[0]==1?puesto:null;default->throw new AssertionError("Operación no prevista "+m);});
        var ed=dao(ProcesoEvaluacionDAO.class,(m,x)->{if(!m.equals("buscarPorPuesto"))throw new AssertionError(m);return evaluaciones;});
        var qd=dao(CuestionarioDAO.class,(m,x)->switch(m){case "buscarPorPuesto"->List.copyOf(qs);case "buscarPorProcesos"->{var ids=((List<?>)x[0]).stream().map(p->((ProcesoEvaluacion)p).getIdProcesoEvaluacion()).toList();yield qs.stream().filter(q->ids.contains(q.getProcesoEvaluacion().getIdProcesoEvaluacion())).toList();}default->throw new AssertionError(m);});
        var rd=dao(ResultadoCompetenciaDAO.class,(m,x)->{if(!m.equals("buscarPorCuestionario"))throw new AssertionError(m);var q=(Cuestionario)x[0];leidos.add(q.getIdCuestionario());return rs.get(q.getIdCuestionario());});
        gr=new GeneradorReportes(pd,ed,qd,rd,dao(ModeloEvaluacionDAO.class,(m,x)->null),tx);
    }
    private ProcesoEvaluacion proceso(int id){return new ProcesoEvaluacion(id,FECHA,"EVALUACIÓN "+id,FECHA,FECHA.plusDays(10),EstadoProcesoEvaluacion.FINALIZADO,null,puesto);}
    private static BigDecimal bd(String s){return new BigDecimal(s);}
    private void agregar(int id,int cid,ProcesoEvaluacion p,EstadoCuestionario estado,String pa,String pb){
        var c=new Candidato(cid,"C"+cid,"APELLIDO "+cid,"NOMBRE",TipoDocumento.DNI,"1234"+cid,null,null,null,null,null,false);
        var q=new Cuestionario(id,"CLAVE"+id,estado,FECHA,estado==EstadoCuestionario.SIN_CONTESTAR?null:FECHA.plusHours(1),estado==EstadoCuestionario.COMPLETO?FECHA.plusHours(2):null,FECHA.plusHours(3),5,5,p,c);
        q.cargarAccesos(List.of());qs.add(q);
        if(pa!=null)rs.put(id,List.of(new ResultadoCompetencia(id*10,bd("6"),bd(pa),q,a),new ResultadoCompetencia(id*10+1,bd("6"),bd(pb),q,b)));
    }
    private static <T>T dao(Class<T> t,BiFunction<String,Object[],Object> f){return t.cast(Proxy.newProxyInstance(t.getClassLoader(),new Class<?>[]{t},(o,m,args)->f.apply(m.getName(),args)));}
    private void ok(boolean condicion,String nombre){if(!condicion)throw new AssertionError(nombre);pruebas++;System.out.println("OK: "+nombre);}
    private void error(CodigoError c,Runnable r,String nombre){try{r.run();throw new AssertionError("No rechazó: "+nombre);}catch(ExcepcionNegocio e){ok(e.getCodigo()==c,nombre);}}
    private void ejecutar(){
        error(CodigoError.VALIDACION,()->gr.buscarPuestos(" ",null,""),"criterios vacíos");
        error(CodigoError.VALIDACION,()->gr.buscarPuestos("X".repeat(51),"",""),"límite de código");
        var p=gr.buscarPuestos(" p01 ","analista","empresa").getFirst();
        ok(Arrays.equals(filtros,new String[]{"P01","ANALISTA","EMPRESA"}),"normalización y tres filtros");
        ok(p.getCantidadCandidatos()==8,"candidatos distintos entre evaluaciones");
        ok(p.getEvaluacionesCompletas()==6,"completos incluyen no aprobados");
        var es=gr.obtenerEvaluaciones(1);ok(es.size()==2&&es.get(0).getCantidadCandidatos()==8&&es.get(1).getCantidadCandidatos()==1,"evaluaciones y candidatos por evaluación");
        error(CodigoError.NO_ENCONTRADO,()->gr.obtenerEvaluaciones(99),"puesto inexistente");
        evaluaciones=List.of();ok(gr.obtenerEvaluaciones(1).isEmpty(),"puesto sin evaluaciones");evaluaciones=List.of(e1,e2);
        error(CodigoError.VALIDACION,()->gr.generarOrdenMerito(1,List.of(),consultor),"selección vacía");
        error(CodigoError.VALIDACION,()->gr.generarOrdenMerito(1,List.of(99),consultor),"evaluación ajena");
        error(CodigoError.VALIDACION,()->gr.generarOrdenMerito(1,List.of(1),null),"consultor ausente");
        leidos.clear();var r=gr.generarOrdenMerito(1,List.of(1,1),consultor);
        ok(r.getCantidadAprobados()==4&&r.getCantidadNoAprobados()==1&&r.getCantidadSinCompletar()==3,"tres grupos, selección deduplicada");
        ok(r.getAprobados().stream().map(x->x.getPosicion()).toList().equals(List.of(1,2,2,4)),"empate 1,2,2,4");
        ok(r.getAprobados().stream().map(x->x.getPuntajeTotal().toPlainString()).toList().equals(List.of("9.00","7.50","7.50","6.00")),"medias y presentación");
        ok(r.getNoAprobados().getFirst().getPosicion()==null&&r.getNoAprobados().getFirst().getPuntajeTotal().compareTo(bd("6.50"))==0,"no aprobado sin posición aunque promedio supera mínimo");
        ok(r.getSinCompletar().stream().allMatch(x->x.getPuntajeTotal()==null&&x.getPosicion()==null),"sin puntaje ni posición para no completos");
        ok(r.getSinCompletar().stream().map(x->x.getEstadoCuestionario()).distinct().count()==3,"conservar estados originales");
        ok(leidos.equals(List.of(1,2,3,4,5)),"consultar resultados solo de completos");
        ok(r.getEmitidoPor().equals("PEREZ, ANA")&&r.getEmpresa().equals("EMPRESA")&&r.getFechaHoraEmision()!=null,"encabezado desde contexto");
        var todos=gr.generarOrdenMerito(1,List.of(1,2),consultor);
        ok(todos.getCantidadAprobados()==5&&todos.getAprobados().getFirst().getIdCuestionario()==9,"una fila por cuestionario en múltiples evaluaciones");
        ok(todos.getAprobados().get(0).getPuntajeTotal().equals(todos.getAprobados().get(1).getPuntajeTotal())&&todos.getAprobados().get(1).getPosicion()==2,"orden exacto incluso con igual redondeo");
        ok(todos.getAprobados().getFirst().getIdProcesoEvaluacion()==2,"identidad de evaluación");
        var original=rs.get(1);rs.put(1,List.of(original.getFirst()));error(CodigoError.CONSISTENCIA,()->gr.generarOrdenMerito(1,List.of(1),consultor),"resultado faltante bloquea reporte");
        rs.put(1,List.of(original.getFirst(),original.getFirst()));error(CodigoError.CONSISTENCIA,()->gr.generarOrdenMerito(1,List.of(1),consultor),"resultado duplicado bloquea reporte");
        rs.put(1,List.of(new ResultadoCompetencia(100,bd("5"),bd("9"),qs.getFirst(),a),original.get(1)));error(CodigoError.CONSISTENCIA,()->gr.generarOrdenMerito(1,List.of(1),consultor),"mínimo histórico distinto bloquea reporte");rs.put(1,original);
        puesto.cargarRequisitos(List.of());error(CodigoError.CONSISTENCIA,()->gr.generarOrdenMerito(1,List.of(1),consultor),"puesto sin requisitos bloquea reporte");
    }
    public static int verificar(EjecutorTransaccional tx){var v=new VerificarOrdenMerito(tx);v.ejecutar();System.out.println("CU028: "+v.pruebas+" comprobaciones OK");return v.pruebas;}
}
