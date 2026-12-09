package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
class BajaPreguntaTest {
    @Test void escenariosBajaConContratosReales(){
        var tx=mock(EjecutorTransaccional.class);
        when(tx.escribir(any())).thenAnswer(i->((Supplier<?>)i.getArgument(0)).get());
        VerificarBajaPregunta.ejecutar(tx);
    }
}
