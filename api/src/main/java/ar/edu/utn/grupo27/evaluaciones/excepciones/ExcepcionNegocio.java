package ar.edu.utn.grupo27.evaluaciones.excepciones;

import java.util.List;
import java.util.Objects;

/** Fallo de negocio explícito. El futuro controlador debe exponer solo código,
 * mensaje público y errores de campo definidos por el gestor. */
public final class ExcepcionNegocio extends RuntimeException {
    private final CodigoError codigo;
    private final List<ErrorCampo> errores;

    public ExcepcionNegocio(CodigoError codigo) { this(codigo, List.of()); }
    public ExcepcionNegocio(CodigoError codigo, List<ErrorCampo> errores) {
        super(Objects.requireNonNull(codigo).getMensaje());
        this.codigo = codigo;
        this.errores = List.copyOf(errores);
    }
    public CodigoError getCodigo() { return codigo; }
    public String getMensajePublico() { return codigo.getMensaje(); }
    public List<ErrorCampo> getErrores() { return errores; }
}
