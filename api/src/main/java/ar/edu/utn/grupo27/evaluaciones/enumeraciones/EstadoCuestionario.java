package ar.edu.utn.grupo27.evaluaciones.enumeraciones;

/** Valores persistidos como texto en PostgreSQL mediante name(). */
public enum EstadoCuestionario {
    ACTIVO,
    EN_PROCESO,
    COMPLETO,
    INCOMPLETO,
    SIN_CONTESTAR,
    CANCELADO
}
