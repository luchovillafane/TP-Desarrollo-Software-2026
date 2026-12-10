package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioAutenticacion;
import ar.edu.utn.grupo27.evaluaciones.entidades.Sesion;
import java.util.List;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class ProveedorAutenticacionConsultor implements AuthenticationProvider {
    private final ServicioAutenticacion servicio;
    private final FabricaPrincipal<Sesion, PrincipalConsultor> fabrica = new FabricaPrincipalConsultor();
    public ProveedorAutenticacionConsultor(ServicioAutenticacion servicio) { this.servicio = servicio; }
    @Override public Authentication authenticate(Authentication solicitud) {
        try {
            var sesion = servicio.autenticarConsultor(solicitud.getName(),
                solicitud.getCredentials() instanceof String clave ? clave : null);
            return UsernamePasswordAuthenticationToken.authenticated(fabrica.crearPrincipal(sesion), null,
                List.of(new SimpleGrantedAuthority("ROLE_CONSULTOR")));
        } catch (BadCredentialsException e) { throw e; }
        catch (RuntimeException e) {
            // No incluir detalles del proveedor ni del SQL en la excepción visible.
            throw new AuthenticationServiceException("No se pudo iniciar sesión. Intentá nuevamente más tarde.");
        }
    }
    @Override public boolean supports(Class<?> tipo) { return UsernamePasswordAuthenticationToken.class.isAssignableFrom(tipo); }
}
