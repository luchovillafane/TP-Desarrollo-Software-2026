package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
class ModificacionPreguntaTest {
    @Test void escenariosModificacionConContratosReales() {
        var tx=mock(EjecutorTransaccional.class);
        when(tx.leerReporte(any())).thenAnswer(i->((Supplier<?>)i.getArgument(0)).get());
        when(tx.escribir(any())).thenAnswer(i->((Supplier<?>)i.getArgument(0)).get());
        VerificarModificacionPregunta.ejecutar(tx);
    }
}
