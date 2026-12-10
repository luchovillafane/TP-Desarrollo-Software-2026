package ar.edu.utn.grupo27.evaluaciones.dto;

import java.util.List;

/** Datos de entrada del CU029; los identificadores los genera la base de datos. */
public record OpcionRespuestaAltaDTO(String nombre, String descripcion, List<Item> items) {
    public record Item(Integer ordenVisualizacion, String descripcion) {}
}
