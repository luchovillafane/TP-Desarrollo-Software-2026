package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.dao.CredencialCandidatoDAO;
import ar.edu.utn.grupo27.evaluaciones.dao.CredencialCandidatoDAO.Credencial;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import ar.edu.utn.grupo27.evaluaciones.configuracion.PrincipalCandidato;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutenticacionCandidatoTest {
    @Test void validaCredencialYNoExponeHash(){
        var dao=mock(CredencialCandidatoDAO.class);var claves=new ServicioClavesAcceso();
        var servicio=new ServicioAutenticacionCandidato(dao,claves);
        String hash=claves.proteger("DEMO1001");
        when(dao.buscarVigente(TipoDocumento.DNI,"99000001")).thenReturn(new Credencial(21,31,hash));
        assertEquals(new PrincipalCandidato(21,31),servicio.autenticarCandidato("DNI","99000001","DEMO1001"));
        for(String doc:new String[]{"99000001","99000002"}){
            var e=assertThrows(BadCredentialsException.class,()->servicio.autenticarCandidato("DNI",doc,"DEMO1002"));
            assertEquals(ServicioAutenticacionCandidato.MENSAJE_INVALIDO,e.getMessage());
        }
        assertFalse(new Credencial(21,31,hash).toString().contains(hash));
        clearInvocations(dao);
        assertThrows(BadCredentialsException.class,()->servicio.autenticarCandidato("INVALIDO","1","DEMO1001"));
        assertThrows(BadCredentialsException.class,()->servicio.autenticarCandidato("DNI","","DEMO1001"));
        assertThrows(BadCredentialsException.class,()->servicio.autenticarCandidato("DNI","1","12345678"));
        verifyNoInteractions(dao);
    }
}
