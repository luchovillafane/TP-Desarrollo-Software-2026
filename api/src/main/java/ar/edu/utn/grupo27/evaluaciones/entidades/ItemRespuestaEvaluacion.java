package ar.edu.utn.grupo27.evaluaciones.entidades;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

public record ItemRespuestaEvaluacion(int idItemRespuestaEvaluacion, int idItem, int ordenVisualizacion, String descripcion, BigDecimal ponderacion) {
    public ItemRespuestaEvaluacion {
        Dominio.id(idItemRespuestaEvaluacion); Dominio.positivo(idItem,"item"); Dominio.positivo(ordenVisualizacion,"orden");
        Dominio.texto(descripcion,0,true,"descripcion"); Dominio.puntaje(ponderacion);
    }
}
