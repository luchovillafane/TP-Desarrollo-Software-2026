package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.excepciones.ExcepcionNegocio;
import ar.edu.utn.grupo27.evaluaciones.gestores.GestorImportacionCandidatos;
import ar.edu.utn.grupo27.evaluaciones.servicios.LectorCsvCandidatos;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImportarCandidatosTest {
    private static final String CAB = "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado\n";
    private CandidatoDAO candidatos;
    private ImportacionCandidatosDAO importaciones;
    private GestorImportacionCandidatos gestor;
    @BeforeEach void preparar() {
        candidatos = mock(CandidatoDAO.class); importaciones = mock(ImportacionCandidatosDAO.class);
        var tx = mock(EjecutorTransaccional.class);
        when(tx.escribir(any())).thenAnswer(i -> ((Supplier<?>) i.getArgument(0)).get());
        doAnswer(i -> { ((Candidato) i.getArgument(0)).asignarId(99); return null; }).when(candidatos).guardar(any());
        doAnswer(i -> { ((ImportacionCandidatos) i.getArgument(0)).asignarId(10); return null; }).when(importaciones).guardar(any());
        gestor = new GestorImportacionCandidatos(candidatos, importaciones, new LectorCsvCandidatos(), tx);
    }
    private static String fila(String nro, String doc, String baja) {
        return nro + ";PEREZ;ANA;" + doc + ";DNI;1990-02-20;M;ARGENTINA;ana@example.test;UNIVERSITARIO;" + baja + "\n";
    }
    private static Candidato existente(int id, String nro, String doc, boolean baja) {
        return new Candidato(id,nro,"PEREZ","ANTES",TipoDocumento.DNI,doc,LocalDate.of(1990,2,20),Genero.M,"ARGENTINA",null,null,baja);
    }
    private static byte[] bytes(String texto) { return texto.getBytes(StandardCharsets.UTF_8); }
    private ar.edu.utn.grupo27.evaluaciones.dto.ImportacionCandidatosDTO importar(String filas) {
        return gestor.importar("candidatos.csv",bytes(CAB+filas));
    }
    @Test void creaActualizaEliminaYRegistraDetalles() {
        var viejo = existente(5,"02","002",false); var baja = existente(6,"03","003",false);
        when(candidatos.buscarPorNroCandidato("02")).thenReturn(viejo);
        when(candidatos.buscarPorDocumento(TipoDocumento.DNI,"002")).thenReturn(viejo);
        when(candidatos.buscarPorNroCandidato("03")).thenReturn(baja);
        var r = importar(fila("01","001","False")+fila("02","002","False")+fila("03","003","True"));
        assertEquals(10,r.idImportacion()); assertEquals(1,r.cantidadCreados()); assertEquals(1,r.cantidadActualizados());
        assertEquals(1,r.cantidadEliminados()); assertEquals(0,r.cantidadRechazados());
        var cap = ArgumentCaptor.forClass(Candidato.class); verify(candidatos).actualizar(cap.capture());
        assertEquals(5,cap.getValue().getIdCandidato()); assertEquals("ANA",cap.getValue().getNombre());
        verify(candidatos).eliminar(baja);
        var imp = ArgumentCaptor.forClass(ImportacionCandidatos.class); verify(importaciones).guardar(imp.capture());
        assertEquals(3,imp.getValue().getDetalles().size()); assertEquals(2,imp.getValue().getDetalles().getFirst().getNroFila());
    }
    @Test void conservaCerosYAdmiteComillasBomYCrLf() {
        var csv = "\uFEFF"+CAB+"0001;\"DE; LA CRUZ\";\"ANA \"\"A\"\"\";0002;DNI;1990-02-20;M;ARGENTINA;;SECUNDARIO;False\n";
        var r = gestor.importar("datos.CSV",bytes(csv.replace("\n","\r\n")));
        assertEquals(1,r.cantidadCreados());
        var cap = ArgumentCaptor.forClass(Candidato.class); verify(candidatos).guardar(cap.capture());
        assertEquals("0001",cap.getValue().getNroCandidato()); assertEquals("0002",cap.getValue().getNroDocumento());
        assertEquals("DE; LA CRUZ",cap.getValue().getApellido()); assertEquals("ANA \"A\"",cap.getValue().getNombre());
    }
    @Test void rechazaFilasInvalidasSinPerderValidas() {
        var r = importar(fila("1","11","no")+fila("2","22","False").replace("1990-02-20","1990-02-31")+"incompleta\n"+fila("3","33","False"));
        assertEquals(3,r.cantidadRechazados()); assertEquals(1,r.cantidadCreados());
        assertEquals(2,r.rechazos().getFirst().nroFila()); verify(candidatos,times(1)).guardar(any());
    }
    @Test void rechazaNumerosRepetidosEnElArchivo() {
        var r = importar(fila("1","11","False")+fila("1","12","False"));
        assertEquals(2,r.cantidadRechazados()); verifyNoInteractions(candidatos);
    }
    @Test void rechazaDocumentoDeOtroCandidato() {
        when(candidatos.buscarPorDocumento(TipoDocumento.DNI,"11")).thenReturn(existente(5,"otro","11",false));
        var r = importar(fila("1","11","False")); assertEquals(1,r.cantidadRechazados());
        verify(candidatos,never()).guardar(any()); verify(candidatos,never()).actualizar(any());
    }
    @Test void reactivaSinCambiarIdentificador() {
        var anterior = existente(7,"1","11",true);
        when(candidatos.buscarPorNroCandidato("1")).thenReturn(anterior);
        when(candidatos.buscarPorDocumento(TipoDocumento.DNI,"11")).thenReturn(anterior);
        assertEquals(1,importar(fila("1","11","False")).cantidadActualizados());
        var cap = ArgumentCaptor.forClass(Candidato.class); verify(candidatos).actualizar(cap.capture());
        assertEquals(7,cap.getValue().getIdCandidato()); assertFalse(cap.getValue().isEliminado());
    }
    @Test void bajaInexistenteOYaEliminadaNoCreaRegistros() {
        when(candidatos.buscarPorNroCandidato("2")).thenReturn(existente(2,"2","22",true));
        var r = importar(fila("1","11","True")+fila("2","22","True"));
        assertEquals(0,r.cantidadEliminados()); assertEquals(2,r.cantidadRechazados());
        verify(candidatos,never()).guardar(any()); verify(candidatos,never()).eliminar(any());
    }
    @Test void rechazaCabeceraYComillasInvalidasAntesDePersistir() {
        assertThrows(ExcepcionNegocio.class,()->gestor.importar("a.csv",bytes("a;b\n1;2")));
        assertThrows(ExcepcionNegocio.class,()->importar("1;\"sin cerrar"));
        assertThrows(ExcepcionNegocio.class,()->gestor.importar("a.csv",new byte[]{(byte)0xff}));
        verifyNoInteractions(candidatos,importaciones);
    }
    @Test void rechazaArchivoVacioOExtensionInvalida() {
        assertThrows(ExcepcionNegocio.class,()->importar(""));
        assertThrows(ExcepcionNegocio.class,()->gestor.importar("a.txt",bytes(CAB+fila("1","11","False"))));
        assertThrows(ExcepcionNegocio.class,()->gestor.importar("a.csv",new byte[LectorCsvCandidatos.MAX_BYTES+1]));
        verifyNoInteractions(candidatos,importaciones);
    }
    @Test void noOcultaFallosDePersistencia() {
        doThrow(new IllegalStateException("fallo simulado")).when(importaciones).guardar(any());
        assertThrows(IllegalStateException.class,()->importar(fila("1","11","False")));
    }
}
