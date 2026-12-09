package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCuestionario;
import ar.edu.utn.grupo27.evaluaciones.gestores.*;
import java.math.*;
import java.time.*;
import java.util.*;
public final class VerificarCU026 {
    static int n;
    private static void exigir(boolean v){if(!v)throw new AssertionError("Comprobación "+(n+1));n++;}
    private static void rechazar(Runnable r){try{r.run();throw new AssertionError("Debió rechazar");}catch(IllegalArgumentException e){n++;}}
    private static PreguntaEvaluacion pregunta(int p,String valor){var w=new BigDecimal(valor);return new PreguntaEvaluacion(p,p,1,"Pregunta "+p,"Enunciado "+p,null,"Opción",List.of(new ItemRespuestaEvaluacion(p*10+1,1,1,"A",w),new ItemRespuestaEvaluacion(p*10+2,2,2,"B",BigDecimal.TEN.subtract(w))));}
    public static void main(String[] args){n=0;
        var t=OffsetDateTime.parse("2026-11-26T12:00:00Z");
        var f1=new FactorEvaluacion(1,1,"Factor 1",List.of(pregunta(1,"4.0001"),pregunta(2,"2"),pregunta(3,"3")));
        var f2=new FactorEvaluacion(2,2,"Factor 2",List.of(pregunta(4,"4"),pregunta(5,"4"),pregunta(6,"5")));
        var m=new ModeloEvaluacion(1,1,t,"Instrucciones",60,7,3,3,List.of(new CompetenciaEvaluacion(1,1,"Competencia",new BigDecimal("3.5"),List.of(f1,f2))));
        var selector=new SelectorPreguntasAleatorias(new Random(27));var combinaciones=new HashSet<List<Integer>>();
        for(int i=0;i<200;i++){var ps=selector.seleccionarPreguntas(m);var ids=ps.stream().map(PreguntaEvaluacion::idPreguntaEvaluacion).toList();exigir(ids.size()==4);exigir(new HashSet<>(ids).size()==4);exigir(ids.stream().filter(p->p<=3).count()==2);exigir(ids.stream().filter(p->p>=4).count()==2);combinaciones.add(ids);}
        exigir(combinaciones.size()>1);
        var calc=new CalculadorResultados();var respuestas=Map.of(1,11,2,21,4,41,5,51);var r=calc.calcular(m,respuestas).getFirst();
        exigir(r.factores().get(0).puntaje().equals(new BigDecimal("3.0001")));exigir(r.factores().get(1).puntaje().equals(new BigDecimal("4.0000")));exigir(r.puntaje().equals(new BigDecimal("3.5000")));
        rechazar(()->calc.calcular(m,Map.of(1,11,4,41,5,51)));rechazar(()->calc.calcular(m,Map.of(1,21,2,21,4,41,5,51)));rechazar(()->calc.calcular(m,Map.of(1,11,2,21,4,41,5,51,999,999)));
        rechazar(()->calc.calcular(m,Map.of(1,11,2,21,3,31,4,41,5,51)));
        exigir(PoliticaAccesoCuestionario.validar(EstadoCuestionario.ACTIVO,t,null,t.plusDays(7),7,60,0,3,true)==EstadoCuestionario.ACTIVO);
        exigir(PoliticaAccesoCuestionario.validar(EstadoCuestionario.ACTIVO,t,null,t.plusDays(7).plusNanos(1),7,60,0,3,true)==EstadoCuestionario.SIN_CONTESTAR);
        exigir(PoliticaAccesoCuestionario.validar(EstadoCuestionario.EN_PROCESO,t,t,t.plusMinutes(60),7,60,2,3,true)==EstadoCuestionario.EN_PROCESO);
        exigir(PoliticaAccesoCuestionario.validar(EstadoCuestionario.EN_PROCESO,t,t,t.plusMinutes(60).plusNanos(1),7,60,1,3,false)==EstadoCuestionario.INCOMPLETO);
        exigir(PoliticaAccesoCuestionario.validar(EstadoCuestionario.EN_PROCESO,t,t,t.plusMinutes(1),7,60,3,3,true)==EstadoCuestionario.INCOMPLETO);
        exigir(PoliticaAccesoCuestionario.validar(EstadoCuestionario.EN_PROCESO,t,t,t.plusMinutes(1),7,60,3,3,false)==EstadoCuestionario.EN_PROCESO);
        exigir(PoliticaAccesoCuestionario.validar(EstadoCuestionario.COMPLETO,t,t,t.plusDays(8),7,60,3,3,true)==EstadoCuestionario.COMPLETO);
        System.out.println("CU026: "+n+" comprobaciones superadas (selección, cálculo y plazos; sin BD).");
    }
}
