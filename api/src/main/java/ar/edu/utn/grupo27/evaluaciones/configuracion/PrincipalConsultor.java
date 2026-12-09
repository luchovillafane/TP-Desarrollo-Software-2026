package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.entidades.Sesion;
import java.security.Principal;
import java.util.Objects;

/** Principal del servidor: contiene la sesión de negocio, nunca la contraseña. */
public record PrincipalConsultor(Sesion sesion) implements Principal {
    public PrincipalConsultor { Objects.requireNonNull(sesion); }
    @Override public String getName() { return sesion.getConsultor().getUsuario(); }
}
