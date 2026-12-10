package ar.edu.utn.grupo27.evaluaciones.configuracion;

import ar.edu.utn.grupo27.evaluaciones.entidades.Sesion;

public final class FabricaPrincipalConsultor extends FabricaPrincipal<Sesion, PrincipalConsultor> {
    @Override public PrincipalConsultor crearPrincipal(Sesion sesion) {
        return new PrincipalConsultor(sesion);
    }
}
