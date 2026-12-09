package ar.edu.utn.grupo27.evaluaciones.dto;

/** CU017: el código de competencia identifica la relación, no su nombre. */
public record FactorAltaDTO(String codigo, String nombre, String descripcion,
                            Integer nroOrden, String codigoCompetencia) {}
