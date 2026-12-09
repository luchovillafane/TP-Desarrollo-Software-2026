package ar.edu.utn.grupo27.evaluaciones.pruebas;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.sql.DriverManager;
import static org.junit.jupiter.api.Assertions.*;
/** Exclusivo del instalador: nunca modifica la base habitual. */
@EnabledIfEnvironmentVariable(named="G27_MIGRATE_V5_TEST", matches="true")
class MigrarV5TemporalTest {
 @Test void migrarCopiaV4() throws Exception {
  String url=System.getenv("G27_TEST_DB_URL"), clave=System.getenv("G27_TEST_DB_PASSWORD");
  assertTrue(url!=null && url.matches("jdbc:postgresql://127\\.0\\.0\\.1:5432/evaluaciones_test_[a-f0-9]{32}"),"Destino no autorizado");
  assertTrue(clave!=null&&!clave.isBlank());
  try(var c=DriverManager.getConnection(url,"evaluaciones",clave);var s=c.createStatement();var r=s.executeQuery("SELECT current_database(),(SELECT count(*) FROM flyway_schema_history WHERE success),(SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE')")) {
   assertTrue(r.next());assertEquals(url.substring(url.lastIndexOf('/')+1),r.getString(1));assertEquals(4,r.getInt(2));assertEquals(27,r.getInt(3));
  }
  var flyway=Flyway.configure().dataSource(url,"evaluaciones",clave).locations("classpath:db/migration").cleanDisabled(true).target("5").load();
  flyway.migrate();flyway.validate();
  try(var c=DriverManager.getConnection(url,"evaluaciones",clave);var s=c.createStatement();var r=s.executeQuery("SELECT (SELECT count(*) FROM flyway_schema_history WHERE success AND version IN ('1','2','3','4','5')),(SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE')")) {
   assertTrue(r.next());assertEquals(5,r.getInt(1));assertEquals(32,r.getInt(2));
  }
 }
}
