package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.*;
import ar.edu.utn.grupo27.evaluaciones.dto.CandidatoEvaluacionDTO;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import java.io.ByteArrayInputStream;
import java.time.OffsetDateTime;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EvaluarCandidatosTest {
    @Test void clavesConLetrasYDigitos(){var a=new GeneradorClaveAleatoria();for(int i=0;i<2000;i++)assertTrue(GeneradorClaveAleatoria.valida(a.generar()));assertFalse(GeneradorClaveAleatoria.valida("ABCDEFGH"));assertFalse(GeneradorClaveAleatoria.valida("12345678"));}
    @Test void hashConSalYVerificacion(){var s=new ServicioClavesAcceso();String k="ABCD1234";String h=s.proteger(k);assertNotEquals(k,h);assertNotEquals(h,s.proteger(k));assertTrue(s.verificar(k,h));assertFalse(s.verificar("ABCD1235",h));}
    @Test void archivoXlsRealConDatosTextuales() throws Exception {var d=new CandidatoEvaluacionDTO("DEMO-001","FICTICIO","ANA",TipoDocumento.DNI,"00123456","ABCD1234");var a=new ExportadorClavesExcel().exportarClaves(List.of(d),"ANALISTA",OffsetDateTime.parse("2026-11-26T12:00:00Z"));assertEquals("2026-11-26-09-00-ANALISTA.xls",a.nombre());try(var w=new HSSFWorkbook(new ByteArrayInputStream(a.contenido()))){var f=w.getSheetAt(0).getRow(1);assertEquals("00123456",f.getCell(3).getStringCellValue());assertEquals("ABCD1234",f.getCell(4).getStringCellValue());}}
    @Test void configuracionInvalida(){assertThrows(IllegalArgumentException.class,()->new ServicioConfiguracion.Parametros("instrucciones",0,7,3,4));}
}
