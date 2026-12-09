package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.enumeraciones.TipoDocumento;

/** Proyección interna de autenticación. Nunca serializar a una respuesta HTTP. */
public interface CredencialCandidatoDAO {
    record Credencial(int idCandidato, int idCuestionario, String hash) {
        @Override public String toString(){return "CredencialCandidato[protegida]";}
    }
    Credencial buscarVigente(TipoDocumento tipo, String documento);
}
