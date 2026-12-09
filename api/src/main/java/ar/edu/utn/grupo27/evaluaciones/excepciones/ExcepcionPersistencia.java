package ar.edu.utn.grupo27.evaluaciones.excepciones;

import java.util.Objects;

/** La causa original queda disponible internamente; nunca serializar esta excepción. */
public final class ExcepcionPersistencia extends RuntimeException {
    private final CodigoError codigo;
    private final String sqlState;
    ExcepcionPersistencia(CodigoError codigo, String sqlState, Throwable causa) {
        super(Objects.requireNonNull(codigo).getMensaje(), Objects.requireNonNull(causa));
        this.codigo = codigo;
        this.sqlState = sqlState;
    }
    public CodigoError getCodigo() { return codigo; }
    public String getMensajePublico() { return codigo.getMensaje(); }
    /** Solo para diagnóstico interno. */
    public String getSqlState() { return sqlState; }
}
