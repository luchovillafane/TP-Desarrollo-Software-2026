package ar.edu.utn.grupo27.evaluaciones.pruebas;

import org.junit.jupiter.api.Test;

class DominioYContratosTest {
    @Test void enumeraciones() { VerificarEnumeraciones.main(new String[0]); }
    @Test void entidades() { VerificarEntidades.main(new String[0]); }
    @Test void dto() throws Exception { VerificarDTO.main(new String[0]); }
    @Test void contratosDao() throws Exception { VerificarDAO.main(new String[0]); }
    @Test void errores() { VerificarErrores.main(new String[0]); }
}
