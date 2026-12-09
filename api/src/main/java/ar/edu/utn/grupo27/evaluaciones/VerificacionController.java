package ar.edu.utn.grupo27.evaluaciones;

import java.util.Hashtable;
import java.util.Map;
import javax.naming.Context;
import javax.naming.ldap.InitialLdapContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VerificacionController {
    private final JdbcTemplate jdbc;
    public VerificacionController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/verificar")
    public Map<String, Object> verificar() throws Exception {
        Integer db = jdbc.queryForObject("SELECT 1", Integer.class);
        Integer migraciones = jdbc.queryForObject(
            "SELECT count(*)::integer FROM flyway_schema_history WHERE success AND version = '1'", Integer.class);
        if (!Integer.valueOf(1).equals(db) || !Integer.valueOf(1).equals(migraciones)) {
            throw new IllegalStateException("Prueba PostgreSQL/Flyway fallida");
        }
        Hashtable<String, Object> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, "ldaps://localhost:1636");
        env.put(Context.SECURITY_AUTHENTICATION, "simple");
        env.put(Context.SECURITY_PRINCIPAL, "uid=consultor,ou=people,dc=grupo27,dc=local");
        env.put(Context.SECURITY_CREDENTIALS, System.getenv("LDAP_TEST_PASSWORD"));
        env.put("com.sun.jndi.ldap.connect.timeout", "5000");
        env.put("com.sun.jndi.ldap.read.timeout", "5000");
        InitialLdapContext ldap = new InitialLdapContext(env, null);
        try {
            ldap.getAttributes("uid=consultor,ou=people,dc=grupo27,dc=local", new String[]{"uid"});
        } finally { ldap.close(); }
        return Map.of("postgresql", true, "flyway", true, "ldaps", true, "https", true);
    }
}
