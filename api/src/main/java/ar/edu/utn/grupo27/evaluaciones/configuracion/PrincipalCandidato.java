package ar.edu.utn.grupo27.evaluaciones.configuracion;

import java.security.Principal;

/** Identidad de sesión, sin documento, clave, hash ni respuestas. */
public record PrincipalCandidato(int idCandidato,int idCuestionario) implements Principal {
    public PrincipalCandidato {if(idCandidato<=0||idCuestionario<=0)throw new IllegalArgumentException("Identidad inválida");}
    @Override public String getName(){return "candidato:"+idCandidato;}
}
