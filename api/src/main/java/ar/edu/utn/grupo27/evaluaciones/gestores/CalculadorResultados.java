package ar.edu.utn.grupo27.evaluaciones.gestores;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import java.math.*;
import java.util.*;
/** Las ponderaciones se recuperan del modelo, nunca del cliente. */
public final class CalculadorResultados {
    public record FactorCalculado(FactorEvaluacion factor,BigDecimal puntaje){}
    public record CompetenciaCalculada(CompetenciaEvaluacion competencia,BigDecimal puntaje,List<FactorCalculado> factores){}
    public List<CompetenciaCalculada> calcular(ModeloEvaluacion m,Map<Integer,Integer> selecciones){
        var salida=new ArrayList<CompetenciaCalculada>();var usadas=new HashSet<Integer>();
        for(var c:m.competencias()){
            var fs=new ArrayList<FactorCalculado>();var total=BigDecimal.ZERO;
            for(var f:c.factores()){
                var suma=BigDecimal.ZERO;int cantidad=0;
                for(var p:f.preguntas())if(selecciones.containsKey(p.idPreguntaEvaluacion())){
                    int id=selecciones.get(p.idPreguntaEvaluacion());
                    var item=p.items().stream().filter(i->i.idItemRespuestaEvaluacion()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Ítem ajeno"));
                    if(!usadas.add(p.idPreguntaEvaluacion()))throw new IllegalArgumentException("Pregunta repetida");
                    suma=suma.add(item.ponderacion());cantidad++;
                }
                if(cantidad!=2)throw new IllegalArgumentException("Se requieren dos respuestas por factor");
                var exacto=suma.divide(BigDecimal.valueOf(2));total=total.add(exacto);
                fs.add(new FactorCalculado(f,exacto.setScale(4,RoundingMode.HALF_UP)));
            }
            salida.add(new CompetenciaCalculada(c,total.divide(BigDecimal.valueOf(fs.size()),4,RoundingMode.HALF_UP),List.copyOf(fs)));
        }
        if(!usadas.equals(selecciones.keySet()))throw new IllegalArgumentException("Preguntas ajenas al modelo");
        return List.copyOf(salida);
    }
}
