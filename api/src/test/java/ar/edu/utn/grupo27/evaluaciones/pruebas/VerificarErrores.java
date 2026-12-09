package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.excepciones.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VerificarErrores {
    static int total;
    static void ok(boolean condicion, String nombre) {
        if (!condicion) throw new AssertionError(nombre);
        total++;
        System.out.println("OK: " + nombre);
    }
    static void comprobar(String estado, boolean escritura, CodigoError esperado) {
        var sql = new SQLException("SQL y datos privados no publicables", estado);
        var causa = new RuntimeException("mensaje interno", sql);
        var ex = TraductorPersistencia.traducir(causa, escritura);
        ok(ex.getCodigo() == esperado && java.util.Objects.equals(ex.getSqlState(), estado)
            && ex.getCause() == causa && !ex.getMensajePublico().contains("privados")
            && !ex.getMessage().contains("interno"), "SQLSTATE " + estado + " escritura=" + escritura);
    }
    public static void main(String[] args) {
        comprobar("23505", true, CodigoError.DUPLICADO);
        comprobar("23502", true, CodigoError.DATO_OBLIGATORIO);
        comprobar("23503", true, CodigoError.REFERENCIA_INVALIDA);
        comprobar("23514", true, CodigoError.RESTRICCION_INTEGRIDAD);
        comprobar("22001", true, CodigoError.LONGITUD_EXCEDIDA);
        comprobar("22003", true, CodigoError.VALOR_INVALIDO);
        comprobar("40001", true, CodigoError.CONFLICTO_CONCURRENCIA);
        comprobar("40P01", true, CodigoError.CONFLICTO_CONCURRENCIA);
        comprobar("55P03", true, CodigoError.CONFLICTO_CONCURRENCIA);
        comprobar("57014", false, CodigoError.OPERACION_INTERRUMPIDA);
        comprobar("08006", false, CodigoError.BASE_NO_DISPONIBLE);
        comprobar("08006", true, CodigoError.RESULTADO_INCIERTO);
        comprobar("08007", true, CodigoError.RESULTADO_INCIERTO);
        comprobar("40003", true, CodigoError.RESULTADO_INCIERTO);
        comprobar("42601", false, CodigoError.ERROR_PERSISTENCIA);
        comprobar(null, true, CodigoError.ERROR_TRANSACCION);
        var lote = new SQLException("lote", "HY000");
        lote.setNextException(new SQLException("duplicado", "23505"));
        ok(TraductorPersistencia.traducir(lote, true).getCodigo() == CodigoError.DUPLICADO, "excepciones JDBC encadenadas");
        var a = new RuntimeException("a"); var b = new RuntimeException("b", a); a.initCause(b);
        ok(TraductorPersistencia.traducir(a, false).getCodigo() == CodigoError.ERROR_PERSISTENCIA, "ciclo de causas");
        var errores = new ArrayList<>(List.of(new ErrorCampo("nombre", "Obligatorio"), new ErrorCampo("enunciado", "Obligatorio")));
        var ex = new ExcepcionNegocio(CodigoError.VALIDACION, errores);
        errores.clear();
        ok(ex.getErrores().size() == 2, "conservar múltiples omisiones");
        try { ex.getErrores().clear(); throw new AssertionError("lista mutable"); }
        catch (UnsupportedOperationException esperado) { ok(true, "lista de errores inmutable"); }
        ok(new ExcepcionNegocio(CodigoError.NOMBRE_DUPLICADO).getMensajePublico().contains("nombre"), "nombre duplicado explícito");
        ok(new ExcepcionNegocio(CodigoError.ENUNCIADO_DUPLICADO).getMensajePublico().contains("enunciado"), "enunciado duplicado explícito");
        System.out.println("TOTAL: " + total + " pruebas correctas.");
    }
}
