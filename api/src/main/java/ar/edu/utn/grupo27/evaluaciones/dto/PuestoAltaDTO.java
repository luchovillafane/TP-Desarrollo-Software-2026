package ar.edu.utn.grupo27.evaluaciones.dto;

import java.math.BigDecimal;
import java.util.List;

/** CU009: datos del puesto y sus requisitos de competencia. */
public record PuestoAltaDTO(String codigo, String nombre, String descripcion,
                            String empresa, List<Requisito> requisitos) {
    public record Requisito(String codigoCompetencia, BigDecimal puntajeMinimo) {}
}
