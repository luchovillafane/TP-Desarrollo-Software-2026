package ar.edu.utn.grupo27.evaluaciones.dto;

import java.util.List;

/** CU006: resultado confirmado de una importación, sin datos personales. */
public record ImportacionCandidatosDTO(int idImportacion, int cantidadCreados,
        int cantidadActualizados, int cantidadEliminados, int cantidadRechazados,
        List<Rechazo> rechazos) {
    public record Rechazo(int nroFila, String motivo) {}
}
