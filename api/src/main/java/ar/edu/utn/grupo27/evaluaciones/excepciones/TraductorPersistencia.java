package ar.edu.utn.grupo27.evaluaciones.excepciones;

import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;

/** Independiente de Spring y del driver PostgreSQL (dependencia runtime). */
public final class TraductorPersistencia {
    private TraductorPersistencia() {}

    public static ExcepcionPersistencia traducir(Throwable error, boolean escritura) {
        Objects.requireNonNull(error);
        String estado = buscarEstado(error);
        CodigoError codigo = clasificar(estado, escritura);
        return new ExcepcionPersistencia(codigo, estado, error);
    }

    static CodigoError clasificar(String estado, boolean escritura) {
        if (estado == null) return escritura ? CodigoError.ERROR_TRANSACCION : CodigoError.ERROR_PERSISTENCIA;
        if (estado.equals("40003") || estado.equals("08007")) return CodigoError.RESULTADO_INCIERTO;
        if (estado.startsWith("08")) return escritura ? CodigoError.RESULTADO_INCIERTO : CodigoError.BASE_NO_DISPONIBLE;
        return switch (estado) {
            case "23505" -> CodigoError.DUPLICADO;
            case "23502" -> CodigoError.DATO_OBLIGATORIO;
            case "23503", "23001" -> CodigoError.REFERENCIA_INVALIDA;
            case "23514", "23P01" -> CodigoError.RESTRICCION_INTEGRIDAD;
            case "22001" -> CodigoError.LONGITUD_EXCEDIDA;
            case "22003", "22P02", "22007", "22008" -> CodigoError.VALOR_INVALIDO;
            case "40001", "40P01", "55P03" -> CodigoError.CONFLICTO_CONCURRENCIA;
            case "57014" -> CodigoError.OPERACION_INTERRUMPIDA;
            default -> estado.startsWith("23") ? CodigoError.RESTRICCION_INTEGRIDAD
                    : escritura ? CodigoError.ERROR_TRANSACCION : CodigoError.ERROR_PERSISTENCIA;
        };
    }

    // Recorre causas y SQLException encadenadas, sin interpretar textos ni entrar en ciclos.
    private static String buscarEstado(Throwable inicial) {
        var cola = new ArrayDeque<Throwable>();
        Set<Throwable> vistos = Collections.newSetFromMap(new IdentityHashMap<>());
        cola.add(inicial);
        String generico = null;
        while (!cola.isEmpty()) {
            Throwable actual = cola.removeFirst();
            if (!vistos.add(actual)) continue;
            if (actual instanceof SQLException sql) {
                String e = sql.getSQLState();
                if (e != null && e.matches("[0-9A-Z]{5}") && !e.startsWith("00")) {
                    // SQLSTATE genérico de error de lote o transacción fallida: buscar causa específica.
                    if (!e.equals("HY000") && !e.equals("25P02") && !e.equals("23000")) return e;
                    if (generico == null) generico = e;
                }
                if (sql.getNextException() != null) cola.addLast(sql.getNextException());
            }
            if (actual.getCause() != null) cola.addLast(actual.getCause());
        }
        return generico;
    }
}
