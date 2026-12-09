package ar.edu.utn.grupo27.evaluaciones.entidades;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

public record PreguntaEvaluacion(int idPreguntaEvaluacion, int idPregunta, int idOpcionRespuesta, String nombre, String enunciado, String descripcion, String nombreOpcionRespuesta, List<ItemRespuestaEvaluacion> items) {
    public PreguntaEvaluacion {
        Dominio.id(idPreguntaEvaluacion); Dominio.positivo(idPregunta,"pregunta"); Dominio.positivo(idOpcionRespuesta,"opcion");
        Dominio.texto(nombre,150,true,"nombre"); Dominio.texto(enunciado,2000,true,"enunciado"); Dominio.texto(descripcion,2000,false,"descripcion"); Dominio.texto(nombreOpcionRespuesta,150,true,"opcion");
        items=List.copyOf(items);
        if(items.size()<2 || items.stream().map(ItemRespuestaEvaluacion::idItem).distinct().count()!=items.size() || items.stream().map(ItemRespuestaEvaluacion::ordenVisualizacion).distinct().count()!=items.size() || items.stream().map(ItemRespuestaEvaluacion::ponderacion).reduce(BigDecimal.ZERO,BigDecimal::add).compareTo(BigDecimal.TEN)!=0) throw new IllegalArgumentException("Items históricos inválidos");
    }
    public List<ItemRespuestaEvaluacion> obtenerItems(){return items;}
}
