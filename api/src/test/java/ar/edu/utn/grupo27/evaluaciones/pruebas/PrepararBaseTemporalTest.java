package ar.edu.utn.grupo27.evaluaciones.pruebas;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.sql.DriverManager;
import static org.junit.jupiter.api.Assertions.*;

/** Bootstrap exclusivo del instalador. No se ejecuta en las pruebas habituales. */
@EnabledIfEnvironmentVariable(named="G27_PREPARE_DB_TEST", matches="true")
class PrepararBaseTemporalTest {
    @Test void aplicarMigracionesOriginales() throws Exception {
        String url=System.getenv("G27_TEST_DB_URL");
        String clave=System.getenv("G27_TEST_DB_PASSWORD");
        assertTrue(url!=null && url.matches("jdbc:postgresql://127\\.0\\.0\\.1:5432/evaluaciones_test_[a-f0-9]{12,32}"), "Destino no autorizado");
        assertTrue(clave!=null && !clave.isBlank(), "Falta credencial local");
        String bd=url.substring(url.lastIndexOf('/')+1);
        try(var c=DriverManager.getConnection(url,"evaluaciones",clave);
            var s=c.createStatement(); var r=s.executeQuery("SELECT current_database(), (SELECT count(*) FROM information_schema.tables WHERE table_schema='public')")) {
            assertTrue(r.next()); assertEquals(bd,r.getString(1)); assertEquals(0,r.getInt(2),"La base temporal no esta vacia");
        }
        var flyway=Flyway.configure().dataSource(url,"evaluaciones",clave)
                .locations("classpath:db/migration").cleanDisabled(true).target("4").ignoreMigrationPatterns("*:future", "*:pending").load();
        flyway.migrate();
        flyway.validate();
        try(var c=DriverManager.getConnection(url,"evaluaciones",clave);
            var s=c.createStatement(); var r=s.executeQuery("SELECT count(*) FROM flyway_schema_history WHERE success AND version IN ('1','2','3','4')")) {
            assertTrue(r.next()); assertEquals(4,r.getInt(1));
        }
    }
}
