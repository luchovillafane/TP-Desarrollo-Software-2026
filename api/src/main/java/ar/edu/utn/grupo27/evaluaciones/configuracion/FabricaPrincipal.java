package ar.edu.utn.grupo27.evaluaciones.configuracion;

import java.security.Principal;

/** Factory Method: cada creador concreto construye su identidad de sesión. */
public abstract class FabricaPrincipal<D, P extends Principal> {
    public abstract P crearPrincipal(D datos);
}
