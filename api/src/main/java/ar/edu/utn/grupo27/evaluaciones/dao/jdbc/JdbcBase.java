package ar.edu.utn.grupo27.evaluaciones.dao.jdbc;

import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import java.sql.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

/** SQL exclusivamente parametrizado. Los identificadores SQL provienen del código. */
abstract class JdbcBase {
    protected final JdbcTemplate jdbc;
    protected final LecturasJdbc leer;
    JdbcBase(JdbcTemplate jdbc) { this.jdbc = Objects.requireNonNull(jdbc); this.leer = new LecturasJdbc(jdbc); }
    static <T> T uno(List<T> filas) {
        if (filas.size() > 1) throw new IllegalStateException("Consulta singular con múltiples coincidencias");
        return filas.isEmpty() ? null : filas.getFirst();
    }
    static <T> T requerido(T valor) { return Objects.requireNonNull(valor, "Referencia persistente inexistente"); }
    static int id(int id) { if (id <= 0) throw new IllegalArgumentException("Identificador persistente requerido"); return id; }
    static void nuevo(int id) { if (id != 0) throw new IllegalArgumentException("La entidad ya tiene identificador"); }
    static String patron(String criterio) {
        if (criterio == null || criterio.isBlank()) return "%";
        return "%" + criterio.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
    static boolean sinCriterios(String... criterios) { return Arrays.stream(criterios).allMatch(c -> c == null || c.isBlank()); }
    static String valor(Enum<?> e) { return e == null ? null : e.name(); }
    int insertar(String tabla, String pk, String columnas, Object... args) {
        String sql = "INSERT INTO " + tabla + " (" + columnas + ") VALUES (" + String.join(",", Collections.nCopies(args.length,"?")) + ") RETURNING " + pk;
        return id(Objects.requireNonNull(jdbc.queryForObject(sql, Integer.class, args)));
    }
    void cambiar(String sql, Object... args) {
        if (jdbc.update(sql, args) != 1) throw new IllegalStateException("Se esperaba modificar exactamente una fila");
    }
    boolean existe(String sql, Object... args) { return Boolean.TRUE.equals(jdbc.queryForObject(sql, Boolean.class,args)); }
    // Adquirir antes de bloquear filas: mismo orden que los triggers de V3.
    void bloquearCatalogo() { jdbc.query("SELECT pg_advisory_xact_lock(2707,65)", (rs,n) -> 1); }
    void validarPregunta(int idPregunta) { jdbc.query("SELECT g27_validar_ponderaciones(?)", (rs,n) -> 1, idPregunta); }
}
