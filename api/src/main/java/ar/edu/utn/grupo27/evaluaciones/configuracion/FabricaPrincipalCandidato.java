package ar.edu.utn.grupo27.evaluaciones.configuracion;

public final class FabricaPrincipalCandidato
        extends FabricaPrincipal<FabricaPrincipalCandidato.Identidad, PrincipalCandidato> {
    /** Solo datos de identidad, nunca credenciales ni hashes. */
    public record Identidad(int idCandidato, int idCuestionario) {}

    @Override public PrincipalCandidato crearPrincipal(Identidad identidad) {
        return new PrincipalCandidato(identidad.idCandidato(), identidad.idCuestionario());
    }
}
