package ar.edu.utn.grupo27.evaluaciones.gestores;
import ar.edu.utn.grupo27.evaluaciones.configuracion.EjecutorTransaccional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
class OrdenMeritoTest {
    @Test void reglasDelCU028(){
        var tx=mock(EjecutorTransaccional.class);
        when(tx.leerReporte(any())).thenAnswer(inv->((Supplier<?>)inv.getArgument(0)).get());
        assertEquals(26,VerificarOrdenMerito.verificar(tx));
        verify(tx,never()).escribir(any());
    }
}
