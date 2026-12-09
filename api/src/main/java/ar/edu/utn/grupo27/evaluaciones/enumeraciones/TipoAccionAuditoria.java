package ar.edu.utn.grupo27.evaluaciones.enumeraciones;

/** Valores persistidos como texto en PostgreSQL mediante name(). */
public enum TipoAccionAuditoria {
    ALTA,
    MODIFICACION,
    BAJA_LOGICA,
    GENERACION_CUESTIONARIO,
    EXPORTACION_RESULTADOS
}
