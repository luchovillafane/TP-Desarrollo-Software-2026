package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.servicios.*;
import java.time.Clock;
import java.util.List;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class ProveedorAutenticacionCandidato implements AuthenticationProvider {
    public record DatosIngreso(String tipoDocumento,String origen){}
    private final ServicioAutenticacionCandidato servicio;
    private final LimiteIntentosCandidato limite=new LimiteIntentosCandidato(Clock.systemUTC());
    public ProveedorAutenticacionCandidato(ServicioAutenticacionCandidato servicio){this.servicio=servicio;}
    @Override public Authentication authenticate(Authentication solicitud){
        if(!(solicitud.getDetails() instanceof DatosIngreso d))throw new BadCredentialsException(ServicioAutenticacionCandidato.MENSAJE_INVALIDO);
        if(!limite.permitir(d.origen()))throw new BadCredentialsException(ServicioAutenticacionCandidato.MENSAJE_INVALIDO);
        try{
            var principal=servicio.autenticarCandidato(d.tipoDocumento(),solicitud.getName(),solicitud.getCredentials() instanceof String c?c:null);
            return UsernamePasswordAuthenticationToken.authenticated(principal,null,List.of(new SimpleGrantedAuthority("ROLE_CANDIDATO")));
        }catch(BadCredentialsException e){throw e;}
        catch(RuntimeException e){throw new AuthenticationServiceException("No se pudo iniciar sesión. Intentá nuevamente más tarde.");}
    }
    @Override public boolean supports(Class<?> tipo){return UsernamePasswordAuthenticationToken.class.isAssignableFrom(tipo);}
}
