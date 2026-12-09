package ar.edu.utn.grupo27.evaluaciones.dto;

import java.util.List;

/** Datos de salida para consultar una opción y sus ítems ordenados. */
public record OpcionRespuestaDetalleDTO(int idOpcionRespuesta, String nombre,
        String descripcion, List<ItemRespuestaDTO> items) {}
