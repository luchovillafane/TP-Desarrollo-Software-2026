package ar.edu.utn.grupo27.evaluaciones.pruebas;

import ar.edu.utn.grupo27.evaluaciones.configuracion.*;
import ar.edu.utn.grupo27.evaluaciones.dao.*;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AutenticacionConsultorTest {
    ServicioLDAP ldap; ConsultorDAO consultores; SesionDAO sesiones;
    EjecutorTransaccional tx; ServicioAutenticacion servicio;
    Consultor activo = new Consultor(1,"consultor","PRUEBA","CONSULTOR",null,true);
    @BeforeEach void preparar() {
        ldap=mock(ServicioLDAP.class); consultores=mock(ConsultorDAO.class); sesiones=mock(SesionDAO.class);
        tx=mock(EjecutorTransaccional.class);
        when(tx.escribir(any())).thenAnswer(i -> ((Supplier<?>)i.getArgument(0)).get());
        doAnswer(i -> { ((Sesion)i.getArgument(0)).asignarId(123); return null; }).when(sesiones).guardar(any());
        servicio=new ServicioAutenticacion(ldap,consultores,sesiones,tx);
    }
    @Test void accesoCorrectoYNormalizacion() {
        when(ldap.validarCredenciales("consultor","SeCrEt")).thenReturn(true);
        when(consultores.buscarPorUsuario("consultor")).thenReturn(activo);
        Sesion s=servicio.autenticarConsultor("CONSULTOR","SeCrEt");
        assertEquals(123,s.getIdSesion()); assertTrue(s.isActiva()); assertSame(activo,s.getConsultor());
        var orden=inOrder(ldap,tx,consultores,sesiones);
        orden.verify(ldap).validarCredenciales("consultor","SeCrEt"); orden.verify(tx).escribir(any());
        orden.verify(consultores).buscarPorUsuario("consultor"); orden.verify(sesiones).guardar(s);
    }
    @Test void rechazaLongitudesYVaciosSinAccederALdap() {
        assertThrows(BadCredentialsException.class,()->servicio.autenticarConsultor("A".repeat(16),"x"));
        assertThrows(BadCredentialsException.class,()->servicio.autenticarConsultor("CONSULTOR","x".repeat(21)));
        assertThrows(BadCredentialsException.class,()->servicio.autenticarConsultor("CONSULTOR",""));
        assertThrows(BadCredentialsException.class,()->servicio.autenticarConsultor(" ","x"));
        verifyNoInteractions(ldap,consultores,sesiones,tx);
    }
    @Test void ldapRechazaSinCrearSesion() {
        assertThrows(BadCredentialsException.class,()->servicio.autenticarConsultor("CONSULTOR","incorrecta"));
        verifyNoInteractions(consultores,sesiones,tx);
    }
    @Test void perfilInactivoOInexistente() {
        when(ldap.validarCredenciales("consultor","x")).thenReturn(true);
        assertThrows(BadCredentialsException.class,()->servicio.autenticarConsultor("CONSULTOR","x"));
        when(consultores.buscarPorUsuario("consultor")).thenReturn(new Consultor(1,"consultor","PRUEBA","CONSULTOR",null,false));
        assertThrows(BadCredentialsException.class,()->servicio.autenticarConsultor("CONSULTOR","x"));
        verifyNoInteractions(sesiones);
    }
    @Test void principalSinCredencialesYCierreIdempotente() {
        when(ldap.validarCredenciales("consultor","x")).thenReturn(true);
        when(consultores.buscarPorUsuario("consultor")).thenReturn(activo);
        var proveedor=new ProveedorAutenticacionConsultor(servicio);
        var auth=proveedor.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("CONSULTOR","x"));
        assertNull(auth.getCredentials()); assertTrue(auth.isAuthenticated());
        assertEquals("consultor",auth.getName()); assertEquals("ROLE_CONSULTOR",auth.getAuthorities().iterator().next().getAuthority());
        Sesion s=((PrincipalConsultor)auth.getPrincipal()).sesion();
        servicio.cerrarSesion(s); servicio.cerrarSesion(s);
        assertFalse(s.isActiva()); assertNotNull(s.getFechaHoraFin());
        verify(sesiones,times(1)).actualizar(argThat(c -> !c.isActiva() && c.getIdSesion()==123));
    }
    @Test void ldapNoDisponibleNoExponeDetalles() {
        when(ldap.validarCredenciales("consultor","x")).thenThrow(new IllegalStateException("detalle interno"));
        var proveedor=new ProveedorAutenticacionConsultor(servicio);
        var error=assertThrows(AuthenticationServiceException.class,()->proveedor.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("CONSULTOR","x")));
        assertFalse(error.getMessage().contains("detalle interno")); verifyNoInteractions(sesiones);
    }
    @Test void siFallaCierreNoMarcaObjetoComoCerrado() {
        when(ldap.validarCredenciales("consultor","x")).thenReturn(true);
        when(consultores.buscarPorUsuario("consultor")).thenReturn(activo);
        Sesion s=servicio.autenticarConsultor("CONSULTOR","x");
        doThrow(new IllegalStateException("sin conexion")).when(sesiones).actualizar(any());
        assertThrows(IllegalStateException.class,()->servicio.cerrarSesion(s)); assertTrue(s.isActiva());
    }
}
