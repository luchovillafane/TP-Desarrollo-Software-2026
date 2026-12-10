package ar.edu.utn.grupo27.evaluaciones.gestores;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import java.util.*;
import java.security.SecureRandom;
@org.springframework.stereotype.Component
public final class SelectorPreguntasAleatorias implements EstrategiaSeleccionPreguntas {
    private final Random azar;
    public SelectorPreguntasAleatorias(){this(new SecureRandom());}
    public SelectorPreguntasAleatorias(Random azar){this.azar=Objects.requireNonNull(azar);}
    public List<PreguntaEvaluacion> seleccionarDosPorFactor(FactorEvaluacion f){
        var lista=new ArrayList<>(f.preguntas()); Collections.shuffle(lista,azar); return List.copyOf(lista.subList(0,2));
    }
    @Override public List<PreguntaEvaluacion> seleccionarPreguntas(ModeloEvaluacion m){
        var lista=new ArrayList<PreguntaEvaluacion>();
        for(var c:m.competencias())for(var f:c.factores())lista.addAll(seleccionarDosPorFactor(f));
        Collections.shuffle(lista,azar); return List.copyOf(lista);
    }
}
