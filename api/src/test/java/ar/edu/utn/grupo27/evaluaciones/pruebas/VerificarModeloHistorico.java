package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
public class VerificarModeloHistorico {
    private static int n;
    private static void ok(boolean v,String nombre){if(!v)throw new AssertionError(nombre);n++;System.out.println("OK: "+nombre);}
    private static void rechazar(Runnable r,String nombre){try{r.run();}catch(IllegalArgumentException|UnsupportedOperationException e){ok(true,nombre);return;}throw new AssertionError(nombre);}
    public static void main(String[] args){
        n=0;
        var i1=new ItemRespuestaEvaluacion(0,1,1,"No",BigDecimal.ZERO);
        var i2=new ItemRespuestaEvaluacion(0,2,2,"Sí",BigDecimal.TEN);
        var items=new ArrayList<>(List.of(i1,i2));
        var p1=new PreguntaEvaluacion(0,1,1,"P1","Texto original",null,"Escala",items);
        var p2=new PreguntaEvaluacion(0,2,1,"P2","Otro texto",null,"Escala",items);
        items.clear(); ok(p1.items().size()==2,"Copia defensiva de ítems");
        rechazar(()->p1.items().clear(),"Ítems inmutables");
        rechazar(()->new PreguntaEvaluacion(0,1,1,"P","T",null,"E",List.of(i1)),"Rechazar ítems insuficientes");
        rechazar(()->new PreguntaEvaluacion(0,1,1,"P","T",null,"E",List.of(i1,i1)),"Rechazar ítem duplicado");
        rechazar(()->new PreguntaEvaluacion(0,1,1,"P","T",null,"E",List.of(i1,new ItemRespuestaEvaluacion(0,2,2,"Sí",BigDecimal.ONE))),"Rechazar suma distinta de diez");
        rechazar(()->new FactorEvaluacion(0,1,"F",List.of(p1)),"Rechazar factor con una pregunta");
        rechazar(()->new FactorEvaluacion(0,1,"F",List.of(p1,p1)),"Rechazar preguntas repetidas");
        var f=new FactorEvaluacion(0,1,"F",List.of(p1,p2));
        var c=new CompetenciaEvaluacion(0,1,"C",new BigDecimal("6.0000"),List.of(f));
        rechazar(()->new CompetenciaEvaluacion(0,1,"C",BigDecimal.ZERO,List.of()),"Rechazar competencia sin factores");
        var m=new ModeloEvaluacion(0,1,OffsetDateTime.now(),"Instrucciones",60,7,3,4,List.of(c));
        ok(m.competencias().getFirst().factores().getFirst().preguntas().getFirst().enunciado().equals("Texto original"),"Lectura del modelo completo");
        rechazar(()->new ModeloEvaluacion(0,1,OffsetDateTime.now(),"I",60,7,0,4,List.of(c)),"Rechazar parámetros inválidos");
        var comp=new Competencia(1,"C","C",null,TipoCompetencia.TECNICA,false);
        var bueno=new Factor(1,"F1","F1",null,1,false,comp);
        var malo=new Factor(2,"F2","F2",null,2,false,comp);
        var opcion=new OpcionRespuesta(1,"E",null,false);
        bueno.cargarPreguntas(List.of(new Pregunta(1,"P1","T1",null,false,bueno,opcion),new Pregunta(2,"P2","T2",null,false,bueno,opcion)));
        malo.cargarPreguntas(List.of(new Pregunta(3,"P3","T3",null,false,malo,opcion)));
        comp.cargarFactores(List.of(malo,bueno));ok(comp.tieneFactoresEvaluables(),"Basta un factor evaluable");
        comp.cargarFactores(List.of(malo));ok(!comp.tieneFactoresEvaluables(),"Rechazar competencia sin factor evaluable");
        System.out.println("MODELO HISTORICO OK: "+n+" comprobaciones");
    }
}
